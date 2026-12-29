package com.mmoosbac.brewersapp.profile.presentation.viewmodels

import com.mmoosbac.brewersapp.R
import com.mmoosbac.brewersapp.profile.domain.AccessTokenResult
import com.mmoosbac.brewersapp.profile.domain.AuthDataSource
import com.mmoosbac.brewersapp.profile.domain.AuthError
import com.mmoosbac.brewersapp.profile.domain.AuthResult
import com.mmoosbac.brewersapp.profile.domain.AuthSessionStatus
import com.mmoosbac.brewersapp.profile.domain.SignUpResult
import com.mmoosbac.brewersapp.profile.presentation.actions.ProfileAction
import com.mmoosbac.brewersapp.profile.presentation.events.ProfileEvent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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
class ProfileViewModelTest {
    private val source = FakeAuthDataSource()
    private lateinit var model: ProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        model = ProfileViewModel(source)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initialization blocks login until session status is known`() = runTest {
        model.onAction(ProfileAction.SignIn)
        runCurrent()
        assertEquals(AuthSessionStatus.Initializing, model.state.value.sessionStatus)
        assertEquals(0, source.calls)

        source.sessionStatus.value = AuthSessionStatus.SignedOut
        runCurrent()
        model.onAction(ProfileAction.SignIn)
        assertEquals(R.string.signup_email_required, model.state.value.emailError)
        assertEquals(R.string.signup_password_required, model.state.value.passwordError)
        assertEquals(0, source.calls)
    }

    @Test
    fun `successful login follows session status and blocks repeated submits`() = runTest {
        source.sessionStatus.value = AuthSessionStatus.SignedOut
        runCurrent()
        fillForm()
        model.onAction(ProfileAction.SignIn)
        model.onAction(ProfileAction.SignIn)
        model.onAction(ProfileAction.UpdateEmail("other@example.com"))
        assertTrue(model.state.value.isLoading)
        runCurrent()
        assertEquals(1, source.calls)
        assertEquals("user@example.com", source.email)
        assertEquals("password", source.password)

        source.sessionStatus.value = AuthSessionStatus.SignedIn("user@example.com")
        source.result.complete(AuthResult.Success)
        runCurrent()
        assertEquals(AuthSessionStatus.SignedIn("user@example.com"), model.state.value.sessionStatus)
        assertEquals("", model.state.value.password)
        assertFalse(model.state.value.isLoading)
        assertNull(model.state.value.signInError)
    }

    @Test
    fun `failed login displays error and allows retry`() = runTest {
        source.sessionStatus.value = AuthSessionStatus.SignedOut
        runCurrent()
        fillForm()
        source.result.complete(AuthResult.Failure(AuthError.INVALID_CREDENTIALS))
        model.onAction(ProfileAction.SignIn)
        runCurrent()
        assertEquals(R.string.signin_error_credentials, model.state.value.signInError)
        assertEquals(AuthSessionStatus.SignedOut, model.state.value.sessionStatus)
        assertFalse(model.state.value.isLoading)

        model.onAction(ProfileAction.UpdatePassword("correct"))
        assertNull(model.state.value.signInError)
        source.result = CompletableDeferred(AuthResult.Failure(AuthError.NETWORK))
        model.onAction(ProfileAction.SignIn)
        runCurrent()
        assertEquals(R.string.signup_error_network, model.state.value.signInError)
        assertEquals(2, source.calls)
    }

    @Test
    fun `every login error is visible without inventing authenticated state`() = runTest {
        source.sessionStatus.value = AuthSessionStatus.SignedOut
        runCurrent()
        fillForm()
        val errors = mapOf(
            AuthError.CONFIGURATION to R.string.signin_error_configuration,
            AuthError.INVALID_CREDENTIALS to R.string.signin_error_credentials,
            AuthError.EMAIL_NOT_CONFIRMED to R.string.signin_error_unconfirmed,
            AuthError.SESSION_UNAVAILABLE to R.string.signin_error_session,
            AuthError.PROVIDER to R.string.signin_error_provider,
            AuthError.NETWORK to R.string.signup_error_network,
            AuthError.UNKNOWN to R.string.signin_error_unknown
        )
        for ((error, message) in errors) {
            source.result = CompletableDeferred(AuthResult.Failure(error))
            model.onAction(ProfileAction.SignIn)
            runCurrent()
            assertEquals(message, model.state.value.signInError)
            assertEquals(AuthSessionStatus.SignedOut, model.state.value.sessionStatus)
            assertFalse(model.state.value.isLoading)
        }
    }

    @Test
    fun `restored session refresh failure recovery and expiry control the profile`() = runTest {
        runCurrent()
        source.sessionStatus.value = AuthSessionStatus.SignedIn("restored@example.com")
        runCurrent()
        assertEquals(AuthSessionStatus.SignedIn("restored@example.com"), model.state.value.sessionStatus)
        source.sessionStatus.value = AuthSessionStatus.RefreshFailed(AuthError.NETWORK)
        runCurrent()
        assertEquals(AuthSessionStatus.RefreshFailed(AuthError.NETWORK), model.state.value.sessionStatus)
        model.onAction(ProfileAction.RetrySession)
        runCurrent()
        assertEquals(AuthSessionStatus.RefreshFailed(AuthError.NETWORK), model.state.value.sessionStatus)
        source.sessionStatus.value = AuthSessionStatus.SignedIn("restored@example.com")
        runCurrent()
        assertEquals(AuthSessionStatus.SignedIn("restored@example.com"), model.state.value.sessionStatus)
        source.sessionStatus.value = AuthSessionStatus.SignedOut
        runCurrent()
        assertEquals(AuthSessionStatus.SignedOut, model.state.value.sessionStatus)
    }

    @Test
    fun `signup navigation is available only while signed out`() = runTest {
        runCurrent()
        model.onAction(ProfileAction.OnSignUpClick)
        source.sessionStatus.value = AuthSessionStatus.SignedOut
        runCurrent()
        val event = async(start = CoroutineStart.UNDISPATCHED) { model.events.first() }
        model.onAction(ProfileAction.OnSignUpClick)
        runCurrent()
        assertEquals(ProfileEvent.NavigateToSignUp, event.await())
    }

    private fun fillForm() {
        model.onAction(ProfileAction.UpdateEmail(" user@example.com "))
        model.onAction(ProfileAction.UpdatePassword("password"))
    }

    private class FakeAuthDataSource : AuthDataSource {
        override val sessionStatus = MutableStateFlow<AuthSessionStatus>(AuthSessionStatus.Initializing)
        var result = CompletableDeferred<AuthResult>()
        var calls = 0
        var email: String? = null
        var password: String? = null

        override suspend fun signIn(email: String, password: String): AuthResult {
            calls++
            this.email = email
            this.password = password
            return result.await()
        }

        override suspend fun signUp(email: String, password: String): SignUpResult = error("Not used")
        override suspend fun signOut(): AuthResult = error("Not used")
        override fun currentAccessToken(): AccessTokenResult = error("Not used")
    }
}
