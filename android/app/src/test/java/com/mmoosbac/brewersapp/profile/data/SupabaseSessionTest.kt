package com.mmoosbac.brewersapp.profile.data

import com.mmoosbac.brewersapp.di.SupabaseConfigurationException
import com.mmoosbac.brewersapp.profile.domain.AccessTokenResult
import com.mmoosbac.brewersapp.profile.domain.AuthError
import com.mmoosbac.brewersapp.profile.domain.AuthResult
import com.mmoosbac.brewersapp.profile.domain.AuthSessionStatus
import dagger.Lazy
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.MemoryCodeVerifierCache
import io.github.jan.supabase.auth.MemorySessionManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.createSupabaseClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import java.io.IOException
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalTime::class)
class SupabaseSessionTest {

    @Test
    fun `sign in exposes session and local logout removes token`() = runBlocking {
        var logoutRequested = false
        val client = client { request ->
            when (request.url.encodedPath) {
                "/auth/v1/token" -> {
                    val body = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
                    assertEquals("user@example.com", body.getValue("email").jsonPrimitive.content)
                    assertEquals("password", body.getValue("password").jsonPrimitive.content)
                    jsonResponse(SESSION)
                }
                "/auth/v1/logout" -> {
                    assertEquals("local", request.url.parameters["scope"])
                    logoutRequested = true
                    jsonResponse("{}")
                }
                else -> error("Unexpected request: ${request.url.encodedPath}")
            }
        }
        try {
            val source = SupabaseAuthDataSource(Lazy { client })
            assertEquals(AuthResult.Success, source.signIn("user@example.com", "password"))
            assertEquals(AuthSessionStatus.SignedIn("user@example.com"), source.sessionStatus.first())
            val token = source.currentAccessToken() as AccessTokenResult.Available
            assertEquals("test-access-token", token.accessToken)
            assertFalse(token.toString().contains(token.accessToken))
            assertEquals(
                AuthResult.Failure(AuthError.SESSION_UNAVAILABLE),
                source.signIn("other@example.com", "password")
            )
            assertEquals("test-access-token", (source.currentAccessToken() as AccessTokenResult.Available).accessToken)

            assertEquals(AuthResult.Success, source.signOut())
            assertTrue(logoutRequested)
            assertEquals(AuthSessionStatus.SignedOut, source.sessionStatus.first())
            assertEquals(
                AccessTokenResult.Unavailable(AuthSessionStatus.SignedOut),
                source.currentAccessToken()
            )
        } finally {
            client.close()
        }
    }

    @Test
    fun `invalid credentials and unconfirmed email are distinct provider errors`() = runBlocking {
        for ((code, expected) in listOf(
            "invalid_credentials" to AuthError.INVALID_CREDENTIALS,
            "email_not_confirmed" to AuthError.EMAIL_NOT_CONFIRMED,
            "other_error" to AuthError.PROVIDER
        )) {
            val client = client { jsonResponse("""{"error_code":"$code","msg":"Rejected"}""", HttpStatusCode.BadRequest) }
            try {
                val source = SupabaseAuthDataSource(Lazy { client })
                assertEquals(AuthResult.Failure(expected), source.signIn("user@example.com", "bad"))
                assertEquals(AuthSessionStatus.SignedOut, source.sessionStatus.first())
            } finally {
                client.close()
            }
        }
    }

    @Test
    fun `network logout failure keeps session and permits retry`() = runBlocking {
        var logoutAttempts = 0
        val client = client { request ->
            when (request.url.encodedPath) {
                "/auth/v1/token" -> jsonResponse(SESSION)
                "/auth/v1/logout" -> {
                    if (logoutAttempts++ == 0) throw IOException("offline")
                    jsonResponse("{}")
                }
                else -> error("Unexpected request: ${request.url.encodedPath}")
            }
        }
        try {
            val source = SupabaseAuthDataSource(Lazy { client })
            assertEquals(AuthResult.Success, source.signIn("user@example.com", "password"))
            assertEquals(AuthResult.Failure(AuthError.NETWORK), source.signOut())
            assertEquals(AuthSessionStatus.SignedIn("user@example.com"), source.sessionStatus.first())
            assertTrue(source.currentAccessToken() is AccessTokenResult.Available)
            assertEquals(AuthResult.Success, source.signOut())
        } finally {
            client.close()
        }
    }

