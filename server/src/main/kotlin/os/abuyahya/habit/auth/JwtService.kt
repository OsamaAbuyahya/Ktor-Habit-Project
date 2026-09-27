package os.abuyahya.habit.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.config.*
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
        fun from(config: ApplicationConfig) = JwtConfig(
            secret = config.property("jwt.secret").getString(),
            issuer = config.property("jwt.issuer").getString(),
            audience = config.property("jwt.audience").getString(),
            expiresIn = Duration.ofDays(config.property("jwt.expiresInDays").getString().toLong()),
        )
    }
}

/** Creates and verifies login tokens. The token's subject is the user's id. */
class JwtService(private val config: JwtConfig, private val clock: Clock = Clock.systemUTC()) {
    private val algorithm = Algorithm.HMAC256(config.secret)

    val verifier: JWTVerifier = JWT.require(algorithm)
        .withIssuer(config.issuer)
        .withAudience(config.audience)
        .build()

    fun createToken(userId: UUID): String {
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
