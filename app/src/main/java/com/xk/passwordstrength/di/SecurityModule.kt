package com.xk.passwordstrength.di

import com.xk.passwordstrength.security.ClipboardManagerWrapper
import com.xk.passwordstrength.security.CryptoManager
import com.xk.passwordstrength.security.KeystoreHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideKeystoreHelper(): KeystoreHelper = KeystoreHelper()

    @Provides
    @Singleton
    fun provideCryptoManager(keystoreHelper: KeystoreHelper): CryptoManager =
        CryptoManager(keystoreHelper)

    @Provides
    @Singleton
    fun provideClipboardManagerWrapper(
        @ApplicationContext context: Context
    ): ClipboardManagerWrapper {
        val systemClipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        return ClipboardManagerWrapper(context, systemClipboard)
    }
}
