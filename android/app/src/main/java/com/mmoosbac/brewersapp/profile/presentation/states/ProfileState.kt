package com.mmoosbac.brewersapp.profile.presentation.states

data class ProfileState(
    val username: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false
)

