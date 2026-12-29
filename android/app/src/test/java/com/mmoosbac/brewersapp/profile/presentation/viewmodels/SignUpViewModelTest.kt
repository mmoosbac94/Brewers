package com.mmoosbac.brewersapp.profile.presentation.viewmodels

import com.mmoosbac.brewersapp.R
import com.mmoosbac.brewersapp.profile.domain.AccessTokenResult
import com.mmoosbac.brewersapp.profile.domain.AuthDataSource
import com.mmoosbac.brewersapp.profile.domain.AuthResult
import com.mmoosbac.brewersapp.profile.domain.AuthSessionStatus
import com.mmoosbac.brewersapp.profile.domain.SignUpError
import com.mmoosbac.brewersapp.profile.domain.SignUpResult
import com.mmoosbac.brewersapp.profile.domain.usecase.ValidatePasswordsMatchUseCase
import com.mmoosbac.brewersapp.profile.presentation.actions.SignUpAction
import com.mmoosbac.brewersapp.profile.presentation.events.RegistrationOutcome
import com.mmoosbac.brewersapp.profile.presentation.events.SignUpEvent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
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
class SignUpViewModelTest {
    private val source = FakeAuthDataSource()
    private lateinit var viewModel: SignUpViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        viewModel = SignUpViewModel(ValidatePasswordsMatchUseCase(), source)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `empty fields show validation errors without calling auth`() = runTest {
        viewModel.onAction(SignUpAction.Submit)

        assertEquals(R.string.signup_email_required, viewModel.state.value.emailError)
        assertEquals(R.string.signup_password_required, viewModel.state.value.passwordError)
        assertEquals(R.string.signup_confirm_password_required, viewModel.state.value.confirmPasswordError)
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(0, source.calls)
    }

    @Test
    fun `invalid email and mismatched passwords prevent signup`() = runTest {
        viewModel.onAction(SignUpAction.UpdateEmail("invalid-address"))
        viewModel.onAction(SignUpAction.UpdatePassword("password"))
        viewModel.onAction(SignUpAction.UpdateConfirmPassword("different"))
        viewModel.onAction(SignUpAction.Submit)

        assertEquals(R.string.signup_email_invalid, viewModel.state.value.emailError)
        assertEquals(R.string.signup_passwords_mismatch, viewModel.state.value.confirmPasswordError)
        assertEquals(0, source.calls)

        viewModel.onAction(SignUpAction.UpdateEmail("valid@example.com"))
        viewModel.onAction(SignUpAction.UpdateConfirmPassword("password"))
        assertNull(viewModel.state.value.emailError)
        assertNull(viewModel.state.value.confirmPasswordError)
    }

    @Test
    fun `malformed email addresses do not reach auth`() = runTest {
        viewModel.onAction(SignUpAction.UpdatePassword("x"))
        viewModel.onAction(SignUpAction.UpdateConfirmPassword("x"))
        for (email in listOf("a..b@example.com", "a@-example.com", "a@example..com", "a@exa mple.com")) {
            viewModel.onAction(SignUpAction.UpdateEmail(email))
            viewModel.onAction(SignUpAction.Submit)
            assertEquals(R.string.signup_email_invalid, viewModel.state.value.emailError)
        }
        assertEquals(0, source.calls)
    }

    @Test
    fun `both signup successes navigate with the corresponding outcome`() = runTest {
        for ((result, outcome) in listOf(
            SignUpResult.Registered to RegistrationOutcome.REGISTERED,
            SignUpResult.EmailConfirmationRequired to RegistrationOutcome.EMAIL_CONFIRMATION_REQUIRED
        )) {
            val fake = FakeAuthDataSource()
            fake.result.complete(result)
            val model = SignUpViewModel(ValidatePasswordsMatchUseCase(), fake)
            fillValidForm(model)
            val event = async(start = CoroutineStart.UNDISPATCHED) { model.events.first() }

            model.onAction(SignUpAction.Submit)
            runCurrent()

            assertEquals(SignUpEvent.NavigateToRegistrationSuccess(outcome), event.await())
            assertEquals("valid@example.com", fake.email)
            assertEquals("x", fake.password)
        }
    }

