package os.abuyahya.habit.security

import io.ktor.server.application.*
import io.ktor.server.auth.*
import java.util.UUID

/** The name of our JWT check. Protect routes with `authenticate(JWT_AUTH) { }`. */
const val JWT_AUTH = "jwt"

/** Who is calling. Available in routes inside `authenticate(JWT_AUTH) { }`. */
data class UserPrincipal(val userId: UUID)

/** No valid token, or the token's user doesn't exist anymore. Becomes 401. */
class UnauthorizedException : RuntimeException("Missing or invalid token")

/** The caller's user id. Only call this inside `authenticate(JWT_AUTH) { }`. */
fun ApplicationCall.userId(): UUID = principal<UserPrincipal>()?.userId ?: throw UnauthorizedException()
