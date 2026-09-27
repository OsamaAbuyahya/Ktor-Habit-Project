package os.abuyahya.habit

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import os.abuyahya.habit.api.HealthResponse

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText(sayHello("Ktor"))
        }

        get("/health") {
            call.respond(HealthResponse(status = "UP"))
        }
    }
}
