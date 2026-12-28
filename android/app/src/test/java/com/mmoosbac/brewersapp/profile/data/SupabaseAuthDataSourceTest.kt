package com.mmoosbac.brewersapp.profile.data

import com.mmoosbac.brewersapp.di.SupabaseConfigurationException
import com.mmoosbac.brewersapp.profile.domain.SignUpError
import com.mmoosbac.brewersapp.profile.domain.SignUpResult
import dagger.Lazy
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.MemoryCodeVerifierCache
import io.github.jan.supabase.auth.MemorySessionManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionSource
import io.github.jan.supabase.createSupabaseClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SupabaseAuthDataSourceTest {

    @Test
    fun `user response without session requires email confirmation and sends only credentials`() = runBlocking {
        withClient({ request ->
            val body = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
            assertEquals("new@example.com", body.getValue("email").jsonPrimitive.content)
            assertEquals("password", body.getValue("password").jsonPrimitive.content)
            assertEquals(setOf("email", "password"), body.keys)
            jsonResponse(USER)
        }) { source ->
            assertEquals(SignUpResult.EmailConfirmationRequired, source.signUp("new@example.com", "password"))
        }
    }

    @Test
    fun `session response registers user even when sdk returns a user`() = runBlocking {
        withClient({ jsonResponse(SESSION) }) { source ->
            assertEquals(SignUpResult.Registered, source.signUp("new@example.com", "password"))
        }
    }

    @Test
    fun `obfuscated user response remains neutral`() = runBlocking {
        withClient({ jsonResponse("""{"id":"obfuscated","aud":"authenticated","identities":[]}""") }) { source ->
            assertEquals(SignUpResult.EmailConfirmationRequired, source.signUp("new@example.com", "password"))
        }
    }

    @Test
    fun `an existing signup session does not turn a later confirmation response into success`() = runBlocking {
        var requests = 0
        withClient({ jsonResponse(if (requests++ == 0) SESSION else USER) }) { source ->
            assertEquals(SignUpResult.Registered, source.signUp("new@example.com", "password"))
            assertEquals(SignUpResult.EmailConfirmationRequired, source.signUp("new@example.com", "password"))
        }
    }

    @Test
    fun `unrelated session refresh during signup still requires email confirmation`() = runBlocking {
        lateinit var client: SupabaseClient
        var requests = 0
        withClient({
            if (requests++ == 0) {
                jsonResponse(SESSION)
            } else {
                val session = client.auth.currentSessionOrNull()!!
                client.auth.importSession(session, autoRefresh = false, source = SessionSource.Refresh(session))
                jsonResponse(USER)
            }
        }) { source ->
            client = this
            assertEquals(SignUpResult.Registered, source.signUp("new@example.com", "password"))
            assertEquals(SignUpResult.EmailConfirmationRequired, source.signUp("new@example.com", "password"))
        }
    }

    @Test
    fun `malformed session response is not treated as registration success`() = runBlocking {
        withClient({ jsonResponse("""{"access_token":"token"}""") }) { source ->
            assertEquals(SignUpResult.Failure(SignUpError.UNKNOWN), source.signUp("new@example.com", "password"))
        }
    }

    @Test
    fun `known auth errors and generic provider errors are mapped`() = runBlocking {
        val errors = mapOf(
            "email_address_invalid" to SignUpError.INVALID_EMAIL,
            "weak_password" to SignUpError.PASSWORD_REJECTED,
            "user_already_exists" to SignUpError.EMAIL_ALREADY_REGISTERED,
            "email_exists" to SignUpError.EMAIL_ALREADY_REGISTERED,
            "signup_disabled" to SignUpError.PROVIDER,
            "unknown_new_code" to SignUpError.PROVIDER
        )
        for ((code, expected) in errors) {
            withClient({ jsonResponse("""{"error_code":"$code","msg":"Rejected"}""", HttpStatusCode.BadRequest) }) { source ->
                assertEquals(SignUpResult.Failure(expected), source.signUp("new@example.com", "password"))
            }
        }
    }

    @Test
    fun `network and missing configuration are mapped without leaking sdk exceptions`() = runBlocking {
        withClient({ throw IOException("offline") }) { source ->
            assertEquals(SignUpResult.Failure(SignUpError.NETWORK), source.signUp("new@example.com", "password"))
        }
        val source = SupabaseAuthDataSource(Lazy { throw SupabaseConfigurationException("SUPABASE_URL") })
        assertEquals(SignUpResult.Failure(SignUpError.CONFIGURATION), source.signUp("new@example.com", "password"))
    }

    @Test
    fun `cancellation is propagated`() {
        val source = SupabaseAuthDataSource(Lazy { throw CancellationException("cancelled") })
        assertThrows(CancellationException::class.java) {
            runBlocking { source.signUp("new@example.com", "password") }
        }
    }

    private suspend fun withClient(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> io.ktor.client.request.HttpResponseData,
        test: suspend SupabaseClient.(SupabaseAuthDataSource) -> Unit
    ) {
        val client: SupabaseClient = createSupabaseClient("https://example.supabase.co", "public-key") {
            httpEngine = MockEngine(handler)
            install(Auth) {
                sessionManager = MemorySessionManager()
                codeVerifierCache = MemoryCodeVerifierCache()
                autoLoadFromStorage = false
                autoSaveToStorage = false
                alwaysAutoRefresh = false
                enableLifecycleCallbacks = false
            }
        }
        try {
            client.test(SupabaseAuthDataSource(Lazy { client }))
        } finally {
            client.close()
        }
    }

    private fun MockRequestHandleScope.jsonResponse(
        content: String,
        status: HttpStatusCode = HttpStatusCode.OK
    ) = respond(content, status, headersOf(HttpHeaders.ContentType, "application/json"))

    private companion object {
        const val USER = """{"id":"user-1","aud":"authenticated","email":"new@example.com"}"""
        const val SESSION = """{"access_token":"token","refresh_token":"refresh","expires_in":3600,"token_type":"bearer","user":$USER}"""
    }
}
