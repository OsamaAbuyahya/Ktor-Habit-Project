package os.abuyahya.habit.feature.habits.presentation.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import os.abuyahya.habit.feature.habits.domain.HabitResult
import os.abuyahya.habit.feature.habits.domain.usecase.ObserveHabitsUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.RefreshHabitsUseCase

class TodayViewModel(
    observeHabits: ObserveHabitsUseCase,
    private val refreshHabits: RefreshHabitsUseCase,
) : ViewModel() {

    private val loading = MutableStateFlow(LoadStatus(isLoading = true, failed = false))

    val state: StateFlow<TodayState> = combine(observeHabits(), loading) { habits, status ->
        TodayState(habits = habits, isLoading = status.isLoading, loadFailed = status.failed)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, TodayState(habits = observeHabits().value))

    init {
        refresh()
    }

    fun onIntent(intent: TodayIntent) {
        when (intent) {
            TodayIntent.Retry -> refresh()
        }
    }

    private fun refresh() {
        loading.value = LoadStatus(isLoading = true, failed = false)
        viewModelScope.launch {
            val result = refreshHabits()
            loading.value = LoadStatus(isLoading = false, failed = result is HabitResult.Failure)
        }
    }

    private data class LoadStatus(val isLoading: Boolean, val failed: Boolean)
}
