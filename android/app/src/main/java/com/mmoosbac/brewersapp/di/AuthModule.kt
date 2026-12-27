package com.mmoosbac.brewersapp.di

import com.mmoosbac.brewersapp.profile.data.SupabaseAuthDataSource
import com.mmoosbac.brewersapp.profile.domain.AuthDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    @Binds
    @Singleton
    abstract fun bindAuthDataSource(dataSource: SupabaseAuthDataSource): AuthDataSource
}
