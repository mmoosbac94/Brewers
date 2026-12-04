package com.mmoosbac.brewersapp.profile.presentation.events
sealed interface LoggedInEvent {
    data object NavigateToLogin : LoggedInEvent
}
