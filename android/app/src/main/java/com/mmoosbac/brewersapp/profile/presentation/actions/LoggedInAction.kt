package com.mmoosbac.brewersapp.profile.presentation.actions
sealed interface LoggedInAction {
    data object OnLogoutClick : LoggedInAction
}
