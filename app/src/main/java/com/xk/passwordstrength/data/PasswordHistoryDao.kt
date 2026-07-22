package com.xk.passwordstrength.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PasswordHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PasswordHistoryEntity): Long

    @Query("SELECT * FROM password_history ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PasswordHistoryEntity>>

    @Query("SELECT * FROM password_history WHERE categoryLabel = :category ORDER BY createdAt DESC")
    fun observeByCategory(category: String): Flow<List<PasswordHistoryEntity>>

    @Query("SELECT * FROM password_history WHERE categoryLabel LIKE '%' || :query || '%' OR encryptedPassword LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun search(query: String): Flow<List<PasswordHistoryEntity>>

    @Query("SELECT * FROM password_history WHERE tier = :tier ORDER BY createdAt DESC")
    fun observeByTier(tier: String): Flow<List<PasswordHistoryEntity>>

    @Query("DELETE FROM password_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM password_history")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM password_history")
    suspend fun count(): Int
}
