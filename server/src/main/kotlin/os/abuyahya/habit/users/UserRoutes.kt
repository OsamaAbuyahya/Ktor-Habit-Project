package os.abuyahya.habit.users

import io.ktor.server.response.*
import io.ktor.server.routing.*
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.auth.userId
import os.abuyahya.habit.errors.UnauthorizedException

/** Must be placed inside `authenticate(JWT_AUTH) { }`. */
fun Route.userRoutes(users: UserRepository) {
    get(ApiRoutes.ME) {
        // A valid token for a user that no longer exists (for example, a deleted account) is rejected too.
        val user = users.findById(call.userId()) ?: throw UnauthorizedException()
        call.respond(user.toDto())
    }
}
