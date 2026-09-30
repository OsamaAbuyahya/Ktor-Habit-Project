package os.abuyahya.habit.habits.api

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.api.HabitRequest
import os.abuyahya.habit.habits.domain.HabitNotFoundException
import os.abuyahya.habit.habits.domain.HabitService
import os.abuyahya.habit.security.userId
import java.util.UUID

/** Must be placed inside `authenticate(JWT_AUTH) { }`: every route works on the caller's own habits. */
fun Route.habitRoutes(habitService: HabitService) {
    get(ApiRoutes.HABITS) {
        call.respond(habitService.list(call.userId()).map { it.toDto() })
    }

    post(ApiRoutes.HABITS) {
        val request = call.receive<HabitRequest>()
        call.respond(HttpStatusCode.Created, habitService.create(call.userId(), request).toDto())
    }

    get(ApiRoutes.HABIT) {
        call.respond(habitService.get(call.userId(), call.habitId()).toDto())
    }

    put(ApiRoutes.HABIT) {
        val request = call.receive<HabitRequest>()
        call.respond(habitService.update(call.userId(), call.habitId(), request).toDto())
    }

    delete(ApiRoutes.HABIT) {
        habitService.delete(call.userId(), call.habitId())
        call.respond(HttpStatusCode.NoContent)
    }
}

/** The `{id}` in the path. Not a valid UUID means it can't be a habit, so: not found. */
private fun ApplicationCall.habitId(): UUID =
    parameters["id"]?.let { runCatching { UUID.fromString(it) }.getOrNull() } ?: throw HabitNotFoundException()
