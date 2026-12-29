package com.mmoosbac.brewersapp.profile.presentation.states

data class LoggedInState(
    val isLoading: Boolean = false,
    val logoutError: Int? = null
)

