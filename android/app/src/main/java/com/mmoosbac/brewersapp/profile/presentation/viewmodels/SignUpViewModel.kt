package com.mmoosbac.brewersapp.profile.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mmoosbac.brewersapp.R
import com.mmoosbac.brewersapp.profile.domain.AuthDataSource
import com.mmoosbac.brewersapp.profile.domain.SignUpError
import com.mmoosbac.brewersapp.profile.domain.SignUpResult
import com.mmoosbac.brewersapp.profile.domain.usecase.ValidatePasswordsMatchUseCase
import com.mmoosbac.brewersapp.profile.presentation.actions.SignUpAction
import com.mmoosbac.brewersapp.profile.presentation.events.RegistrationOutcome
import com.mmoosbac.brewersapp.profile.presentation.events.SignUpEvent
import com.mmoosbac.brewersapp.profile.presentation.states.SignUpState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val validatePasswordsMatch: ValidatePasswordsMatchUseCase,
    private val authDataSource: AuthDataSource
) : ViewModel() {

    private val _state = MutableStateFlow(SignUpState())
    val state = _state.asStateFlow()

    private val _events = Channel<SignUpEvent>()
    val events = _events.receiveAsFlow()

    fun onAction(action: SignUpAction) {
        if (_state.value.isLoading) return

        when (action) {
            is SignUpAction.UpdateEmail -> _state.update { it.copy(email = action.email, emailError = null, signUpError = null) }
            is SignUpAction.UpdatePassword -> _state.update { it.copy(password = action.password, passwordError = null, confirmPasswordError = null, signUpError = null) }
            is SignUpAction.UpdateConfirmPassword -> _state.update { it.copy(confirmPassword = action.confirmPassword, confirmPasswordError = null, signUpError = null) }
            is SignUpAction.TogglePasswordVisibility -> _state.update { it.copy(passwordVisible = !it.passwordVisible) }
            is SignUpAction.ToggleConfirmPasswordVisibility -> _state.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }
            is SignUpAction.Submit -> submit()
        }
    }

    private fun submit() {
        val currentState = _state.value
        if (currentState.isLoading) return

        val email = currentState.email.trim()
        val emailError = when {
            email.isEmpty() -> R.string.signup_email_required
            !EMAIL_PATTERN.matches(email) -> R.string.signup_email_invalid
            else -> null
        }
        val passwordError = if (currentState.password.isEmpty()) R.string.signup_password_required else null
        val confirmPasswordError = when {
            currentState.confirmPassword.isEmpty() -> R.string.signup_confirm_password_required
            !validatePasswordsMatch(currentState.password, currentState.confirmPassword) -> R.string.signup_passwords_mismatch
            else -> null
        }
        val isValid = emailError == null && passwordError == null && confirmPasswordError == null
        _state.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError,
                signUpError = null,
                isLoading = isValid
            )
        }
        if (!isValid) return

        viewModelScope.launch {
            when (val result = authDataSource.signUp(email, currentState.password)) {
                SignUpResult.Registered ->
                    _events.send(SignUpEvent.NavigateToRegistrationSuccess(RegistrationOutcome.REGISTERED))
                SignUpResult.EmailConfirmationRequired ->
                    _events.send(SignUpEvent.NavigateToRegistrationSuccess(RegistrationOutcome.EMAIL_CONFIRMATION_REQUIRED))
                is SignUpResult.Failure -> _state.update {
                    it.copy(isLoading = false, signUpError = result.error.toMessage())
                }
            }
        }
    }

    private fun SignUpError.toMessage(): Int = when (this) {
        SignUpError.CONFIGURATION -> R.string.signup_error_configuration
        SignUpError.INVALID_EMAIL -> R.string.signup_email_invalid
        SignUpError.PASSWORD_REJECTED -> R.string.signup_error_password_rejected
        SignUpError.EMAIL_ALREADY_REGISTERED -> R.string.signup_error_email_exists
        SignUpError.PROVIDER -> R.string.signup_error_provider
        SignUpError.NETWORK -> R.string.signup_error_network
        SignUpError.UNKNOWN -> R.string.signup_error_unknown
    }

    private companion object {
        private const val LOCAL_PART = "[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+"
        private const val DOMAIN_LABEL = "[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?"
        val EMAIL_PATTERN = Regex("^$LOCAL_PART(?:\\.$LOCAL_PART)*@(?:$DOMAIN_LABEL\\.)+$DOMAIN_LABEL$")
    }
}
