package os.abuyahya.habit.users.domain

import java.time.Instant
import java.util.UUID

data class User(
    val id: UUID,
    val name: String,
    val email: String,
    val passwordHash: String,
    val createdAt: Instant,
)
