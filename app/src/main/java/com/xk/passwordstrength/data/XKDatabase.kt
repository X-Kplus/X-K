package com.xk.passwordstrength.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.xk.passwordstrength.security.SqlCipherPassphraseProvider
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

/**
 * SQLCipher-encrypted Room database.
 *
 * The [SupportFactory] applies the SQLCipher passphrase (provided by the
 * [SqlCipherPassphraseProvider]) at the SQLite open callback. The passphrase is
 * loaded from the encrypted on-disk blob (decrypted via Android KeyStore) at first
 * use and persisted for subsequent runs.
 */
@Database(
    entities = [PasswordHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class XKDatabase : RoomDatabase() {
    abstract fun passwordHistoryDao(): PasswordHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: XKDatabase? = null

        fun getInstance(context: Context, passphraseProvider: SqlCipherPassphraseProvider): XKDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: build(context, passphraseProvider).also { INSTANCE = it }
            }
        }

        private fun build(context: Context, passphraseProvider: SqlCipherPassphraseProvider): XKDatabase {
            // Initialize SQLCipher native libraries.
            SQLiteDatabase.loadLibs(context)

            val passphrase = passphraseProvider.getPassphrase()
            val factory = SupportFactory(SQLiteDatabase.getBytes(passphrase))

            return Room.databaseBuilder(
                context.applicationContext,
                XKDatabase::class.java,
                "xk_password_history.db"
            )
                .openHelperFactory { factory }
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}
