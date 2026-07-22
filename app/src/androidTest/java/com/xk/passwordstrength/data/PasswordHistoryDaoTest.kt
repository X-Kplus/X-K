package com.xk.passwordstrength.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Integration tests for Room database CRUD operations on [PasswordHistoryDao].
 *
 * These tests use an in-memory Room database (not SQLCipher-encrypted) to verify
 * the DAO operations: insert, observe, search, filter by tier, delete, and count.
 * The DAO logic is identical whether or not SQLCipher is the backing store.
 *
 * Requires a connected device or emulator (androidTest).
 */
@RunWith(AndroidJUnit4::class)
class PasswordHistoryDaoTest {

    private lateinit var database: XKDatabase
    private lateinit var dao: PasswordHistoryDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        // Use an in-memory database for fast, isolated testing.
        // The DAO operations are identical regardless of the encryption layer.
        database = Room.inMemoryDatabaseBuilder(
            context,
            XKDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.passwordHistoryDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun makeEntity(
        encryptedPassword: String = "encrypted_test_payload",
        length: Int = 12,
        score: Int = 50,
        tier: String = "MEDIUM",
        entropyBits: Double = 45.0,
        categoryLabel: String = "Home",
        createdAt: Long = System.currentTimeMillis()
    ): PasswordHistoryEntity = PasswordHistoryEntity(
        encryptedPassword = encryptedPassword,
        length = length,
        score = score,
        tier = tier,
        entropyBits = entropyBits,
        categoryLabel = categoryLabel,
        createdAt = createdAt
    )

    @Test
    fun insert_returnsValidId() = runBlocking {
        val entity = makeEntity()
        val id = dao.insert(entity)
        assertTrue("Inserted ID should be > 0, got $id", id > 0)
    }

    @Test
    fun insert_andObserveAll_returnsInsertedEntity() = runBlocking {
        val entity = makeEntity(encryptedPassword = "abc123encrypted", score = 42)
        dao.insert(entity)
        val all = dao.observeAll().first()
        assertEquals(1, all.size)
        assertEquals("abc123encrypted", all[0].encryptedPassword)
        assertEquals(42, all[0].score)
    }

    @Test
    fun insert_multipleEntities_observeAllReturnsAllOrderedByCreatedAtDesc() = runBlocking {
        dao.insert(makeEntity(createdAt = 1000L, encryptedPassword = "first"))
        dao.insert(makeEntity(createdAt = 3000L, encryptedPassword = "third"))
        dao.insert(makeEntity(createdAt = 2000L, encryptedPassword = "second"))
        val all = dao.observeAll().first()
        assertEquals(3, all.size)
        // Ordered by createdAt DESC.
        assertEquals("third", all[0].encryptedPassword)
        assertEquals("second", all[1].encryptedPassword)
        assertEquals("first", all[2].encryptedPassword)
    }

    @Test
    fun observeByTier_filtersCorrectly() = runBlocking {
        dao.insert(makeEntity(tier = "VERY_WEAK", encryptedPassword = "weak"))
        dao.insert(makeEntity(tier = "STRONG", encryptedPassword = "strong1"))
        dao.insert(makeEntity(tier = "STRONG", encryptedPassword = "strong2"))
        val strongOnly = dao.observeByTier("STRONG").first()
        assertEquals(2, strongOnly.size)
        assertTrue(strongOnly.all { it.tier == "STRONG" })
    }

    @Test
    fun observeByCategory_filtersCorrectly() = runBlocking {
        dao.insert(makeEntity(categoryLabel = "Home", encryptedPassword = "home1"))
        dao.insert(makeEntity(categoryLabel = "Generator", encryptedPassword = "gen1"))
        dao.insert(makeEntity(categoryLabel = "Home", encryptedPassword = "home2"))
        val homeOnly = dao.observeByCategory("Home").first()
        assertEquals(2, homeOnly.size)
        assertTrue(homeOnly.all { it.categoryLabel == "Home" })
    }

    @Test
    fun search_findsByCategoryLabel() = runBlocking {
        dao.insert(makeEntity(categoryLabel = "HomeScreen", encryptedPassword = "encrypted1"))
        dao.insert(makeEntity(categoryLabel = "Generator", encryptedPassword = "encrypted2"))
        val results = dao.search("Home").first()
        assertEquals(1, results.size)
        assertEquals("HomeScreen", results[0].categoryLabel)
    }

    @Test
    fun search_findsByEncryptedPasswordContent() = runBlocking {
        dao.insert(makeEntity(encryptedPassword = "mySecretEncryptedPayload"))
        dao.insert(makeEntity(encryptedPassword = "differentPayload"))
        val results = dao.search("mySecret").first()
        assertEquals(1, results.size)
        assertEquals("mySecretEncryptedPayload", results[0].encryptedPassword)
    }

    @Test
    fun search_emptyQueryReturnsAll() = runBlocking {
        dao.insert(makeEntity(encryptedPassword = "payload1"))
        dao.insert(makeEntity(encryptedPassword = "payload2"))
        val results = dao.search("").first()
        assertEquals(2, results.size)
    }

    @Test
    fun deleteById_removesSingleEntity() = runBlocking {
        val id = dao.insert(makeEntity(encryptedPassword = "toDelete"))
        val countBefore = dao.count()
        assertEquals(1, countBefore)
        dao.deleteById(id)
        val countAfter = dao.count()
        assertEquals(0, countAfter)
    }

    @Test
    fun deleteById_doesNotAffectOtherEntities() = runBlocking {
        val id1 = dao.insert(makeEntity(encryptedPassword = "keep"))
        val id2 = dao.insert(makeEntity(encryptedPassword = "remove"))
        dao.deleteById(id2)
        val all = dao.observeAll().first()
        assertEquals(1, all.size)
        assertEquals("keep", all[0].encryptedPassword)
    }

    @Test
    fun deleteAll_clearsAllEntities() = runBlocking {
        dao.insert(makeEntity(encryptedPassword = "first"))
        dao.insert(makeEntity(encryptedPassword = "second"))
        dao.insert(makeEntity(encryptedPassword = "third"))
        assertEquals(3, dao.count())
        dao.deleteAll()
        assertEquals(0, dao.count())
    }

    @Test
    fun count_returnsAccurateCount() = runBlocking {
        assertEquals(0, dao.count())
        dao.insert(makeEntity(encryptedPassword = "a"))
        assertEquals(1, dao.count())
        dao.insert(makeEntity(encryptedPassword = "b"))
        dao.insert(makeEntity(encryptedPassword = "c"))
        assertEquals(3, dao.count())
    }

    @Test
    fun insert_replacesOnConflict() = runBlocking {
        // Insert an entity with a specific ID.
        val entity = makeEntity(encryptedPassword = "original", score = 10).copy(id = 100L)
        dao.insert(entity)
        // Insert a new entity with the same ID (REPLACE strategy).
        val updated = makeEntity(encryptedPassword = "replaced", score = 99).copy(id = 100L)
        dao.insert(updated)
        val all = dao.observeAll().first()
        assertEquals(1, all.size)
        assertEquals("replaced", all[0].encryptedPassword)
        assertEquals(99, all[0].score)
    }

    @Test
    fun insert_preservesAllFields() = runBlocking {
        val entity = makeEntity(
            encryptedPassword = "testPayload123",
            length = 16,
            score = 85,
            tier = "STRONG",
            entropyBits = 72.5,
            categoryLabel = "Home",
            createdAt = 1234567890L
        )
        dao.insert(entity)
        val retrieved = dao.observeAll().first()[0]
        assertEquals("testPayload123", retrieved.encryptedPassword)
        assertEquals(16, retrieved.length)
        assertEquals(85, retrieved.score)
        assertEquals("STRONG", retrieved.tier)
        assertEquals(72.5, retrieved.entropyBits, 0.001)
        assertEquals("Home", retrieved.categoryLabel)
        assertEquals(1234567890L, retrieved.createdAt)
    }

    @Test
    fun observeAll_returnsEmptyWhenNoData() = runBlocking {
        val all = dao.observeAll().first()
        assertNotNull(all)
        assertTrue(all.isEmpty())
    }
}
