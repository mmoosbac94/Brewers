package com.mmoosbac.brewersapp.profile.presentation.events

sealed interface ProfileEvent {
    data object NavigateToSignUp : ProfileEvent
    data object NavigateToLoggedIn : ProfileEvent
}

