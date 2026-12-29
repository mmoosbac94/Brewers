package com.mmoosbac.brewersapp.profile.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mmoosbac.brewersapp.R
import com.mmoosbac.brewersapp.profile.domain.AuthDataSource
import com.mmoosbac.brewersapp.profile.domain.AuthError
import com.mmoosbac.brewersapp.profile.domain.AuthResult
import com.mmoosbac.brewersapp.profile.domain.AuthSessionStatus
import com.mmoosbac.brewersapp.profile.presentation.actions.LoggedInAction
import com.mmoosbac.brewersapp.profile.presentation.states.LoggedInState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoggedInViewModel @Inject constructor(
    private val authDataSource: AuthDataSource
) : ViewModel() {
    private val _state = MutableStateFlow(LoggedInState())
    val state = _state.asStateFlow()
    private var sessionGeneration = 0

    init {
        viewModelScope.launch {
            authDataSource.sessionStatus.collect { status ->
                if (status !is AuthSessionStatus.SignedIn) {
                    sessionGeneration++
                    _state.update { it.copy(logoutError = null) }
                }
            }
        }
    }

    fun onAction(action: LoggedInAction) {
        when (action) {
            LoggedInAction.OnLogoutClick -> logout()
        }
    }

    private fun logout() {
        if (_state.value.isLoading) return
        val requestGeneration = sessionGeneration
        _state.update { it.copy(isLoading = true, logoutError = null) }
        viewModelScope.launch {
            when (val result = authDataSource.signOut()) {
                AuthResult.Success -> _state.update { it.copy(isLoading = false) }
                is AuthResult.Failure -> _state.update {
                    it.copy(
                        isLoading = false,
                        logoutError = if (sessionGeneration == requestGeneration) result.error.toMessage() else null
                    )
                }
            }
        }
    }

    private fun AuthError.toMessage(): Int = when (this) {
        AuthError.NETWORK -> R.string.signup_error_network
        AuthError.CONFIGURATION -> R.string.logout_error_configuration
        AuthError.SESSION_UNAVAILABLE -> R.string.logout_error_session
        AuthError.INVALID_CREDENTIALS, AuthError.EMAIL_NOT_CONFIRMED,
        AuthError.PROVIDER, AuthError.UNKNOWN -> R.string.logout_error_generic
    }
}
