package os.abuyahya.habit.groups.api

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import os.abuyahya.habit.api.CreateGroupRequest
import os.abuyahya.habit.api.GroupRoutes
import os.abuyahya.habit.api.JoinGroupRequest
import os.abuyahya.habit.groups.domain.GroupNotFoundException
import os.abuyahya.habit.groups.domain.GroupService
import os.abuyahya.habit.security.userId
import java.util.UUID

/** Must be placed inside `authenticate(JWT_AUTH) { }`. */
fun Route.groupRoutes(groupService: GroupService) {
    get(GroupRoutes.LIST) {
        call.respond(groupService.list(call.userId()).map { it.toDto() })
    }

    post(GroupRoutes.LIST) {
        val request = call.receive<CreateGroupRequest>()
        val userId = call.userId()
        call.respond(HttpStatusCode.Created, groupService.create(userId, request.name).toDto(userId))
    }

    // Declared before "/{id}" routes on purpose; Ktor also prefers the exact path "join" over a {id} parameter.
    post(GroupRoutes.JOIN) {
        val request = call.receive<JoinGroupRequest>()
        val userId = call.userId()
        call.respond(groupService.join(userId, request.code).toDto(userId))
    }

    get(GroupRoutes.GROUP) {
        val userId = call.userId()
        call.respond(groupService.detail(userId, call.groupId()).toDto(userId))
    }

    delete(GroupRoutes.MY_MEMBERSHIP) {
        groupService.leave(call.userId(), call.groupId())
        call.respond(HttpStatusCode.NoContent)
    }
}

private fun ApplicationCall.groupId(): UUID =
    parameters["id"]?.let { runCatching { UUID.fromString(it) }.getOrNull() } ?: throw GroupNotFoundException()
