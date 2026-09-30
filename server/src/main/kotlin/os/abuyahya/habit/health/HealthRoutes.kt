package os.abuyahya.habit.health

import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.v1.jdbc.Database
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.api.HealthResponse
import os.abuyahya.habit.database.isHealthy

/** For hosting services and monitoring: is the server up, and can it reach the database? */
fun Route.healthRoutes(database: Database) {
    get(ApiRoutes.HEALTH) {
        if (database.isHealthy()) {
            call.respond(HealthResponse(status = "UP"))
        } else {
            call.respond(HttpStatusCode.ServiceUnavailable, HealthResponse(status = "DOWN"))
        }
    }
}
