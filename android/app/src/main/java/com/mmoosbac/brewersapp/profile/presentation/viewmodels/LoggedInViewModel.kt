package com.mmoosbac.brewersapp.profile.presentation.viewmodels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mmoosbac.brewersapp.profile.presentation.actions.LoggedInAction
import com.mmoosbac.brewersapp.profile.presentation.events.LoggedInEvent
import com.mmoosbac.brewersapp.profile.presentation.states.LoggedInState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoggedInViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(
        LoggedInState(
            username = "Max Mustermann",
            email = "max@example.com"
        )
    )
    val state = _state.asStateFlow()
    private val _events = Channel<LoggedInEvent>()
    val events = _events.receiveAsFlow()
    fun onAction(action: LoggedInAction) {
        when (action) {
            LoggedInAction.OnLogoutClick -> viewModelScope.launch {
                _events.send(LoggedInEvent.NavigateToLogin)
            }
        }
    }
}
