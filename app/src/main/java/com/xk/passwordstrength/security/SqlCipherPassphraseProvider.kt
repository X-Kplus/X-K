package com.xk.passwordstrength.security

import android.content.Context
import android.util.Base64
import java.io.File
import java.security.SecureRandom

/**
 * Generates and persists a random passphrase used to open the SQLCipher-encrypted Room
 * database. The passphrase itself is stored at rest encrypted by the Android KeyStore.
 *
 * On first run, a 32-byte random passphrase is generated and encrypted to disk.
 * On subsequent runs, the encrypted blob is read and decrypted in memory.
 */
class SqlCipherPassphraseProvider(
    private val context: Context,
    private val keystoreHelper: KeystoreHelper
) {

    private val keyFile: File by lazy {
        File(context.noBackupFilesDir, PASSPHRASE_FILE)
    }

    /**
     * Returns the SQLCipher passphrase as a CharArray (caller is responsible for
     * zeroing it after use).
     */
    fun getPassphrase(): CharArray {
        if (keyFile.exists()) {
            val encrypted = Base64.decode(keyFile.readBytes(), Base64.NO_WRAP)
            val plain = keystoreHelper.decrypt(KeystoreHelper.DB_KEY_ALIAS, encrypted)
            val passphrase = String(plain, Charsets.UTF_8).toCharArray()
            Arrays2.fill(plain, 0)
            Arrays2.fill(encrypted, 0)
            return passphrase
        }

        // Generate a new 32-byte random passphrase (256 bits).
        val random = SecureRandom()
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        val passphrase = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val encrypted = keystoreHelper.encrypt(KeystoreHelper.DB_KEY_ALIAS, passphrase.toByteArray(Charsets.UTF_8))
        keyFile.parentFile?.mkdirs()
        keyFile.writeBytes(Base64.encode(encrypted, Base64.NO_WRAP))
        Arrays2.fill(bytes, 0)
        return passphrase.toCharArray()
    }

    companion object {
        private const val PASSPHRASE_FILE = "xk_db_passphrase.bin"
    }
}

/** Small util to avoid ambiguous Arrays import collisions. */
private object Arrays2 {
    fun fill(arr: ByteArray, value: Byte) {
        java.util.Arrays.fill(arr, value)
    }
}
