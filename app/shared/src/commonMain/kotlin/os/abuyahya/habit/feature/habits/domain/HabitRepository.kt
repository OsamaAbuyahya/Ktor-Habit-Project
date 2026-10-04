package os.abuyahya.habit.feature.habits.domain

import kotlinx.coroutines.flow.StateFlow

/**
 * The user's habits, kept in one shared list: when the form saves a habit, the Today screen sees it right away.
 * The list is null until the first successful load.
 */
interface HabitRepository {
    val habits: StateFlow<List<Habit>?>

    /** Loads the list from the server. */
    suspend fun refresh(): HabitResult<Unit>
    suspend fun get(id: String): HabitResult<Habit>
    suspend fun create(input: HabitInput): HabitResult<Habit>
    suspend fun update(id: String, input: HabitInput): HabitResult<Habit>
    suspend fun delete(id: String): HabitResult<Unit>

    /** Checks in for today. Returns the habit with its new streak. Safe to repeat. */
    suspend fun checkIn(id: String): HabitResult<Habit>

    /** Removes today's check-in. Returns the habit with its new streak. Safe to repeat. */
    suspend fun undoCheckIn(id: String): HabitResult<Habit>

    /** Forgets everything, for example on logout, so the next user never sees these habits. */
    fun clear()
}
