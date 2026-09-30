package os.abuyahya.habit.habits.domain

import java.util.UUID

/**
 * Every method takes the owner's [userId] and only touches that user's habits.
 * This is the authorization rule, applied in the query itself: another user's habit simply isn't found.
 */
interface HabitRepository {
    suspend fun listFor(userId: UUID): List<Habit>
    suspend fun find(userId: UUID, habitId: UUID): Habit?
    suspend fun create(userId: UUID, draft: HabitDraft): Habit
    /** Returns null if the habit doesn't exist or belongs to someone else. */
    suspend fun update(userId: UUID, habitId: UUID, draft: HabitDraft): Habit?
    /** Returns false if the habit doesn't exist or belongs to someone else. */
    suspend fun delete(userId: UUID, habitId: UUID): Boolean
}
