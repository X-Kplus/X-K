package com.xk.passwordstrength.di

import android.content.Context
import com.xk.passwordstrength.data.PasswordHistoryDao
import com.xk.passwordstrength.data.PasswordHistoryRepository
import com.xk.passwordstrength.data.XKDatabase
import com.xk.passwordstrength.security.CryptoManager
import com.xk.passwordstrength.security.SqlCipherPassphraseProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideSqlCipherPassphraseProvider(
        @ApplicationContext context: Context,
        keystoreHelper: com.xk.passwordstrength.security.KeystoreHelper
    ): SqlCipherPassphraseProvider = SqlCipherPassphraseProvider(context, keystoreHelper)

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        passphraseProvider: SqlCipherPassphraseProvider
    ): XKDatabase = XKDatabase.getInstance(context, passphraseProvider)

    @Provides
    @Singleton
    fun providePasswordHistoryDao(db: XKDatabase): PasswordHistoryDao = db.passwordHistoryDao()

    @Provides
    @Singleton
    fun providePasswordHistoryRepository(
        dao: PasswordHistoryDao,
        cryptoManager: CryptoManager
    ): PasswordHistoryRepository = PasswordHistoryRepository(dao, cryptoManager)
}
