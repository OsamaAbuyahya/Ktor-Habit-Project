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
import os.abuyahya.habit.time.timeZone
import java.util.UUID

/** Must be placed inside `authenticate(JWT_AUTH) { }`: every route works on the caller's own habits. */
fun Route.habitRoutes(habitService: HabitService) {
    get(ApiRoutes.HABITS) {
        call.respond(habitService.list(call.userId(), call.timeZone()).map { it.toDto() })
    }

    post(ApiRoutes.HABITS) {
        val request = call.receive<HabitRequest>()
        call.respond(HttpStatusCode.Created, habitService.create(call.userId(), request).toDto())
    }

    get(ApiRoutes.HABIT) {
        call.respond(habitService.get(call.userId(), call.habitId(), call.timeZone()).toDto())
    }

    put(ApiRoutes.HABIT) {
        val request = call.receive<HabitRequest>()
        call.respond(habitService.update(call.userId(), call.habitId(), request, call.timeZone()).toDto())
    }

    delete(ApiRoutes.HABIT) {
        habitService.delete(call.userId(), call.habitId())
        call.respond(HttpStatusCode.NoContent)
    }

    // Check-ins. Both return the habit with its new progress, so the app can update the card and streak.

    post(ApiRoutes.HABIT_CHECKINS) {
        val result = habitService.checkIn(call.userId(), call.habitId(), call.timeZone())
        // 201 the first time; 200 if today was already checked in (nothing new was created).
        call.respond(if (result.created) HttpStatusCode.Created else HttpStatusCode.OK, result.habit.toDto())
    }

    delete(ApiRoutes.HABIT_CHECKIN_TODAY) {
        call.respond(habitService.undoCheckIn(call.userId(), call.habitId(), call.timeZone()).toDto())
    }
}

/** The `{id}` in the path. Not a valid UUID means it can't be a habit, so: not found. */
private fun ApplicationCall.habitId(): UUID =
    parameters["id"]?.let { runCatching { UUID.fromString(it) }.getOrNull() } ?: throw HabitNotFoundException()
