package os.abuyahya.habit.habits.api

import io.ktor.http.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.habits.domain.HabitNotFoundException

/** How habits' domain errors look over HTTP. Registered in `plugins/ErrorHandling.kt`. */
fun StatusPagesConfig.habitErrorResponses() {
    exception<HabitNotFoundException> { call, e ->
        call.respond(HttpStatusCode.NotFound, ApiError(ErrorCodes.HABIT_NOT_FOUND, e.message!!))
    }
}
