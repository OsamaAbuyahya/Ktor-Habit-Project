package os.abuyahya.habit.feature.habits.presentation.today

import os.abuyahya.habit.feature.habits.domain.Habit

data class TodayState(
    /** Null until the list has loaded once. */
    val habits: List<Habit>? = null,
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
) {
    val showSkeleton: Boolean get() = habits == null && isLoading
    val showError: Boolean get() = habits == null && !isLoading && loadFailed
    val showEmpty: Boolean get() = habits?.isEmpty() == true
}

sealed interface TodayIntent {
    data object Retry : TodayIntent
}
