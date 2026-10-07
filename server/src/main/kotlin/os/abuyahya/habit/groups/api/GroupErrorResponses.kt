package os.abuyahya.habit.groups.api

import io.ktor.http.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.groups.domain.GroupFullException
import os.abuyahya.habit.groups.domain.GroupNotFoundException
import os.abuyahya.habit.groups.domain.InvalidInviteCodeException

/** How groups' domain errors look over HTTP. Registered in `plugins/ErrorHandling.kt`. */
fun StatusPagesConfig.groupErrorResponses() {
    exception<GroupNotFoundException> { call, e ->
        call.respond(HttpStatusCode.NotFound, ApiError(ErrorCodes.GROUP_NOT_FOUND, e.message!!))
    }
    exception<InvalidInviteCodeException> { call, e ->
        call.respond(HttpStatusCode.NotFound, ApiError(ErrorCodes.INVITE_CODE_INVALID, e.message!!))
    }
    // 409 Conflict: the request is fine, but the group's current state doesn't allow it.
    exception<GroupFullException> { call, e ->
        call.respond(HttpStatusCode.Conflict, ApiError(ErrorCodes.GROUP_FULL, e.message!!))
    }
}
