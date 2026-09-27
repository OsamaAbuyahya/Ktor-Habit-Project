package os.abuyahya.habit.auth

import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.api.LoginRequest
import os.abuyahya.habit.api.RegisterRequest

fun Route.authRoutes(authService: AuthService) {
    post(ApiRoutes.REGISTER) {
        val request = call.receive<RegisterRequest>()
        call.respond(HttpStatusCode.Created, authService.register(request))
    }

    post(ApiRoutes.LOGIN) {
        val request = call.receive<LoginRequest>()
        call.respond(authService.login(request))
    }
}
