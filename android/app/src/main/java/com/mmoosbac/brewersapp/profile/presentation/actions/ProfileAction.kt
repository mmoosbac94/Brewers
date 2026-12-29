package com.mmoosbac.brewersapp.profile.presentation.actions

sealed interface ProfileAction {
    data class UpdateEmail(val email: String) : ProfileAction
    data class UpdatePassword(val password: String) : ProfileAction
    data object TogglePasswordVisibility : ProfileAction
    data object SignIn : ProfileAction
    data object RetrySession : ProfileAction
    data object OnSignUpClick : ProfileAction
}

