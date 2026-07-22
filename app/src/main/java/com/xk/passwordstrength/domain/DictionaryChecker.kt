package com.xk.passwordstrength.domain

import java.util.BitSet
import kotlin.math.abs

/**
 * Lightweight Bloom filter for common-password membership testing.
 * Uses k independent hash functions derived from a single seed by linear rehashing.
 */
class BloomFilter(expectedElements: Int, falsePositiveRate: Double = 0.01) {
    private val bitSetSize: Int
    private val numHashFunctions: Int
    private val bits: BitSet

    init {
        val m = ceil((-expectedElements * ln(falsePositiveRate)) / (ln(2.0) * ln(2.0)))
        bitSetSize = m.toInt().coerceAtLeast(1024)
        val k = round((bitSetSize.toDouble() / expectedElements) * ln(2.0)).toInt().coerceAtLeast(1)
        numHashFunctions = k
        bits = BitSet(bitSetSize)
    }

    fun add(value: String) {
        for (i in 0 until numHashFunctions) {
            val idx = hash(value, i)
            bits.set(idx)
        }
    }

    fun mightContain(value: String): Boolean {
        for (i in 0 until numHashFunctions) {
            val idx = hash(value, i)
            if (!bits.get(idx)) return false
        }
        return true
    }

    private fun hash(value: String, seed: Int): Int {
        var h = (0x9E3779B9.toInt()) xor seed
        for (c in value) {
            h = h * 31 + c.code
            h = h xor (h ushr 16)
        }
        return abs(h) % bitSetSize
    }

    private fun ceil(v: Double): Double = kotlin.math.ceil(v)
    private fun round(v: Double): Double = kotlin.math.round(v).toDouble()
}

/**
 * Dictionary checker that detects common passwords and common words, including
 * leet-speak normalization:
 *   @ -> a, 4 -> a, 3 -> e, 1 -> i or l, 0 -> o, $ -> s, 7 -> t
 */
object DictionaryChecker {

