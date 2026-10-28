package os.abuyahya.habit.users.domain

import java.util.UUID

/** Where users are stored. The domain only knows this interface; `data/` implements it with Exposed. */
interface UserRepository {
    /** Returns the new user, or null if the email is already used. */
    suspend fun create(name: String, email: String, passwordHash: String): User?
    suspend fun findByEmail(email: String): User?
    suspend fun findById(id: UUID): User?

    /** Saves the user's current time zone. Does nothing (no write) if it's already the same. */
    suspend fun updateTimeZone(id: UUID, timeZone: String)
}
