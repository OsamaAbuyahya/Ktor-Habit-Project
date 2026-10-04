package os.abuyahya.habit.feature.habits.presentation.today

import os.abuyahya.habit.feature.habits.domain.Habit

data class TodayState(
    /** Null until the list has loaded once. */
    val habits: List<Habit>? = null,
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    /** Habits whose check-in is being sent right now (their button shows a spinner). */
    val pendingIds: Set<String> = emptySet(),
) {
    val showSkeleton: Boolean get() = habits == null && isLoading
    val showError: Boolean get() = habits == null && !isLoading && loadFailed
    val showEmpty: Boolean get() = habits?.isEmpty() == true

    val total: Int get() = habits?.size ?: 0
    val doneCount: Int get() = habits?.count { it.doneToday } ?: 0
    val showSummary: Boolean get() = total > 0 && doneCount < total
    val allDone: Boolean get() = total > 0 && doneCount == total
}

sealed interface TodayIntent {
    data object Retry : TodayIntent
    /** The app came back to the screen: reload, because the day may have changed. */
    data object Refresh : TodayIntent
    /** The round button: check in, or undo if already done. */
    data class ToggleCheckIn(val habitId: String) : TodayIntent
    /** The snackbar's Undo. */
    data class UndoCheckIn(val habitId: String) : TodayIntent
}

sealed interface TodayEffect {
    /** "Nice! 6 days in a row 🔥", with Undo. */
    data class CheckedIn(val habitId: String, val streak: Int) : TodayEffect
    data object ShowOffline : TodayEffect
    data object ShowGenericError : TodayEffect
}
