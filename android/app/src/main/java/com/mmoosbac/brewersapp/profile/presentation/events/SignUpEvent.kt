package com.mmoosbac.brewersapp.profile.presentation.events

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
enum class RegistrationOutcome {
    REGISTERED,
    EMAIL_CONFIRMATION_REQUIRED
}

sealed interface SignUpEvent {
    data class NavigateToRegistrationSuccess(val outcome: RegistrationOutcome) : SignUpEvent
}

