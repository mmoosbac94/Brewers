package com.mmoosbac.brewersapp.profile.data

import com.mmoosbac.brewersapp.di.SupabaseConfigurationException
import com.mmoosbac.brewersapp.profile.domain.AccessTokenResult
import com.mmoosbac.brewersapp.profile.domain.AuthDataSource
import com.mmoosbac.brewersapp.profile.domain.AuthError
import com.mmoosbac.brewersapp.profile.domain.AuthResult
import com.mmoosbac.brewersapp.profile.domain.AuthSessionStatus
import com.mmoosbac.brewersapp.profile.domain.SignUpError
import com.mmoosbac.brewersapp.profile.domain.SignUpResult
import dagger.Lazy
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.SignOutScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.RefreshFailureCause
import io.github.jan.supabase.auth.status.SessionSource
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.exceptions.RestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.io.IOException
import java.util.logging.Logger
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.coroutineContext
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class SupabaseAuthDataSource @Inject constructor(
    private val client: Lazy<SupabaseClient>
) : AuthDataSource {
    private val authMutex = Mutex()
    private val logger = Logger.getLogger(SupabaseAuthDataSource::class.java.name)

    @OptIn(ExperimentalCoroutinesApi::class)
    override val sessionStatus: Flow<AuthSessionStatus> = flow {
        emitAll(client.get().auth.sessionStatus.flatMapLatest { status ->
            flow {
                emit(status.toAuthSessionStatus())
                when (status) {
                    SessionStatus.Initializing -> {
                        delay(INITIALIZATION_TIMEOUT_MS)
                        emit(AuthSessionStatus.Failure(AuthError.SESSION_UNAVAILABLE))
                    }
                    is SessionStatus.Authenticated -> {
                        val remainingMillis = status.session.expiresAt.toEpochMilliseconds() - System.currentTimeMillis()
                        if (remainingMillis > 0) {
                            delay(remainingMillis)
                            emit(AuthSessionStatus.Refreshing)
                        }
                    }
                    else -> Unit
                }
            }
        })
    }.catch { exception ->
        if (exception is CancellationException) throw exception
        emit(AuthSessionStatus.Failure(exception.toAuthError()))
    }

    override suspend fun signUp(email: String, password: String): SignUpResult = authMutex.withLock {
        try {
            val supabaseClient = client.get()
            val auth = supabaseClient.auth
            if (!auth.awaitReady()) {
                logger.warning("Authentication initialization timed out during signup")
                return@withLock SignUpResult.Failure(SignUpError.UNKNOWN)
            }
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

    override suspend fun signIn(email: String, password: String): AuthResult = authMutex.withLock {
        try {
            val auth = client.get().auth
            if (!auth.awaitReady()) {
                return@withLock AuthResult.Failure(AuthError.SESSION_UNAVAILABLE)
            }
            when (val status = auth.sessionStatus.value.toAuthSessionStatus()) {
                AuthSessionStatus.SignedOut -> Unit
                is AuthSessionStatus.RefreshFailed -> return@withLock AuthResult.Failure(status.error)
                else -> return@withLock AuthResult.Failure(AuthError.SESSION_UNAVAILABLE)
            }
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            when (val status = auth.sessionStatus.value.toAuthSessionStatus()) {
                is AuthSessionStatus.SignedIn -> AuthResult.Success
                is AuthSessionStatus.RefreshFailed -> AuthResult.Failure(status.error)
                AuthSessionStatus.Refreshing -> AuthResult.Failure(AuthError.SESSION_UNAVAILABLE)
                else -> {
                    logger.warning("Sign-in completed without an authenticated session")
                    AuthResult.Failure(AuthError.UNKNOWN)
                }
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            AuthResult.Failure(exception.toAuthError())
        }
    }

    override suspend fun signOut(): AuthResult = authMutex.withLock {
        try {
            val auth = client.get().auth
            if (!auth.awaitReady()) {
                return@withLock AuthResult.Failure(AuthError.SESSION_UNAVAILABLE)
            }
            when (val status = auth.sessionStatus.value.toAuthSessionStatus()) {
                is AuthSessionStatus.RefreshFailed -> AuthResult.Failure(status.error)
                AuthSessionStatus.Refreshing -> AuthResult.Failure(AuthError.SESSION_UNAVAILABLE)
                else -> {
                    auth.signOut(SignOutScope.LOCAL)
                    AuthResult.Success
                }
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            AuthResult.Failure(exception.toAuthError())
        }
    }

    override fun currentAccessToken(): AccessTokenResult = try {
        val status = client.get().auth.sessionStatus.value
        val mappedStatus = status.toAuthSessionStatus()
        if (status is SessionStatus.Authenticated && mappedStatus is AuthSessionStatus.SignedIn) {
            AccessTokenResult.Available(status.session.accessToken)
        } else {
            AccessTokenResult.Unavailable(mappedStatus)
        }
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        AccessTokenResult.Unavailable(AuthSessionStatus.Failure(exception.toAuthError()))
    }

    private suspend fun Auth.awaitReady(): Boolean = withTimeoutOrNull(INITIALIZATION_TIMEOUT_MS) {
        awaitInitialization()
        true
    } == true

    @Suppress("DEPRECATION")
    private fun SessionStatus.toAuthSessionStatus(): AuthSessionStatus = when (this) {
        SessionStatus.Initializing -> AuthSessionStatus.Initializing
        is SessionStatus.NotAuthenticated -> AuthSessionStatus.SignedOut
        is SessionStatus.Authenticated ->
            if (session.expiresAt.toEpochMilliseconds() > System.currentTimeMillis() && session.accessToken.isNotBlank()) {
                AuthSessionStatus.SignedIn(session.user?.email)
            } else {
                AuthSessionStatus.Refreshing
            }
        is SessionStatus.RefreshFailure -> AuthSessionStatus.RefreshFailed(
            when (cause) {
                is RefreshFailureCause.NetworkError -> AuthError.NETWORK
                is RefreshFailureCause.InternalServerError -> AuthError.PROVIDER
            }
        )
    }

    private fun Throwable.toAuthError(): AuthError = when (this) {
        is SupabaseConfigurationException -> AuthError.CONFIGURATION
        is AuthRestException -> when (errorCode) {
            AuthErrorCode.InvalidCredentials -> AuthError.INVALID_CREDENTIALS
            AuthErrorCode.EmailNotConfirmed -> AuthError.EMAIL_NOT_CONFIRMED
            else -> AuthError.PROVIDER
        }
        is RestException -> AuthError.PROVIDER
        is HttpRequestTimeoutException, is IOException -> AuthError.NETWORK
        else -> {
            logger.warning("Unexpected authentication failure: ${javaClass.simpleName}")
            AuthError.UNKNOWN
        }
    }

    private companion object {
        const val INITIALIZATION_TIMEOUT_MS = 15_000L
    }
}
