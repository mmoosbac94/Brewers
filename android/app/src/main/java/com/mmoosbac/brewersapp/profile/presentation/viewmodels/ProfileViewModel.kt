package com.mmoosbac.brewersapp.profile.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mmoosbac.brewersapp.R
import com.mmoosbac.brewersapp.profile.domain.AuthDataSource
import com.mmoosbac.brewersapp.profile.domain.AuthError
import com.mmoosbac.brewersapp.profile.domain.AuthResult
import com.mmoosbac.brewersapp.profile.domain.AuthSessionStatus
import com.mmoosbac.brewersapp.profile.presentation.actions.ProfileAction
import com.mmoosbac.brewersapp.profile.presentation.events.ProfileEvent
import com.mmoosbac.brewersapp.profile.presentation.states.ProfileState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authDataSource: AuthDataSource
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    private val _events = Channel<ProfileEvent>()
    val events = _events.receiveAsFlow()

    private var sessionJob: Job? = null

    init {
        observeSession()
    }

    fun onAction(action: ProfileAction) {
        if (_state.value.isLoading) return

        when (action) {
            is ProfileAction.UpdateEmail -> _state.update { it.copy(email = action.email, emailError = null, signInError = null) }
            is ProfileAction.UpdatePassword -> _state.update { it.copy(password = action.password, passwordError = null, signInError = null) }
            is ProfileAction.TogglePasswordVisibility -> _state.update { it.copy(passwordVisible = !it.passwordVisible) }
            ProfileAction.SignIn -> signIn()
            ProfileAction.RetrySession -> observeSession()
            ProfileAction.OnSignUpClick -> if (_state.value.sessionStatus == AuthSessionStatus.SignedOut) {
                viewModelScope.launch { _events.send(ProfileEvent.NavigateToSignUp) }
            }
        }
    }

    private fun observeSession() {
        sessionJob?.cancel()
        _state.update { it.copy(sessionStatus = AuthSessionStatus.Initializing) }
        sessionJob = viewModelScope.launch {
            authDataSource.sessionStatus.collect { status ->
                _state.update {
                    it.copy(
                        sessionStatus = status,
                        password = if (status is AuthSessionStatus.SignedIn) "" else it.password,
                        signInError = if (status is AuthSessionStatus.SignedIn) null else it.signInError
                    )
                }
            }
        }
    }

    private fun signIn() {
        val current = _state.value
        if (current.isLoading || current.sessionStatus != AuthSessionStatus.SignedOut) return

        val email = current.email.trim()
        val emailError = if (email.isEmpty()) R.string.signup_email_required else null
        val passwordError = if (current.password.isEmpty()) R.string.signup_password_required else null
        val valid = emailError == null && passwordError == null
        _state.update {
            it.copy(emailError = emailError, passwordError = passwordError, signInError = null, isLoading = valid)
        }
        if (!valid) return

        viewModelScope.launch {
            when (val result = authDataSource.signIn(email, current.password)) {
                AuthResult.Success -> _state.update { it.copy(isLoading = false, password = "") }
                is AuthResult.Failure -> _state.update {
                    it.copy(
                        isLoading = false,
                        signInError = if (it.sessionStatus is AuthSessionStatus.SignedIn) null else result.error.toMessage()
                    )
                }
            }
        }
    }

    private fun AuthError.toMessage(): Int = when (this) {
        AuthError.CONFIGURATION -> R.string.signin_error_configuration
        AuthError.INVALID_CREDENTIALS -> R.string.signin_error_credentials
        AuthError.EMAIL_NOT_CONFIRMED -> R.string.signin_error_unconfirmed
        AuthError.SESSION_UNAVAILABLE -> R.string.signin_error_session
        AuthError.PROVIDER -> R.string.signin_error_provider
        AuthError.NETWORK -> R.string.signup_error_network
        AuthError.UNKNOWN -> R.string.signin_error_unknown
    }
}

