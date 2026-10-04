package os.abuyahya.habit.habits.domain

import java.time.LocalDate
import java.util.UUID

/**
 * Check-ins, one per habit per day. Callers check the habit's owner first (HabitService does);
 * this repository only knows habits and dates.
 */
interface CheckinRepository {
    /** Saves a check-in. If that day already has one, nothing changes. Returns true if it was new. */
    suspend fun add(habitId: UUID, date: LocalDate): Boolean

    /** Returns true if there was a check-in to remove. */
    suspend fun remove(habitId: UUID, date: LocalDate): Boolean

    /** All check-in dates for these habits. Habits without check-ins are missing from the map. */
    suspend fun datesFor(habitIds: Collection<UUID>): Map<UUID, List<LocalDate>>
}
