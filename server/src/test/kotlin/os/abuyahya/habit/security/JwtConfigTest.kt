package os.abuyahya.habit.security

import io.ktor.server.config.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class JwtConfigTest {

    private fun config(environment: String, secret: String) = MapApplicationConfig(
        "app.environment" to environment,
        "jwt.secret" to secret,
        "jwt.issuer" to "habit-app",
        "jwt.audience" to "habit-app-users",
        "jwt.expiresInDays" to "30",
    )

    @Test
    fun developmentAcceptsTheLocalSecret() {
        assertEquals(JwtConfig.DEVELOPMENT_SECRET, JwtConfig.from(config("development", JwtConfig.DEVELOPMENT_SECRET)).secret)
    }

    @Test
    fun productionRefusesTheLocalSecret() {
        assertFailsWith<IllegalStateException> { JwtConfig.from(config("production", JwtConfig.DEVELOPMENT_SECRET)) }
    }

    @Test
    fun productionRefusesAShortSecret() {
        assertFailsWith<IllegalStateException> { JwtConfig.from(config("production", "too-short")) }
    }

    @Test
    fun productionAcceptsALongRandomSecret() {
        JwtConfig.from(config("production", "x".repeat(64)))
    }
}
