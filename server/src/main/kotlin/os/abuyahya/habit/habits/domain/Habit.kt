package os.abuyahya.habit.habits.domain

import java.time.Instant
import java.time.LocalTime
import java.util.UUID

data class Habit(
    val id: UUID,
    val userId: UUID,
    val name: String,
    val emoji: String,
    val color: Int,
    /** The user's local time of day, or null for no reminder. */
    val reminderTime: LocalTime?,
    /** The group this habit is shared with, or null. */
    val groupId: UUID?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** The fields a user can set. Already validated when it reaches the repository. */
data class HabitDraft(
    val name: String,
    val emoji: String,
    val color: Int,
    val reminderTime: LocalTime?,
    /** Already checked: the user is a member of this group. */
    val groupId: UUID?,
)
