package com.mmoosbac.brewersapp.profile.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mmoosbac.brewersapp.profile.presentation.actions.LoggedInAction
import com.mmoosbac.brewersapp.profile.presentation.events.LoggedInEvent
import com.mmoosbac.brewersapp.profile.presentation.states.LoggedInState
import com.mmoosbac.brewersapp.profile.presentation.viewmodels.LoggedInViewModel
import com.mmoosbac.brewersapp.ui.util.ObserveAsEvents

@Composable
fun LoggedInRoot(
    onNavigateToLogin: () -> Unit,
    viewModel: LoggedInViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            LoggedInEvent.NavigateToLogin -> onNavigateToLogin()
        }
    }

    LoggedInScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun LoggedInScreen(
    state: LoggedInState,
    onAction: (LoggedInAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = state.username,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { onAction(LoggedInAction.OnLogoutClick) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "Abmelden",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoggedInScreenPreview() {
    LoggedInScreen(
        state = LoggedInState(username = "Max Mustermann", email = "max@example.com"),
        onAction = {}
    )
}