    @Test
    fun `session persists across client recreation and logout clears stored session`() = runBlocking {
        val storage = MemorySessionManager()
        val first = client(storage = storage, persist = true) { jsonResponse(SESSION) }
        try {
            assertEquals(AuthResult.Success, SupabaseAuthDataSource(Lazy { first }).signIn("user@example.com", "password"))
        } finally {
            first.close()
        }

        val second = client(storage = storage, persist = true) { jsonResponse("{}") }
        try {
            val source = SupabaseAuthDataSource(Lazy { second })
            assertEquals(AuthSessionStatus.SignedIn("user@example.com"), initializedStatus(source))
            assertEquals("test-access-token", (source.currentAccessToken() as AccessTokenResult.Available).accessToken)
            assertEquals(AuthResult.Success, source.signOut())
        } finally {
            second.close()
        }

        val third = client(storage = storage, persist = true) { error("Unexpected request") }
        try {
            assertEquals(AuthSessionStatus.SignedOut, initializedStatus(SupabaseAuthDataSource(Lazy { third })))
        } finally {
            third.close()
        }
    }

    @Test
    fun `expired token is unavailable even if sdk reports authenticated`() = runBlocking {
        val client = client { error("Unexpected request") }
        try {
            client.auth.awaitInitialization()
            client.auth.importSession(session(expiresIn = -1), autoRefresh = false)
            val source = SupabaseAuthDataSource(Lazy { client })
            assertEquals(AuthSessionStatus.Refreshing, source.sessionStatus.first())
            assertEquals(AccessTokenResult.Unavailable(AuthSessionStatus.Refreshing), source.currentAccessToken())
            assertEquals(AuthResult.Failure(AuthError.SESSION_UNAVAILABLE), source.signOut())
        } finally {
            client.close()
        }
    }