    @Test
    fun `pending request blocks double submit and preserves input`() = runTest {
        fillValidForm(viewModel)

        viewModel.onAction(SignUpAction.Submit)
        viewModel.onAction(SignUpAction.Submit)
        viewModel.onAction(SignUpAction.UpdateEmail("other@example.com"))
        assertTrue(viewModel.state.value.isLoading)
        runCurrent()

        assertEquals(1, source.calls)
        assertEquals(" valid@example.com ", viewModel.state.value.email)
        source.result.complete(SignUpResult.Failure(SignUpError.NETWORK))
        runCurrent()
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(R.string.signup_error_network, viewModel.state.value.signUpError)
    }

    @Test
    fun `auth failures remain on form and allow a retry`() = runTest {
        fillValidForm(viewModel)
        source.result.complete(SignUpResult.Failure(SignUpError.CONFIGURATION))
        val event = async(start = CoroutineStart.UNDISPATCHED) { viewModel.events.first() }

        viewModel.onAction(SignUpAction.Submit)
        runCurrent()

        assertEquals(R.string.signup_error_configuration, viewModel.state.value.signUpError)
        assertFalse(viewModel.state.value.isLoading)
        assertFalse(event.isCompleted)

        source.result = CompletableDeferred(SignUpResult.Registered)
        viewModel.onAction(SignUpAction.Submit)
        runCurrent()
        assertEquals(SignUpEvent.NavigateToRegistrationSuccess(RegistrationOutcome.REGISTERED), event.await())
        assertEquals(2, source.calls)
    }

    @Test
    fun `each auth error produces a visible message without navigation`() = runTest {
        val messages = mapOf(
            SignUpError.CONFIGURATION to R.string.signup_error_configuration,
            SignUpError.INVALID_EMAIL to R.string.signup_email_invalid,
            SignUpError.PASSWORD_REJECTED to R.string.signup_error_password_rejected,
            SignUpError.EMAIL_ALREADY_REGISTERED to R.string.signup_error_email_exists,
            SignUpError.PROVIDER to R.string.signup_error_provider,
            SignUpError.NETWORK to R.string.signup_error_network,
            SignUpError.UNKNOWN to R.string.signup_error_unknown
        )
        fillValidForm(viewModel)
        val event = async(start = CoroutineStart.UNDISPATCHED) { viewModel.events.first() }
        for ((error, message) in messages) {
            source.result = CompletableDeferred(SignUpResult.Failure(error))
            viewModel.onAction(SignUpAction.Submit)
            runCurrent()
            assertEquals(message, viewModel.state.value.signUpError)
            assertFalse(viewModel.state.value.isLoading)
            assertFalse(event.isCompleted)
        }
        event.cancel()
    }

    private fun fillValidForm(model: SignUpViewModel) {
        model.onAction(SignUpAction.UpdateEmail(" valid@example.com "))
        model.onAction(SignUpAction.UpdatePassword("x"))
        model.onAction(SignUpAction.UpdateConfirmPassword("x"))
    }

    private class FakeAuthDataSource : AuthDataSource {
        override val sessionStatus = flowOf(AuthSessionStatus.SignedOut)
        var calls = 0
        var email: String? = null
        var password: String? = null
        var result = CompletableDeferred<SignUpResult>()

        override suspend fun signUp(email: String, password: String): SignUpResult {
            calls++
            this.email = email
            this.password = password
            return result.await()
        }

        override suspend fun signIn(email: String, password: String): AuthResult = error("Not used")
        override suspend fun signOut(): AuthResult = error("Not used")
        override fun currentAccessToken(): AccessTokenResult = error("Not used")
    }
}
