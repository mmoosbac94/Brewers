package com.mmoosbac.brewersapp.profile.presentation.actions

sealed interface ProfileAction {
    data class UpdateUsername(val username: String) : ProfileAction
    data class UpdatePassword(val password: String) : ProfileAction
    object TogglePasswordVisibility : ProfileAction
    object SignIn : ProfileAction
    object OnSignUpClick : ProfileAction
}