    @Test
    fun `observed valid session becomes unavailable when token expires`() = runBlocking {
        val client = client { error("Unexpected request") }
        try {
            client.auth.awaitInitialization()
            client.auth.importSession(session(expiresIn = 1), autoRefresh = false)
            val source = SupabaseAuthDataSource(Lazy { client })
            assertTrue(source.currentAccessToken() is AccessTokenResult.Available)
            assertEquals(
                AuthSessionStatus.Refreshing,
                withTimeout(5_000) { source.sessionStatus.first { it == AuthSessionStatus.Refreshing } }
            )
            assertEquals(AccessTokenResult.Unavailable(AuthSessionStatus.Refreshing), source.currentAccessToken())
        } finally {
            client.close()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `stalled initialization becomes a visible failure instead of waiting indefinitely`() = runTest {
        val storage = MemorySessionManager()
        storage.saveSession(session(expiresIn = 60))
        val neverCompletes = CompletableDeferred<Unit>()
        val client = client(storage = storage, persist = true, autoRefresh = true) {
            neverCompletes.await()
            error("Unexpected request completion")
        }
        try {
            val source = SupabaseAuthDataSource(Lazy { client })
            val state = async { source.sessionStatus.first { it is AuthSessionStatus.Failure } }
            val signIn = async { source.signIn("user@example.com", "password") }
            runCurrent()
            advanceTimeBy(15_001)
            runCurrent()
            assertEquals(AuthSessionStatus.Failure(AuthError.SESSION_UNAVAILABLE), state.await())
            assertEquals(AuthResult.Failure(AuthError.SESSION_UNAVAILABLE), signIn.await())
        } finally {
            client.close()
        }
    }

    @Test
    fun `refresh failure keeps stored session and cannot report logout success`() = runBlocking {
        val storage = MemorySessionManager()
        storage.saveSession(session(expiresIn = -1))
        val client = client(storage = storage, persist = true, autoRefresh = true) {
            throw IOException("offline")
        }
        try {
            val source = SupabaseAuthDataSource(Lazy { client })
            assertEquals(AuthSessionStatus.RefreshFailed(AuthError.NETWORK), initializedStatus(source))
            assertEquals(
                AccessTokenResult.Unavailable(AuthSessionStatus.RefreshFailed(AuthError.NETWORK)),
                source.currentAccessToken()
            )
            assertEquals(AuthResult.Failure(AuthError.NETWORK), source.signOut())
            assertEquals(AuthResult.Failure(AuthError.NETWORK), source.signIn("user@example.com", "password"))
            assertEquals("test-refresh-token", storage.loadSession()?.refreshToken)
        } finally {
            client.close()
        }
    }

    @Test
    fun `rejected refresh clears stored session and makes token unavailable`() = runBlocking {
        val storage = MemorySessionManager()
        storage.saveSession(session(expiresIn = -1))
        val client = client(storage = storage, persist = true, autoRefresh = true) {
            jsonResponse(
                """{"error_code":"refresh_token_not_found","msg":"Invalid refresh token"}""",
                HttpStatusCode.BadRequest
            )
        }
        try {
            val source = SupabaseAuthDataSource(Lazy { client })
            assertEquals(AuthSessionStatus.SignedOut, initializedStatus(source))
            assertEquals(AccessTokenResult.Unavailable(AuthSessionStatus.SignedOut), source.currentAccessToken())
            assertNull(storage.loadSession())
        } finally {
            client.close()
        }
    }

    @Test
    fun `automatic retry restores session and makes refreshed token available`() = runBlocking {
        val storage = MemorySessionManager()
        storage.saveSession(session(expiresIn = -1))
        val retryAllowed = CompletableDeferred<Unit>()
        var refreshAttempts = 0
        val client = client(storage = storage, persist = true, autoRefresh = true, retryDelay = 20.milliseconds) {
            if (refreshAttempts++ == 0) throw IOException("offline")
            retryAllowed.await()
            jsonResponse(SESSION)
        }
        try {
            val source = SupabaseAuthDataSource(Lazy { client })
            assertEquals(AuthSessionStatus.RefreshFailed(AuthError.NETWORK), initializedStatus(source))
            retryAllowed.complete(Unit)
            assertEquals(
                AuthSessionStatus.SignedIn("user@example.com"),
                withTimeout(5_000) { source.sessionStatus.first { it is AuthSessionStatus.SignedIn } }
            )
            assertEquals("test-access-token", (source.currentAccessToken() as AccessTokenResult.Available).accessToken)
        } finally {
            client.close()
        }
    }

    @Test
    fun `configuration network and cancellation failures stay explicit`() = runBlocking {
        val missing = SupabaseAuthDataSource(Lazy { throw SupabaseConfigurationException("SUPABASE_URL") })
        assertEquals(AuthSessionStatus.Failure(AuthError.CONFIGURATION), initializedStatus(missing))
        assertEquals(AuthResult.Failure(AuthError.CONFIGURATION), missing.signIn("user@example.com", "password"))
        assertEquals(AuthResult.Failure(AuthError.CONFIGURATION), missing.signOut())
        assertEquals(
            AccessTokenResult.Unavailable(AuthSessionStatus.Failure(AuthError.CONFIGURATION)),
            missing.currentAccessToken()
        )

        val client = client { throw IOException("offline") }
        try {
            assertEquals(AuthResult.Failure(AuthError.NETWORK), SupabaseAuthDataSource(Lazy { client }).signIn("user@example.com", "password"))
        } finally {
            client.close()
        }

        val cancelled = SupabaseAuthDataSource(Lazy { throw CancellationException("cancelled") })
        try {
            cancelled.signIn("user@example.com", "password")
            error("Cancellation must be propagated")
        } catch (_: CancellationException) {
        }
    }

    private suspend fun initializedStatus(source: SupabaseAuthDataSource): AuthSessionStatus =
        withTimeout(5_000) { source.sessionStatus.first { it != AuthSessionStatus.Initializing } }

    private fun session(expiresIn: Long): UserSession = UserSession(
        accessToken = "test-access-token",
        refreshToken = "test-refresh-token",
        expiresIn = 3600,
        tokenType = "bearer",
        expiresAt = Clock.System.now() + expiresIn.seconds
    )

    private fun client(
        storage: MemorySessionManager = MemorySessionManager(),
        persist: Boolean = false,
        autoRefresh: Boolean = false,
        retryDelay: Duration = 1.hours,
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData
    ): SupabaseClient = createSupabaseClient("https://example.supabase.co", "public-key") {
        httpEngine = MockEngine(handler)
        install(Auth) {
            sessionManager = storage
            codeVerifierCache = MemoryCodeVerifierCache()
            autoLoadFromStorage = persist
            autoSaveToStorage = persist
            alwaysAutoRefresh = autoRefresh
            this.retryDelay = retryDelay
            enableLifecycleCallbacks = false
        }
    }

    private fun MockRequestHandleScope.jsonResponse(
        content: String,
        status: HttpStatusCode = HttpStatusCode.OK
    ) = respond(content, status, headersOf(HttpHeaders.ContentType, "application/json"))

    private companion object {
        const val USER = """{"id":"user-1","aud":"authenticated","email":"user@example.com"}"""
        const val SESSION = """{"access_token":"test-access-token","refresh_token":"test-refresh-token","expires_in":3600,"token_type":"bearer","user":$USER}"""
    }
}
