package os.abuyahya.habit.security

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.config.*
import os.abuyahya.habit.auth.domain.TokenIssuer
import java.time.Clock
import java.time.Duration
import java.util.UUID

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val audience: String,
    val expiresIn: Duration,
) {
    companion object {
        /** The secret in application.yaml, for local development only. It's public: it's in the code. */
        const val DEVELOPMENT_SECRET = "local-dev-secret-do-not-use-in-production"
        const val MIN_SECRET_LENGTH = 32

        fun from(config: ApplicationConfig): JwtConfig {
            val jwt = JwtConfig(
                secret = config.property("jwt.secret").getString(),
                issuer = config.property("jwt.issuer").getString(),
                audience = config.property("jwt.audience").getString(),
                expiresIn = Duration.ofDays(config.property("jwt.expiresInDays").getString().toLong()),
            )
            val isProduction = config.propertyOrNull("app.environment")?.getString() == "production"
            // Fail fast: in production, a known or weak secret must stop the server at startup.
            // Anyone who knows the secret can sign their own tokens and log in as any user.
            check(!isProduction || (jwt.secret != DEVELOPMENT_SECRET && jwt.secret.length >= MIN_SECRET_LENGTH)) {
                "JWT_SECRET must be set to a random value of at least $MIN_SECRET_LENGTH characters in production"
            }
            return jwt
        }
    }
}

/** Creates and verifies login tokens. The token's subject is the user's id. */
class JwtService(private val config: JwtConfig, private val clock: Clock = Clock.systemUTC()) : TokenIssuer {
    private val algorithm = Algorithm.HMAC256(config.secret)

    val verifier: JWTVerifier = JWT.require(algorithm)
        .withIssuer(config.issuer)
        .withAudience(config.audience)
        .build()

    override fun issue(userId: UUID): String {
        val now = clock.instant()
        return JWT.create()
            .withSubject(userId.toString())
            .withIssuer(config.issuer)
            .withAudience(config.audience)
            .withIssuedAt(now)
            .withExpiresAt(now.plus(config.expiresIn))
            .sign(algorithm)
    }
}
