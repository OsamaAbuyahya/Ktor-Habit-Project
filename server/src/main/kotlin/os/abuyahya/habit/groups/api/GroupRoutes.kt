package os.abuyahya.habit.groups.api

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import os.abuyahya.habit.api.CreateGroupRequest
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.api.GroupRoutes
import os.abuyahya.habit.api.JoinGroupRequest
import os.abuyahya.habit.errors.ValidationException
import os.abuyahya.habit.groups.domain.GroupNotFoundException
import os.abuyahya.habit.groups.domain.GroupService
import os.abuyahya.habit.security.userId
import os.abuyahya.habit.time.timeZone
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.UUID

/** Must be placed inside `authenticate(JWT_AUTH) { }`. */
fun Route.groupRoutes(groupService: GroupService) {
    get(GroupRoutes.LIST) {
        val userId = call.userId()
        call.respond(groupService.list(userId, call.timeZone()).map { it.toListDto(userId) })
    }

    post(GroupRoutes.LIST) {
        val request = call.receive<CreateGroupRequest>()
        val userId = call.userId()
        call.respond(HttpStatusCode.Created, groupService.create(userId, request.name, call.timeZone()).toDetailDto(userId))
    }

    // Ktor prefers the exact path "join" over the {id} parameter.
    post(GroupRoutes.JOIN) {
        val request = call.receive<JoinGroupRequest>()
        val userId = call.userId()
        call.respond(groupService.join(userId, request.code, call.timeZone()).toDetailDto(userId))
    }

    get(GroupRoutes.GROUP) {
        val userId = call.userId()
        call.respond(groupService.detail(userId, call.groupId(), call.timeZone()).toDetailDto(userId))
    }

    get(GroupRoutes.HISTORY) {
        val (before, limit) = call.historyParameters()
        call.respond(groupService.history(call.userId(), call.groupId(), call.timeZone(), before, limit).toDto())
    }

    delete(GroupRoutes.MY_MEMBERSHIP) {
        groupService.leave(call.userId(), call.groupId())
        call.respond(HttpStatusCode.NoContent)
    }
}

private fun ApplicationCall.groupId(): UUID =
    parameters["id"]?.let { runCatching { UUID.fromString(it) }.getOrNull() } ?: throw GroupNotFoundException()

/** `?before=2026-10-01&limit=14`. Both are optional; bad values are a 400 with a clear field error. */
private fun ApplicationCall.historyParameters(): Pair<LocalDate?, Int> {
    val errors = mutableListOf<FieldError>()
    val before = request.queryParameters["before"]?.let {
        try {
            LocalDate.parse(it)
        } catch (e: DateTimeParseException) {
            errors += FieldError("before", ErrorCodes.DATE_INVALID)
            null
        }
    }
    val limitParameter = request.queryParameters["limit"]
    val limit = if (limitParameter == null) GroupRoutes.HISTORY_DEFAULT_LIMIT else limitParameter.toIntOrNull()
    if (limit == null || limit !in 1..GroupRoutes.HISTORY_MAX_LIMIT) errors += FieldError("limit", ErrorCodes.LIMIT_INVALID)
    if (errors.isNotEmpty()) throw ValidationException(errors)
    return before to limit!!
}
