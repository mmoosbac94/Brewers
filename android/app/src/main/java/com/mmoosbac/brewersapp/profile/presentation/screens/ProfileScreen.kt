package com.mmoosbac.brewersapp.profile.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mmoosbac.brewersapp.R
import com.mmoosbac.brewersapp.profile.domain.AuthError
import com.mmoosbac.brewersapp.profile.domain.AuthSessionStatus
import com.mmoosbac.brewersapp.profile.presentation.actions.LoggedInAction
import com.mmoosbac.brewersapp.profile.presentation.actions.ProfileAction
import com.mmoosbac.brewersapp.profile.presentation.events.ProfileEvent
import com.mmoosbac.brewersapp.profile.presentation.states.ProfileState
import com.mmoosbac.brewersapp.profile.presentation.states.LoggedInState
import com.mmoosbac.brewersapp.profile.presentation.viewmodels.LoggedInViewModel
import com.mmoosbac.brewersapp.profile.presentation.viewmodels.ProfileViewModel
import com.mmoosbac.brewersapp.ui.theme.BrewersAppTheme
import com.mmoosbac.brewersapp.ui.util.ObserveAsEvents

@Composable
fun ProfileRoot(
    onNavigateToSignUp: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
    loggedInViewModel: LoggedInViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val loggedInState by loggedInViewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            ProfileEvent.NavigateToSignUp -> onNavigateToSignUp()
        }
    }

    ProfileScreen(
        state = state,
        onAction = viewModel::onAction,
        loggedInState = loggedInState,
        onLoggedInAction = loggedInViewModel::onAction
    )
}

@Composable
fun ProfileScreen(
    state: ProfileState,
    onAction: (ProfileAction) -> Unit,
    loggedInState: LoggedInState,
    onLoggedInAction: (LoggedInAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (val status = state.sessionStatus) {
        AuthSessionStatus.SignedOut -> SignInForm(state, onAction, modifier)
        AuthSessionStatus.Initializing, AuthSessionStatus.Refreshing -> Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(stringResource(R.string.signin_checking))
        }
        is AuthSessionStatus.SignedIn -> LoggedInScreen(
            email = status.email,
            state = loggedInState,
            onAction = onLoggedInAction,
            modifier = modifier
        )
        is AuthSessionStatus.RefreshFailed, is AuthSessionStatus.Failure -> {
            val error = when (status) {
                is AuthSessionStatus.RefreshFailed -> status.error
                is AuthSessionStatus.Failure -> status.error
                else -> error("Unexpected session status")
            }
            Column(
                modifier = modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val message = when {
                    status is AuthSessionStatus.RefreshFailed -> R.string.signin_refresh_failed
                    error == AuthError.CONFIGURATION -> R.string.signin_error_configuration
                    error == AuthError.NETWORK -> R.string.signup_error_network
                    else -> R.string.signin_error_session
                }
                Text(stringResource(message), color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { onAction(ProfileAction.RetrySession) }) {
                    Text(stringResource(R.string.signin_retry))
                }
            }
        }
    }
}

@Composable
private fun SignInForm(state: ProfileState, onAction: (ProfileAction) -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxSize().imePadding().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(48.dp))
            OutlinedTextField(
                value = state.email,
                onValueChange = { onAction(ProfileAction.UpdateEmail(it)) },
                enabled = !state.isLoading,
                label = { Text(stringResource(R.string.signup_email)) },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = state.emailError != null,
                supportingText = state.emailError?.let { error -> { Text(stringResource(error)) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = state.password,
                onValueChange = { onAction(ProfileAction.UpdatePassword(it)) },
                enabled = !state.isLoading,
                label = { Text(stringResource(R.string.signup_password)) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { onAction(ProfileAction.TogglePasswordVisibility) }, enabled = !state.isLoading) {
                        Icon(
                            imageVector = if (state.passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = stringResource(
                                if (state.passwordVisible) R.string.signup_hide_password else R.string.signup_show_password
                            )
                        )
                    }
                },
                visualTransformation = if (state.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = state.passwordError != null,
                supportingText = state.passwordError?.let { error -> { Text(stringResource(error)) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            state.signInError?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(stringResource(it), color = MaterialTheme.colorScheme.error)
            }
        }

        Button(
            onClick = { onAction(ProfileAction.SignIn) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.signin_submit), style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = { onAction(ProfileAction.OnSignUpClick) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
        ) {
            Text(stringResource(R.string.signin_register), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    BrewersAppTheme {
        ProfileScreen(
            state = ProfileState(sessionStatus = AuthSessionStatus.SignedOut, email = "max@example.com"),
            onAction = {},
            loggedInState = LoggedInState(),
            onLoggedInAction = {}
        )
    }
}
