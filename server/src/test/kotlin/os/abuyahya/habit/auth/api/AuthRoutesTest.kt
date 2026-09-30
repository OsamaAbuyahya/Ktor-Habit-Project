package os.abuyahya.habit.auth.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import os.abuyahya.habit.api.*
import os.abuyahya.habit.testApp
import os.abuyahya.habit.uniqueEmail
import kotlin.test.*

class AuthRoutesTest {

    private suspend fun HttpClient.register(
        email: String = uniqueEmail(),
        password: String = "password123",
        name: String = "Sara",
    ) = post(ApiRoutes.REGISTER) {
        contentType(ContentType.Application.Json)
        setBody(RegisterRequest(name, email, password))
    }

    private suspend fun HttpClient.login(email: String, password: String) = post(ApiRoutes.LOGIN) {
        contentType(ContentType.Application.Json)
        setBody(LoginRequest(email, password))
    }

    // Register

    @Test
    fun registerCreatesUserAndReturnsToken() = testApp { client ->
        val email = uniqueEmail()
        val response = client.register(email = email, name = "  Sara  ")

        assertEquals(HttpStatusCode.Created, response.status)
        val body = response.body<AuthResponse>()
        assertTrue(body.token.isNotBlank())
        assertEquals("Sara", body.user.name)
        assertEquals(email, body.user.email)
    }

    @Test
    fun registerNormalizesEmail() = testApp { client ->
        val email = uniqueEmail()
        val body = client.register(email = "  ${email.uppercase()} ").body<AuthResponse>()
        assertEquals(email, body.user.email)
    }

    @Test
    fun registerWithUsedEmailFails() = testApp { client ->
        val email = uniqueEmail()
        client.register(email = email)

        // Different case, same email.
        val response = client.register(email = email.uppercase())

        assertEquals(HttpStatusCode.Conflict, response.status)
        assertEquals(ErrorCodes.EMAIL_TAKEN, response.body<ApiError>().code)
    }

    @Test
    fun registerWithInvalidFieldsReturnsAllErrors() = testApp { client ->
        val response = client.register(email = "not-an-email", password = "short", name = "")

        assertEquals(HttpStatusCode.BadRequest, response.status)
        val error = response.body<ApiError>()
        assertEquals(ErrorCodes.VALIDATION_FAILED, error.code)
        assertEquals(
            setOf(
                FieldError("name", ErrorCodes.NAME_EMPTY),
                FieldError("email", ErrorCodes.EMAIL_INVALID),
                FieldError("password", ErrorCodes.PASSWORD_TOO_SHORT),
            ),
            error.fields.toSet(),
        )
    }

    @Test
    fun registerWithBrokenJsonFails() = testApp { client ->
        val response = client.post(ApiRoutes.REGISTER) {
            contentType(ContentType.Application.Json)
            setBody("""{"email": "missing-fields@example.com"}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals(ErrorCodes.INVALID_BODY, response.body<ApiError>().code)
    }

    @Test
    fun passwordIsNeverReturned() = testApp { client ->
        val response = client.register(password = "super-secret-password-1")
        assertFalse(response.body<String>().contains("super-secret-password-1"))
        assertFalse(response.body<String>().contains("argon2"))
    }

    // Login

    @Test
    fun loginWithCorrectPasswordReturnsToken() = testApp { client ->
        val email = uniqueEmail()
        client.register(email = email, password = "password123")

        val response = client.login(" ${email.uppercase()}", "password123")

        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.body<AuthResponse>()
        assertTrue(body.token.isNotBlank())
        assertEquals(email, body.user.email)
    }

    @Test
    fun loginWithWrongPasswordFails() = testApp { client ->
        val email = uniqueEmail()
        client.register(email = email, password = "password123")

        val response = client.login(email, "wrong-password")

        assertEquals(HttpStatusCode.Unauthorized, response.status)
        assertEquals(ErrorCodes.INVALID_CREDENTIALS, response.body<ApiError>().code)
    }

    @Test
    fun loginWithUnknownEmailFailsTheSameWay() = testApp { client ->
        val response = client.login(uniqueEmail(), "password123")

        assertEquals(HttpStatusCode.Unauthorized, response.status)
        assertEquals(ErrorCodes.INVALID_CREDENTIALS, response.body<ApiError>().code)
    }

    // Protected route

    @Test
    fun meWithTokenReturnsUser() = testApp { client ->
        val registered = client.register(name = "Omar").body<AuthResponse>()

        val response = client.get(ApiRoutes.ME) { bearerAuth(registered.token) }

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(registered.user, response.body<UserDto>())
    }

    @Test
    fun meWithoutTokenFails() = testApp { client ->
        val response = client.get(ApiRoutes.ME)

        assertEquals(HttpStatusCode.Unauthorized, response.status)
        assertEquals(ErrorCodes.UNAUTHORIZED, response.body<ApiError>().code)
    }

    @Test
    fun meWithFakeTokenFails() = testApp { client ->
        val token = client.register().body<AuthResponse>().token
        val tampered = token.dropLast(4) + "abcd"

        val response = client.get(ApiRoutes.ME) { bearerAuth(tampered) }

        assertEquals(HttpStatusCode.Unauthorized, response.status)
        assertEquals(ErrorCodes.UNAUTHORIZED, response.body<ApiError>().code)
    }
}
