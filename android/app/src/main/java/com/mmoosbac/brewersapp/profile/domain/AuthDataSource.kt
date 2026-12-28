package com.mmoosbac.brewersapp.profile.domain

interface AuthDataSource {
    suspend fun signUp(email: String, password: String): SignUpResult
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
