package os.abuyahya.habit.feature.habits.presentation.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import os.abuyahya.habit.feature.habits.domain.HabitError
import os.abuyahya.habit.feature.habits.domain.HabitResult
import os.abuyahya.habit.feature.habits.domain.usecase.ObserveHabitsUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.RefreshHabitsUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.ToggleCheckInUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.UndoCheckInUseCase

class TodayViewModel(
    observeHabits: ObserveHabitsUseCase,
    private val refreshHabits: RefreshHabitsUseCase,
    private val toggleCheckIn: ToggleCheckInUseCase,
    private val undoCheckIn: UndoCheckInUseCase,
) : ViewModel() {

    private val loading = MutableStateFlow(LoadStatus(isLoading = true, failed = false))
    private val pending = MutableStateFlow(emptySet<String>())

    val state: StateFlow<TodayState> = combine(observeHabits(), loading, pending) { habits, status, pendingIds ->
        TodayState(habits = habits, isLoading = status.isLoading, loadFailed = status.failed, pendingIds = pendingIds)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, TodayState(habits = observeHabits().value))

    private val _effects = Channel<TodayEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var refreshing = false

    init {
        refresh()
    }

    fun onIntent(intent: TodayIntent) {
        when (intent) {
            TodayIntent.Retry, TodayIntent.Refresh -> refresh()
            is TodayIntent.ToggleCheckIn -> toggle(intent.habitId)
            is TodayIntent.UndoCheckIn -> undo(intent.habitId)
        }
    }

    private fun refresh() {
        // The screen asks again when it comes back into view; one load at a time is enough.
        if (refreshing) return
        refreshing = true
        loading.value = loading.value.copy(isLoading = true)
        viewModelScope.launch {
            val result = refreshHabits()
            loading.value = LoadStatus(isLoading = false, failed = result is HabitResult.Failure)
            refreshing = false
        }
    }

    private fun toggle(habitId: String) {
        val habit = state.value.habits?.firstOrNull { it.id == habitId } ?: return
        if (habitId in pending.value) return // already sending; ignore extra taps

        pending.update { it + habitId }
        viewModelScope.launch {
            val result = toggleCheckIn(habit)
            pending.update { it - habitId }
            when (result) {
                // Only a new check-in gets the celebration message; undoing is quiet.
                is HabitResult.Success -> if (!habit.doneToday && result.value.doneToday) {
                    _effects.send(TodayEffect.CheckedIn(habitId, result.value.currentStreak))
                }
                is HabitResult.Failure -> sendError(result.error)
            }
        }
    }

    private fun undo(habitId: String) {
        if (habitId in pending.value) return
        pending.update { it + habitId }
        viewModelScope.launch {
            val result = undoCheckIn(habitId)
            pending.update { it - habitId }
            if (result is HabitResult.Failure) sendError(result.error)
        }
    }

    private suspend fun sendError(error: HabitError) {
        when (error) {
            HabitError.Network -> _effects.send(TodayEffect.ShowOffline)
            // Deleted on another phone: reload, and it disappears from the list.
            HabitError.NotFound -> refresh()
            // An expired login already logged the user out.
            HabitError.Unauthorized -> Unit
            else -> _effects.send(TodayEffect.ShowGenericError)
        }
    }

    private data class LoadStatus(val isLoading: Boolean, val failed: Boolean)
}
