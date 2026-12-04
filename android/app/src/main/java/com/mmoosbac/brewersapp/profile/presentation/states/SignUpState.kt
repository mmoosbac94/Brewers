package com.mmoosbac.brewersapp.profile.presentation.states

data class SignUpState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false,
    val passwordsMatch: Boolean = true,
    val isSubmitEnabled: Boolean = false
)

