package os.abuyahya.habit.feature.auth

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.io.IOException
import kotlinx.coroutines.test.runTest
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.api.AuthResponse
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.api.UserDto
import os.abuyahya.habit.data.network.apiJson
import os.abuyahya.habit.data.network.createHttpClient
import os.abuyahya.habit.data.session.SessionStore
import os.abuyahya.habit.data.storage.InMemoryKeyValueStore
import os.abuyahya.habit.feature.auth.data.AuthApi
import os.abuyahya.habit.feature.auth.data.AuthRepositoryImpl
import os.abuyahya.habit.feature.auth.domain.AuthError
import os.abuyahya.habit.feature.auth.domain.AuthResult
import os.abuyahya.habit.feature.auth.domain.SessionState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AuthRepositoryImplTest {

    private val user = UserDto(id = "u1", name = "Layla", email = "layla@example.com")
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    /** A repository talking to a fake server that answers every request with [handler]. */
    private fun repository(
        store: SessionStore = SessionStore(InMemoryKeyValueStore()),
        seenAuthHeaders: MutableList<String?> = mutableListOf(),
        handler: suspend io.ktor.client.engine.mock.MockRequestHandleScope.(path: String) -> io.ktor.client.request.HttpResponseData,
    ): AuthRepositoryImpl {
        val engine = MockEngine { request ->
            seenAuthHeaders += request.headers[HttpHeaders.Authorization]
            handler(request.url.encodedPath)
        }
        val client = createHttpClient(engine, "http://test", tokenProvider = { store.token })
        return AuthRepositoryImpl(AuthApi(client), store)
    }

    private fun jsonOf(error: ApiError) = apiJson.encodeToString(ApiError.serializer(), error)

    @Test
    fun registerSuccessSavesSessionAndLogsIn() = runTest {
        val store = SessionStore(InMemoryKeyValueStore())
        val repo = repository(store) {
            respond(apiJson.encodeToString(AuthResponse.serializer(), AuthResponse("token-1", user)), HttpStatusCode.Created, jsonHeaders)
        }

        val result = repo.register("Layla", "layla@example.com", "password1")

        assertEquals(AuthResult.Success(user), result)
        assertEquals("token-1", store.token)
        assertEquals(user, store.savedUser())
        assertEquals(SessionState.LoggedIn(user), repo.session.value)
    }

    @Test
    fun emailTakenIsMapped() = runTest {
        val repo = repository {
            respond(jsonOf(ApiError(ErrorCodes.EMAIL_TAKEN, "taken")), HttpStatusCode.Conflict, jsonHeaders)
        }
        assertEquals(AuthResult.Failure(AuthError.EmailTaken), repo.register("Layla", "layla@example.com", "password1"))
    }

    @Test
    fun validationErrorsKeepTheFields() = runTest {
        val fields = listOf(FieldError("email", ErrorCodes.EMAIL_INVALID))
        val repo = repository {
            respond(jsonOf(ApiError(ErrorCodes.VALIDATION_FAILED, "bad", fields)), HttpStatusCode.BadRequest, jsonHeaders)
        }
        assertEquals(AuthResult.Failure(AuthError.Validation(fields)), repo.register("Layla", "x", "password1"))
    }

    @Test
    fun wrongPasswordIsInvalidCredentials() = runTest {
        val store = SessionStore(InMemoryKeyValueStore())
        val repo = repository(store) {
            respond(jsonOf(ApiError(ErrorCodes.INVALID_CREDENTIALS, "wrong")), HttpStatusCode.Unauthorized, jsonHeaders)
        }
        assertEquals(AuthResult.Failure(AuthError.InvalidCredentials), repo.login("layla@example.com", "nope1234"))
        assertNull(store.token)
    }

    @Test
    fun noConnectionIsNetworkError() = runTest {
        val repo = repository { throw IOException("offline") }
        assertEquals(AuthResult.Failure(AuthError.Network), repo.login("layla@example.com", "password1"))
    }

    @Test
    fun serverErrorWithoutApiErrorIsUnknown() = runTest {
        val repo = repository { respondError(HttpStatusCode.BadGateway) }
        assertEquals(AuthResult.Failure(AuthError.Unknown), repo.login("layla@example.com", "password1"))
    }

    @Test
    fun restoreWithoutSavedSessionLogsOut() = runTest {
        val repo = repository { error("no request expected") }
        repo.restoreSession()
        assertEquals(SessionState.LoggedOut, repo.session.value)
    }

    @Test
    fun restoreSendsTokenAndRefreshesUser() = runTest {
        val store = SessionStore(InMemoryKeyValueStore()).apply { save("token-1", user) }
        val renamed = user.copy(name = "Layla H.")
        val headers = mutableListOf<String?>()
        val repo = repository(store, headers) { path ->
            assertEquals(ApiRoutes.ME, path)
            respond(apiJson.encodeToString(UserDto.serializer(), renamed), HttpStatusCode.OK, jsonHeaders)
        }

        repo.restoreSession()

        assertEquals(listOf<String?>("Bearer token-1"), headers)
        assertEquals(SessionState.LoggedIn(renamed), repo.session.value)
    }

    @Test
    fun restoreWithExpiredTokenLogsOut() = runTest {
        val store = SessionStore(InMemoryKeyValueStore()).apply { save("old-token", user) }
        val repo = repository(store) {
            respond(jsonOf(ApiError(ErrorCodes.UNAUTHORIZED, "expired")), HttpStatusCode.Unauthorized, jsonHeaders)
        }

        repo.restoreSession()

        assertEquals(SessionState.LoggedOut, repo.session.value)
        assertNull(store.token)
    }

    @Test
    fun restoreOfflineKeepsSavedSession() = runTest {
        val store = SessionStore(InMemoryKeyValueStore()).apply { save("token-1", user) }
        val repo = repository(store) { throw IOException("offline") }

        repo.restoreSession()

        assertEquals(SessionState.LoggedIn(user), repo.session.value)
        assertEquals("token-1", store.token)
    }

    @Test
    fun logoutClearsEverything() = runTest {
        val store = SessionStore(InMemoryKeyValueStore()).apply { save("token-1", user) }
        val repo = repository(store) { error("no request expected") }

        repo.logout()

        assertNull(store.token)
        assertNull(store.savedUser())
        assertEquals(SessionState.LoggedOut, repo.session.value)
    }
}
