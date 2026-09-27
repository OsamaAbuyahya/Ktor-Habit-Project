package os.abuyahya.habit.users

import os.abuyahya.habit.api.UserDto
import java.time.Instant
import java.util.UUID

data class User(
    val id: UUID,
    val name: String,
    val email: String,
    val passwordHash: String,
    val createdAt: Instant,
)

/** The public view of a user. Never includes [User.passwordHash]. */
fun User.toDto() = UserDto(id = id.toString(), name = name, email = email)
