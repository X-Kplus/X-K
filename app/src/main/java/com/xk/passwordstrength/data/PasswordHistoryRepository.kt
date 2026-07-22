package com.xk.passwordstrength.data

import com.xk.passwordstrength.security.CryptoManager
import com.xk.passwordstrength.security.KeystoreHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Repository that manages encrypted password history via Room + SQLCipher.
 *
 * Passwords are encrypted before being written to the database and decrypted
 * when read back for display.
 */
class PasswordHistoryRepository(
    private val dao: PasswordHistoryDao,
    private val cryptoManager: CryptoManager
) {

    fun observeAll(): Flow<List<HistoryEntry>> =
        dao.observeAll().map { list -> list.map { it.toView() } }

    fun observeByTier(tier: String): Flow<List<HistoryEntry>> =
        dao.observeByTier(tier).map { list -> list.map { it.toView() } }

    fun search(query: String): Flow<List<HistoryEntry>> =
        dao.search(query).map { list -> list.map { it.toView() } }

    suspend fun save(
        password: String,
        score: Int,
        tier: String,
        entropyBits: Double,
        categoryLabel: String,
        createdAt: Long = System.currentTimeMillis()
    ): Long {
        val encrypted = cryptoManager.encryptString(KeystoreHelper.DB_KEY_ALIAS, password)
        val entity = PasswordHistoryEntity(
            encryptedPassword = encrypted,
            length = password.length,
            score = score,
            tier = tier,
            entropyBits = entropyBits,
            categoryLabel = categoryLabel,
            createdAt = createdAt
        )
        return dao.insert(entity)
    }

    suspend fun deleteById(id: Long) = dao.deleteById(id)
    suspend fun deleteAll() = dao.deleteAll()
    suspend fun count() = dao.count()

    private fun PasswordHistoryEntity.toView(): HistoryEntry {
        val decrypted = try {
            cryptoManager.decryptString(KeystoreHelper.DB_KEY_ALIAS, encryptedPassword)
        } catch (e: Exception) {
            ""
        }
        return HistoryEntry(
            id = id,
            password = decrypted,
            length = length,
            score = score,
            tier = tier,
            entropyBits = entropyBits,
            categoryLabel = categoryLabel,
            createdAt = createdAt
        )
    }
}

/**
 * View model for a single history entry (decrypted password + metadata).
 */
data class HistoryEntry(
    val id: Long,
    val password: String,
    val length: Int,
    val score: Int,
    val tier: String,
    val entropyBits: Double,
    val categoryLabel: String,
    val createdAt: Long
) {
    fun formattedDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        sdf.timeZone = TimeZone.getDefault()
        return sdf.format(java.util.Date(createdAt))
    }
}
