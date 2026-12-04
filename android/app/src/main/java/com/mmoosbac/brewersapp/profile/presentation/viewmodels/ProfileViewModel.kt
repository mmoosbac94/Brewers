package com.mmoosbac.brewersapp.profile.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mmoosbac.brewersapp.profile.presentation.actions.ProfileAction
import com.mmoosbac.brewersapp.profile.presentation.events.ProfileEvent
import com.mmoosbac.brewersapp.profile.presentation.states.ProfileState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    private val _events = Channel<ProfileEvent>()
    val events = _events.receiveAsFlow()

    fun onAction(action: ProfileAction) {
        when (action) {
            is ProfileAction.UpdateUsername -> _state.update { it.copy(username = action.username) }
            is ProfileAction.UpdatePassword -> _state.update { it.copy(password = action.password) }
            is ProfileAction.TogglePasswordVisibility -> _state.update { it.copy(passwordVisible = !it.passwordVisible) }
            is ProfileAction.SignIn -> viewModelScope.launch {
                _events.send(ProfileEvent.NavigateToLoggedIn)
            }
            ProfileAction.OnSignUpClick -> viewModelScope.launch {
                _events.send(ProfileEvent.NavigateToSignUp)
            }
        }
    }
}

