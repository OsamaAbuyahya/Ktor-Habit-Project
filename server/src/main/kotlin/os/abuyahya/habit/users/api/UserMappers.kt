package os.abuyahya.habit.users.api

import os.abuyahya.habit.api.UserDto
import os.abuyahya.habit.users.domain.User

/** The public view of a user. Never includes [User.passwordHash]. */
fun User.toDto() = UserDto(id = id.toString(), name = name, email = email)
