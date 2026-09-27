package os.abuyahya.habit

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.v1.jdbc.Database
import os.abuyahya.habit.api.HealthResponse
import os.abuyahya.habit.database.isHealthy

fun Application.configureRouting(database: Database) {
    routing {
        get("/") {
            call.respondText(sayHello("Ktor"))
        }

        get("/health") {
            if (database.isHealthy()) {
                call.respond(HealthResponse(status = "UP"))
            } else {
                call.respond(HttpStatusCode.ServiceUnavailable, HealthResponse(status = "DOWN"))
            }
        }
    }
}
