package com.xk.passwordstrength.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Encrypted password history entry.
 * The [encryptedPassword] field stores the AES-256-GCM-encrypted Base64 payload.
 * Analysis metadata (score, entropy, tier) is stored in plaintext since it is non-sensitive.
 */
@Entity(tableName = "password_history")
data class PasswordHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val encryptedPassword: String,
    val length: Int,
    val score: Int,
    val tier: String,
    val entropyBits: Double,
    val categoryLabel: String,
    val createdAt: Long
)
