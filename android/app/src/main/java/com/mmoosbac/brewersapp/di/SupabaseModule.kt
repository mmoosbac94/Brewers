package com.mmoosbac.brewersapp.di

import com.mmoosbac.brewersapp.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.logging.LogLevel
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SupabaseModule {

    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient {
        val url = BuildConfig.SUPABASE_URL.takeIf(String::isNotBlank)
            ?: throw SupabaseConfigurationException("SUPABASE_URL")
        val publishableKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY.takeIf(String::isNotBlank)
            ?: throw SupabaseConfigurationException("SUPABASE_PUBLISHABLE_KEY")

        return createSupabaseClient(url, publishableKey) {
            defaultLogLevel = LogLevel.NONE
            install(Auth)
        }
    }
}

class SupabaseConfigurationException(missingValue: String) :
    IllegalStateException("Missing required Supabase configuration: $missingValue")
