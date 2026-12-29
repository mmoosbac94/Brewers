package com.mmoosbac.brewersapp.profile.presentation.viewmodels

import com.mmoosbac.brewersapp.R
import com.mmoosbac.brewersapp.profile.domain.AccessTokenResult
import com.mmoosbac.brewersapp.profile.domain.AuthDataSource
import com.mmoosbac.brewersapp.profile.domain.AuthError
import com.mmoosbac.brewersapp.profile.domain.AuthResult
import com.mmoosbac.brewersapp.profile.domain.AuthSessionStatus
import com.mmoosbac.brewersapp.profile.domain.SignUpResult
import com.mmoosbac.brewersapp.profile.presentation.actions.LoggedInAction
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoggedInViewModelTest {
    private val source = FakeAuthDataSource()
    private lateinit var model: LoggedInViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        model = LoggedInViewModel(source)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `logout blocks repeated taps and waits for session state`() = runTest {
        runCurrent()
        model.onAction(LoggedInAction.OnLogoutClick)
        model.onAction(LoggedInAction.OnLogoutClick)
        assertTrue(model.state.value.isLoading)
        runCurrent()
        assertEquals(1, source.calls)
        assertEquals(AuthSessionStatus.SignedIn("user@example.com"), source.sessionStatus.value)

        source.sessionStatus.value = AuthSessionStatus.SignedOut
        source.result.complete(AuthResult.Success)
        runCurrent()
        assertFalse(model.state.value.isLoading)
        assertNull(model.state.value.logoutError)
        assertEquals(AuthSessionStatus.SignedOut, source.sessionStatus.value)
    }

    @Test
    fun `logout failure stays signed in shows error and allows retry`() = runTest {
        runCurrent()
        source.result.complete(AuthResult.Failure(AuthError.NETWORK))
        model.onAction(LoggedInAction.OnLogoutClick)
        runCurrent()
        assertEquals(AuthSessionStatus.SignedIn("user@example.com"), source.sessionStatus.value)
        assertFalse(model.state.value.isLoading)
        assertEquals(R.string.signup_error_network, model.state.value.logoutError)

        source.result = CompletableDeferred()
        model.onAction(LoggedInAction.OnLogoutClick)
        assertTrue(model.state.value.isLoading)
        assertNull(model.state.value.logoutError)
        runCurrent()
        assertEquals(2, source.calls)
        source.sessionStatus.value = AuthSessionStatus.SignedOut
        source.result.complete(AuthResult.Success)
        runCurrent()
        assertFalse(model.state.value.isLoading)
        assertNull(model.state.value.logoutError)
    }

    @Test
    fun `provider and configuration failures are visible`() = runTest {
        runCurrent()
        for ((error, message) in listOf(
            AuthError.CONFIGURATION to R.string.logout_error_configuration,
            AuthError.SESSION_UNAVAILABLE to R.string.logout_error_session,
            AuthError.PROVIDER to R.string.logout_error_generic,
            AuthError.UNKNOWN to R.string.logout_error_generic
        )) {
            source.result = CompletableDeferred(AuthResult.Failure(error))
            model.onAction(LoggedInAction.OnLogoutClick)
            runCurrent()
            assertEquals(message, model.state.value.logoutError)
            assertFalse(model.state.value.isLoading)
        }
    }

    @Test
    fun `session loss clears old error and ignores late logout failure`() = runTest {
        runCurrent()
        model.onAction(LoggedInAction.OnLogoutClick)
        runCurrent()
        source.sessionStatus.value = AuthSessionStatus.SignedOut
        runCurrent()
        source.result.complete(AuthResult.Failure(AuthError.NETWORK))
        runCurrent()
        assertFalse(model.state.value.isLoading)
        assertNull(model.state.value.logoutError)

        source.sessionStatus.value = AuthSessionStatus.SignedIn("other@example.com")
        runCurrent()
        assertNull(model.state.value.logoutError)
    }

    private class FakeAuthDataSource : AuthDataSource {
        override val sessionStatus = MutableStateFlow<AuthSessionStatus>(AuthSessionStatus.SignedIn("user@example.com"))
        var result = CompletableDeferred<AuthResult>()
        var calls = 0

        override suspend fun signOut(): AuthResult {
            calls++
            return result.await()
        }

        override suspend fun signIn(email: String, password: String): AuthResult = error("Not used")
        override suspend fun signUp(email: String, password: String): SignUpResult = error("Not used")
        override fun currentAccessToken(): AccessTokenResult = error("Not used")
    }
}
