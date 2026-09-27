package os.abuyahya.habit

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.v1.jdbc.Database
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.api.HealthResponse
import os.abuyahya.habit.auth.AuthService
import os.abuyahya.habit.auth.JWT_AUTH
import os.abuyahya.habit.auth.authRoutes
import os.abuyahya.habit.database.isHealthy
import os.abuyahya.habit.users.UserRepository
import os.abuyahya.habit.users.userRoutes

fun Application.configureRouting(
    database: Database,
    authService: AuthService,
    userRepository: UserRepository,
) {
    routing {
        get("/") {
            call.respondText(sayHello("Ktor"))
        }

        get(ApiRoutes.HEALTH) {
            if (database.isHealthy()) {
                call.respond(HealthResponse(status = "UP"))
            } else {
                call.respond(HttpStatusCode.ServiceUnavailable, HealthResponse(status = "DOWN"))
            }
        }

        authRoutes(authService)

        authenticate(JWT_AUTH) {
            userRoutes(userRepository)
        }
    }
}
