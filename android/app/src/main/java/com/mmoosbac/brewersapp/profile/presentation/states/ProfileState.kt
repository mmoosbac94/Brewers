package com.mmoosbac.brewersapp.profile.presentation.states

import com.mmoosbac.brewersapp.profile.domain.AuthSessionStatus

data class ProfileState(
    val sessionStatus: AuthSessionStatus = AuthSessionStatus.Initializing,
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: Int? = null,
    val passwordError: Int? = null,
    val signInError: Int? = null
)

