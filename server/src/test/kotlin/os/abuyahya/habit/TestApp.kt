package os.abuyahya.habit

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.api.AuthResponse
import os.abuyahya.habit.api.RegisterRequest
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.config.*
import io.ktor.server.testing.*
import org.testcontainers.postgresql.PostgreSQLContainer
import java.time.Clock
import java.util.UUID

/** One PostgreSQL container shared by all tests, started on first use. */
private val postgres by lazy {
    PostgreSQLContainer("postgres:18-alpine").apply { start() }
}

private fun testConfig() = MapApplicationConfig(
    "database.url" to postgres.jdbcUrl,
    "database.user" to postgres.username,
    "database.password" to postgres.password,
    "database.maxPoolSize" to "10", // enough for the concurrent-join test
    "jwt.secret" to "test-secret",
    "jwt.issuer" to "habit-app",
    "jwt.audience" to "habit-app-users",
    "jwt.expiresInDays" to "30",
)

/**
 * Starts the real application against the test database, with a JSON client.
 * Pass a fixed [clock] to control "now" (for midnight and time zone tests).
 */
fun testApp(
    clock: Clock = Clock.systemUTC(),
    block: suspend ApplicationTestBuilder.(client: HttpClient) -> Unit,
) = testApplication {
    environment { config = testConfig() }
    application { module(clock) }
    val client = createClient {
        install(ContentNegotiation) { json() }
    }
    block(client)
}

/** Tests share one database, so each test uses its own email to stay independent. */
fun uniqueEmail() = "user-${UUID.randomUUID()}@example.com"

/** Registers a new user and returns their login token. */
suspend fun HttpClient.registerUser(name: String = "Sara"): String =
    post(ApiRoutes.REGISTER) {
        contentType(ContentType.Application.Json)
        setBody(RegisterRequest(name, uniqueEmail(), "password123"))
    }.body<AuthResponse>().token
