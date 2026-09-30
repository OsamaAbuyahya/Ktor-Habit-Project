package os.abuyahya.habit.auth.api

import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.api.AuthResponse
import os.abuyahya.habit.api.LoginRequest
import os.abuyahya.habit.api.RegisterRequest
import os.abuyahya.habit.auth.domain.AuthService
import os.abuyahya.habit.auth.domain.AuthSession
import os.abuyahya.habit.users.api.toDto

fun Route.authRoutes(authService: AuthService) {
    post(ApiRoutes.REGISTER) {
        val request = call.receive<RegisterRequest>()
        val session = authService.register(request.name, request.email, request.password)
        call.respond(HttpStatusCode.Created, session.toResponse())
    }

    post(ApiRoutes.LOGIN) {
        val request = call.receive<LoginRequest>()
        call.respond(authService.login(request.email, request.password).toResponse())
    }
}

private fun AuthSession.toResponse() = AuthResponse(token = token, user = user.toDto())
