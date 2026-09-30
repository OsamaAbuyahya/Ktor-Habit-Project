package os.abuyahya.habit.users.api

import io.ktor.server.response.*
import io.ktor.server.routing.*
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.security.UnauthorizedException
import os.abuyahya.habit.security.userId
import os.abuyahya.habit.users.domain.UserService

/** Must be placed inside `authenticate(JWT_AUTH) { }`. */
fun Route.userRoutes(userService: UserService) {
    get(ApiRoutes.ME) {
        // A valid token for a user that no longer exists (for example, a deleted account) is rejected too.
        val user = userService.findById(call.userId()) ?: throw UnauthorizedException()
        call.respond(user.toDto())
    }
}
