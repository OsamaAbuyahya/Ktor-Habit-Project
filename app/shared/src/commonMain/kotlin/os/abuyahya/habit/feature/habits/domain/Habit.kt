package os.abuyahya.habit.feature.habits.domain

import os.abuyahya.habit.api.FieldError

data class Habit(
    val id: String,
    val name: String,
    val emoji: String,
    /** Index into the design's 6 habit colors. */
    val color: Int,
    /** Local time of day, "HH:mm", or null for no reminder. */
    val reminderTime: String?,
    /** Checked in on the user's today. */
    val doneToday: Boolean = false,
    /** Days in a row up to today (or yesterday, if today isn't done yet). */
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    /** The group it's shared with, or null for "Just me". */
    val groupId: String? = null,
)

/** What the user fills in on the habit form. */
data class HabitInput(
    val name: String,
    val emoji: String,
    val color: Int,
    val reminderTime: String?,
    val groupId: String? = null,
)

sealed interface HabitResult<out T> {
    data class Success<T>(val value: T) : HabitResult<T>
    data class Failure(val error: HabitError) : HabitResult<Nothing>
}

sealed interface HabitError {
    data class Validation(val fields: List<FieldError>) : HabitError
    /** Deleted (maybe on another phone), or not ours. */
    data object NotFound : HabitError
    /** The login token is no longer valid. */
    data object Unauthorized : HabitError
    data object Network : HabitError
    data object Unknown : HabitError
}
