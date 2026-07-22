package com.xk.passwordstrength.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Wraps the Android KeyStore to provide hardware-backed AES-256-GCM encryption keys.
 *
 * The key is generated on first use and stored inside the Android KeyStore with the
 * following properties:
 *  - AES (PURPOSE_ENCRYPT | PURPOSE_DECRYPT)
 *  - GCM mode with no padding
 *  - 256-bit key
 *  - Requires user authentication = false (so background clipboard clearing still works)
 *  - Randomized IV (12 bytes) per encryption call
 */
class KeystoreHelper {

    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

    private fun getOrCreateKey(alias: String): SecretKey {
        val existing = keyStore.getKey(alias, null) as? SecretKey
        if (existing != null) return existing

        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        keyGen.init(spec)
        return keyGen.generateKey()
    }

    /**
     * Encrypt the given plaintext bytes. Returns a ByteArray combining the 12-byte IV
     * and the ciphertext (format: [IV (12)] [ciphertext]).
     */
    fun encrypt(alias: String, plaintext: ByteArray): ByteArray {
        val key = getOrCreateKey(alias)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val cipherText = cipher.doFinal(plaintext)
        return iv + cipherText
    }

    /**
     * Decrypt a payload previously produced by [encrypt]. The first 12 bytes are the IV.
     */
    fun decrypt(alias: String, payload: ByteArray): ByteArray {
        require(payload.size > IV_SIZE) { "Invalid encrypted payload" }
        val key = getOrCreateKey(alias)
        val iv = payload.copyOfRange(0, IV_SIZE)
        val cipherText = payload.copyOfRange(IV_SIZE, payload.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, key, spec)
        return cipher.doFinal(cipherText)
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_SIZE = 12
        private const val GCM_TAG_LENGTH_BITS = 128

        const val DB_KEY_ALIAS = "xk_sqlcipher_master_key"
        const val DATASTORE_KEY_ALIAS = "xk_datastore_master_key"
    }
}
