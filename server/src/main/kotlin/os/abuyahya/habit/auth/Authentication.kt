package os.abuyahya.habit.auth

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.errors.UnauthorizedException
import java.util.UUID

const val JWT_AUTH = "jwt"

/** Who is calling. Available in routes inside `authenticate(JWT_AUTH) { }`. */
data class UserPrincipal(val userId: UUID)

fun Application.configureAuthentication(jwtService: JwtService) {
    install(Authentication) {
        jwt(JWT_AUTH) {
            verifier(jwtService.verifier)
            validate { credential ->
                credential.subject
                    ?.let { runCatching { UUID.fromString(it) }.getOrNull() }
                    ?.let(::UserPrincipal)
            }
            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, ApiError(ErrorCodes.UNAUTHORIZED, "Missing or invalid token"))
            }
        }
    }
}

/** The caller's user id. Only call this inside `authenticate(JWT_AUTH) { }`. */
fun ApplicationCall.userId(): UUID = principal<UserPrincipal>()?.userId ?: throw UnauthorizedException()
