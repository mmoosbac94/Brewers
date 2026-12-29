package com.mmoosbac.brewersapp.profile.presentation.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mmoosbac.brewersapp.profile.domain.AuthError
import com.mmoosbac.brewersapp.profile.domain.AuthSessionStatus
import com.mmoosbac.brewersapp.profile.presentation.actions.ProfileAction
import com.mmoosbac.brewersapp.profile.presentation.states.ProfileState
import com.mmoosbac.brewersapp.ui.theme.BrewersAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProfileScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun profileTracksSessionWithoutShowingStaleAuthenticatedContent() {
        var state by mutableStateOf(ProfileState())
        composeRule.setContent {
            BrewersAppTheme { ProfileScreen(state = state, onAction = {}) }
        }

        composeRule.onNodeWithText("Anmeldestatus wird überprüft …").assertIsDisplayed()
        composeRule.runOnIdle {
            state = state.copy(sessionStatus = AuthSessionStatus.SignedIn("user@example.com"))
        }
        composeRule.onNodeWithText("user@example.com").assertIsDisplayed()
        composeRule.onNodeWithText("Anmelden").assertDoesNotExist()

        composeRule.runOnIdle {
            state = state.copy(sessionStatus = AuthSessionStatus.SignedOut)
        }
        composeRule.onNodeWithText("user@example.com").assertDoesNotExist()
        composeRule.onNodeWithText("Anmelden").assertIsDisplayed()
    }

    @Test
    fun refreshFailureAllowsCheckingAgain() {
        var action: ProfileAction? = null
        composeRule.setContent {
            BrewersAppTheme {
                ProfileScreen(
                    state = ProfileState(sessionStatus = AuthSessionStatus.RefreshFailed(AuthError.NETWORK)),
                    onAction = { action = it }
                )
            }
        }

        composeRule.onNodeWithText("Die Sitzung konnte nicht erneuert werden. Die App versucht es automatisch erneut.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Erneut prüfen").performClick()
        composeRule.runOnIdle { assertEquals(ProfileAction.RetrySession, action) }
    }

    @Test
    fun loginAndRegistrationAreDisabledDuringRequest() {
        composeRule.setContent {
            BrewersAppTheme {
                ProfileScreen(
                    state = ProfileState(sessionStatus = AuthSessionStatus.SignedOut, isLoading = true),
                    onAction = {}
                )
            }
        }

        composeRule.onNodeWithText("Noch kein Konto? Registrieren").assertIsNotEnabled()
        composeRule.onNodeWithText("E-Mail").assertIsNotEnabled()
        composeRule.onNodeWithText("Passwort").assertIsNotEnabled()
    }
}
