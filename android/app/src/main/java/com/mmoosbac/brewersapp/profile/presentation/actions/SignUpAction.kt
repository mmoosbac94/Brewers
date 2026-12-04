package com.mmoosbac.brewersapp.profile.presentation.actions

sealed interface SignUpAction {
    data class UpdateUsername(val username: String) : SignUpAction
    data class UpdateEmail(val email: String) : SignUpAction
    data class UpdatePassword(val password: String) : SignUpAction
    data class UpdateConfirmPassword(val confirmPassword: String) : SignUpAction
    object TogglePasswordVisibility : SignUpAction
    object ToggleConfirmPasswordVisibility : SignUpAction
    object Submit : SignUpAction
}

