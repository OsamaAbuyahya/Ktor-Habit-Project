package os.abuyahya.habit.plugins

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.security.JWT_AUTH
import os.abuyahya.habit.security.JwtService
import os.abuyahya.habit.security.UserPrincipal
import java.util.UUID

/** Checks the JWT on protected routes and puts a [UserPrincipal] on the call. */
fun Application.configureSecurity(jwtService: JwtService) {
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
