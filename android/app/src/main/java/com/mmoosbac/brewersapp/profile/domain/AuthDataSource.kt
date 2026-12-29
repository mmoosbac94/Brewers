package com.mmoosbac.brewersapp.profile.domain

import kotlinx.coroutines.flow.Flow

interface AuthDataSource {
    val sessionStatus: Flow<AuthSessionStatus>

    suspend fun signUp(email: String, password: String): SignUpResult
    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun signOut(): AuthResult
    fun currentAccessToken(): AccessTokenResult
}

sealed interface AuthSessionStatus {
    data object Initializing : AuthSessionStatus
    data object SignedOut : AuthSessionStatus
    data class SignedIn(val email: String?) : AuthSessionStatus
    data object Refreshing : AuthSessionStatus
    data class RefreshFailed(val error: AuthError) : AuthSessionStatus
    data class Failure(val error: AuthError) : AuthSessionStatus
}

sealed interface AuthResult {
    data object Success : AuthResult
    data class Failure(val error: AuthError) : AuthResult
}

enum class AuthError {
    CONFIGURATION,
    INVALID_CREDENTIALS,
    EMAIL_NOT_CONFIRMED,
    SESSION_UNAVAILABLE,
    PROVIDER,
    NETWORK,
    UNKNOWN
}

sealed interface AccessTokenResult {
    class Available(val accessToken: String) : AccessTokenResult {
        override fun toString(): String = "Available(accessToken=[redacted])"
    }

    data class Unavailable(val status: AuthSessionStatus) : AccessTokenResult
}

sealed interface SignUpResult {
    data object Registered : SignUpResult
    data object EmailConfirmationRequired : SignUpResult
    data class Failure(val error: SignUpError) : SignUpResult
}

enum class SignUpError {
    CONFIGURATION,
    INVALID_EMAIL,
    PASSWORD_REJECTED,
    EMAIL_ALREADY_REGISTERED,
    PROVIDER,
    NETWORK,
    UNKNOWN
}
