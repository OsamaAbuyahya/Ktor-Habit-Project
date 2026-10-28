package os.abuyahya.habit.groups.domain

import java.time.Instant
import java.util.UUID

data class Group(
    val id: UUID,
    val name: String,
    /** 7 letters, no dash. */
    val inviteCode: String,
    val createdAt: Instant,
)

/** What happened when someone tried to join. */
enum class JoinOutcome { Joined, AlreadyMember, Full }
