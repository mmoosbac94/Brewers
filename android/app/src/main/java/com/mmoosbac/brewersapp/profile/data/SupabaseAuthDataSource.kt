package com.mmoosbac.brewersapp.profile.data

import com.mmoosbac.brewersapp.di.SupabaseConfigurationException
import com.mmoosbac.brewersapp.profile.domain.AuthDataSource
import com.mmoosbac.brewersapp.profile.domain.SignUpError
import com.mmoosbac.brewersapp.profile.domain.SignUpResult
import dagger.Lazy
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionSource
import io.github.jan.supabase.exceptions.RestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.io.IOException
import java.util.logging.Logger
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.coroutineContext

class SupabaseAuthDataSource @Inject constructor(
    private val client: Lazy<SupabaseClient>
) : AuthDataSource {
    private val signUpMutex = Mutex()
    private val logger = Logger.getLogger(SupabaseAuthDataSource::class.java.name)

    override suspend fun signUp(email: String, password: String): SignUpResult = signUpMutex.withLock {
        try {
            val supabaseClient = client.get()
            val auth = supabaseClient.auth
            auth.awaitInitialization()
            var sessionImported = false
            val user = Email.signUp(supabaseClient, onSuccess = { session ->
                auth.importSession(session, source = SessionSource.SignUp(Email))
                sessionImported = true
            }) {
                this.email = email
                this.password = password
            }
            coroutineContext.ensureActive()

            when {
                user == null -> SignUpResult.Failure(SignUpError.UNKNOWN)
                sessionImported -> SignUpResult.Registered
                else -> SignUpResult.EmailConfirmationRequired
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: SupabaseConfigurationException) {
            SignUpResult.Failure(SignUpError.CONFIGURATION)
        } catch (exception: AuthRestException) {
            val error = when (exception.errorCode) {
                AuthErrorCode.EmailAddressInvalid -> SignUpError.INVALID_EMAIL
                AuthErrorCode.WeakPassword -> SignUpError.PASSWORD_REJECTED
                AuthErrorCode.EmailExists, AuthErrorCode.UserAlreadyExists -> SignUpError.EMAIL_ALREADY_REGISTERED
                else -> SignUpError.PROVIDER
            }
            SignUpResult.Failure(error)
        } catch (exception: RestException) {
            SignUpResult.Failure(SignUpError.PROVIDER)
        } catch (exception: HttpRequestTimeoutException) {
            SignUpResult.Failure(SignUpError.NETWORK)
        } catch (exception: IOException) {
            SignUpResult.Failure(SignUpError.NETWORK)
        } catch (exception: Exception) {
            logger.warning("Unexpected signup failure: ${exception.javaClass.simpleName}")
            SignUpResult.Failure(SignUpError.UNKNOWN)
        }
    }
}
