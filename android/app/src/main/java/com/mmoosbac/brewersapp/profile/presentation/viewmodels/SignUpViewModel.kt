package com.mmoosbac.brewersapp.profile.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mmoosbac.brewersapp.profile.domain.usecase.ValidatePasswordsMatchUseCase
import com.mmoosbac.brewersapp.profile.presentation.actions.SignUpAction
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
    private val validatePasswordsMatch: ValidatePasswordsMatchUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SignUpState())
    val state = _state.asStateFlow()

    private val _events = Channel<SignUpEvent>()
    val events = _events.receiveAsFlow()

    fun onAction(action: SignUpAction) {
        when (action) {
            is SignUpAction.UpdateUsername -> _state.update { recalculate(it.copy(username = action.username)) }
            is SignUpAction.UpdateEmail -> _state.update { recalculate(it.copy(email = action.email)) }
            is SignUpAction.UpdatePassword -> _state.update { recalculate(it.copy(password = action.password)) }
            is SignUpAction.UpdateConfirmPassword -> _state.update { recalculate(it.copy(confirmPassword = action.confirmPassword)) }
            is SignUpAction.TogglePasswordVisibility -> _state.update { it.copy(passwordVisible = !it.passwordVisible) }
            is SignUpAction.ToggleConfirmPasswordVisibility -> _state.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }
            is SignUpAction.Submit -> {
                // TODO: Registrierungs-Logik
                viewModelScope.launch {
                    _events.send(SignUpEvent.NavigateToRegistrationSuccess)
                }
            }
        }
    }

    private fun recalculate(state: SignUpState): SignUpState {
        val passwordsMatch = state.confirmPassword.isEmpty() || validatePasswordsMatch(state.password, state.confirmPassword)
        val passwordsConfirmed = state.confirmPassword.isNotEmpty() && validatePasswordsMatch(state.password, state.confirmPassword)
        return state.copy(
            passwordsMatch = passwordsMatch,
            isSubmitEnabled = passwordsConfirmed
                && state.password.isNotEmpty()
                && state.username.isNotEmpty()
                && state.email.isNotEmpty()
        )
    }
}
