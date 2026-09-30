package os.abuyahya.habit.users.domain

import java.util.UUID

class UserService(private val users: UserRepository) {
    /** Null if the user doesn't exist, for example after the account was deleted. */
    suspend fun findById(id: UUID): User? = users.findById(id)
}
