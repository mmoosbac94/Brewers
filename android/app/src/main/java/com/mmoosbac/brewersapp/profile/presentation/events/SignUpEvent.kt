package com.mmoosbac.brewersapp.profile.presentation.events

sealed interface SignUpEvent {
    data object NavigateToRegistrationSuccess : SignUpEvent
}

