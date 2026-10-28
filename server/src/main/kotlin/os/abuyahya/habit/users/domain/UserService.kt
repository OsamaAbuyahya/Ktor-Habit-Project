package os.abuyahya.habit.users.domain

import java.time.ZoneId
import java.util.UUID

class UserService(private val users: UserRepository) {
    /** Null if the user doesn't exist, for example after the account was deleted. */
    suspend fun findById(id: UUID): User? = users.findById(id)

    suspend fun updateTimeZone(id: UUID, zone: ZoneId) = users.updateTimeZone(id, zone.id)
}
