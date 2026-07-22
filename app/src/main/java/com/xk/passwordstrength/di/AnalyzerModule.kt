package com.xk.passwordstrength.di

import com.xk.passwordstrength.domain.PasswordAnalyzer
import com.xk.passwordstrength.domain.PasswordGenerator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AnalyzerModule {

    @Provides
    @Singleton
    fun providePasswordAnalyzer(): PasswordAnalyzer = PasswordAnalyzer()

    @Provides
    @Singleton
    fun providePasswordGenerator(): PasswordGenerator = PasswordGenerator()
}
