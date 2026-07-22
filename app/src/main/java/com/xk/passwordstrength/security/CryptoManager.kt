package com.xk.passwordstrength.security

import android.util.Base64
import java.util.Arrays

/**
 * High-level cryptographic facade that uses the Android KeyStore to encrypt and
 * decrypt strings used across the app (passwords, settings).
 *
 * Encrypted outputs are Base64-encoded so they can be safely stored in Room / DataStore.
 */
class CryptoManager(private val keystoreHelper: KeystoreHelper) {

    fun encryptString(alias: String, plaintext: String): String {
        val plainBytes = plaintext.toByteArray(Charsets.UTF_8)
        val cipherBytes = keystoreHelper.encrypt(alias, plainBytes)
        val encoded = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
        Arrays.fill(plainBytes, 0)
        return encoded
    }

    fun decryptString(alias: String, cipherText: String): String {
        val cipherBytes = Base64.decode(cipherText, Base64.NO_WRAP)
        val plainBytes = keystoreHelper.decrypt(alias, cipherBytes)
        val result = String(plainBytes, Charsets.UTF_8)
        Arrays.fill(plainBytes, 0)
        Arrays.fill(cipherBytes, 0)
        return result
    }
}