    // A curated, embedded set of the most common weak passwords and words.
    // This list is intentionally in-memory (no network) and expandable.
    private val COMMON_WORDS: Set<String> = setOf(
        "password", "pass", "passwd", "password1", "password12", "password123",
        "123456", "1234567", "12345678", "123456789", "1234567890",
        "1234", "12345", "111111", "000000", "666666", "123123", "abc123",
        "qwerty", "qwertyuiop", "qwerty123", "qwerty1",
        "iloveyou", "letmein", "welcome", "welcome1", "monkey", "dragon",
        "master", "admin", "administrator", "root", "toor",
        "login", "signin", "princess", "football", "baseball", "soccer",
        "superman", "batman", "trustno1", "hello", "freedom",
        "whatever", "shadow", "michael", "jordan", "harley", "ranger",
        "sunshine", "ashley", "bailey", "hunter", "mustang", "buster",
        "thomas", "robert", "joshua", "andrew", "jennifer", "nicole",
        "flower", "summer", "winter", "spring", "autumn", "fall",
        "apple", "orange", "banana", "cherry", "purple",
        "love", "sex", "god", "money", "cash", "dollar", "euro",
        "secret", "private", "public", "test", "guest", "default",
        "user", "users", "name", "names", "none", "null", "changeme",
        "home", "house", "mouse", "keyboard", "computer", "laptop",
        "internet", "network", "server", "client", "system",
        "security", "secure", "hacker", "hack", "cyber", "digital",
        "cookie", "session", "token", "key", "keys", "code", "codes",
        "game", "games", "play", "player", "win", "winner", "lose",
        "fire", "water", "earth", "wind", "star", "moon", "sun",
        "cool", "hot", "cold", "fast", "slow", "good", "bad",
        "happy", "sad", "angry", "crazy", "funny", "lucky",
        "blue", "green", "red", "white", "black", "yellow", "pink",
        "rock", "stone", "metal", "wood", "tree", "forest", "river",
        "ocean", "sea", "lake", "mountain", "hill", "valley",
        "dog", "cat", "fish", "bird", "snake", "bear", "wolf",
        "lion", "tiger", "eagle", "hawk", "shark", "whale",
        "car", "truck", "bike", "train", "plane", "boat", "ship",
        "king", "queen", "prince", "lord", "lady", "sir",
        "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
        "first", "second", "third", "last", "next", "previous",
        "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday",
        "january", "february", "march", "april", "may", "june",
        "july", "august", "september", "october", "november", "december",
        "amanda", "alexander", "william", "daniel", "matthew", "christopher",
        "jessica", "sarah", "stephanie", "heather", "amber", "megan",
        "robert", "john", "david", "james", "richard", "charles",
        "anthony", "kevin", "jason", "mark", "steven", "brian",
        "george", "edward", "ronald", "timothy", "jose", "larry",
        "paul", "carlos", "jack", "louis", "louis", "henry",
        "ninja", "samurai", "warrior", "fighter", "soldier",
        "phoenix", "excalibur", "merlin", "gandalf", "frodo",
        "starwars", "startrek", "matrix", "avatar", "titanic",
        "zxcvbn", "asdfgh", "asdf", "zxcv", "qwer", "qazwsx",
        "aaaaaa", "bbbbbb", "cccccc", "abcdef", "abcdefg", "abcd1234",
        "aaa", "bbb", "ccc", "zzz", "yyy", "xxx", "mmm",
        "trust", "faith", "hope", "dream", "peace", "power",
        "ranger", "warlock", "paladin", "wizard", "mage",
        "java", "python", "linux", "unix", "windows", "android",
        "google", "yahoo", "bing", "amazon", "facebook", "twitter",
        "instagram", "tiktok", "snapchat", "youtube", "reddit",
        "nintendo", "playstation", "xbox", "sega", "atari",
        "sonic", "mario", "luigi", "peach", "yoshi", "bowser",
        "pokemon", "pikachu", "charizard", "digimon", "yugioh",
        "blackops", "callofduty", "overwatch", "minecraft", "roblox",
        "fortnite", "valorant", "leagueoflegends", "dota", "csgo",
        "xboxone", "ps4", "ps5", "nintendoswitch", "gameboy",
        "michaeljordan", "lebron", "kobe", "shaq", "curry",
        "password!", "p@ssword", "p@ssw0rd", "pa$$word", "p@$$w0rd",
        "letmein1", "welcome123", "iloveyou1", "qwerty12", "abc1234",
        "test123", "test1234", "guest123", "admin123", "root123",
        "user123", "login123", "pass123", "secret1", "secret123"
    )

    // Leet-speak normalization map. Maps common substitutions back to letters.
    private val LEET_MAP: Map<Char, Char> = mapOf(
        '@' to 'a', '4' to 'a',
        '3' to 'e',
        '1' to 'i', '|' to 'i', '!' to 'i',
        '0' to 'o',
        '$' to 's', '5' to 's',
        '7' to 't',
        '2' to 'z',
        '8' to 'b',
        '6' to 'g',
        '9' to 'g'
    )

    private val bloomFilter: BloomFilter by lazy {
        val filter = BloomFilter(expectedElements = COMMON_WORDS.size * 4, falsePositiveRate = 0.01)
        for (word in COMMON_WORDS) {
            filter.add(word)
            // Also add leet-normalized variants.
            filter.add(leetNormalize(word))
        }
        filter
    }

    /**
     * Normalize leet-speak substitutions to plain letters for dictionary comparison.
     */
    fun leetNormalize(text: String): String {
        val sb = StringBuilder(text.length)
        for (c in text) {
            sb.append(LEET_MAP[c] ?: c)
        }
        return sb.toString()
    }

    /**
     * Returns true if the password (or a substring of it) matches a common dictionary word,
     * after leet normalization and case-folding.
     */
    fun isCommonPassword(password: String): Boolean {
        if (password.isEmpty()) return false
        val normalized = leetNormalize(password).lowercase()
        if (bloomFilter.mightContain(normalized)) {
            return COMMON_WORDS.contains(normalized) || COMMON_WORDS.contains(password.lowercase())
        }
        // Also check if a long common word is embedded in the password.
        if (normalized.length >= 4) {
            for (word in COMMON_WORDS) {
                if (word.length >= 4 && normalized.contains(word)) return true
            }
        }
        return false
    }

    /**
     * Exposed for testing: the raw common word set.
     */
    fun commonWordsCount(): Int = COMMON_WORDS.size
}
