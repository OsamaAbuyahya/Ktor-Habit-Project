package os.abuyahya.habit.feature.habits.presentation.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.feature.groups.domain.usecase.ObserveGroupsUseCase
import os.abuyahya.habit.feature.groups.domain.usecase.RefreshGroupsUseCase
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.feature.habits.domain.HabitError
import os.abuyahya.habit.feature.habits.domain.HabitInput
import os.abuyahya.habit.feature.habits.domain.HabitResult
import os.abuyahya.habit.feature.habits.domain.usecase.DeleteHabitUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.GetHabitUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.ObserveHabitsUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.SaveHabitUseCase

/** @param habitId the habit to edit, or null to create a new one. */
class HabitFormViewModel(
    private val habitId: String?,
    observeHabits: ObserveHabitsUseCase,
    private val getHabit: GetHabitUseCase,
    private val saveHabit: SaveHabitUseCase,
    private val deleteHabit: DeleteHabitUseCase,
    observeGroups: ObserveGroupsUseCase,
    private val refreshGroups: RefreshGroupsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HabitFormState(habitId = habitId))
    val state: StateFlow<HabitFormState> = _state.asStateFlow()

    private val _effects = Channel<HabitFormEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        // The group picker lists the user's groups; load them if the Groups tab hasn't yet.
        observeGroups()
            .onEach { groups -> _state.update { it.copy(groups = groups.orEmpty().map { g -> GroupOption(g.id, g.name) }) } }
            .launchIn(viewModelScope)
        if (observeGroups().value == null) viewModelScope.launch { refreshGroups() }

        if (habitId != null) {
            // Use the list we already have, so the form opens filled in; ask the server only if it isn't there.
            val cached = observeHabits().value?.firstOrNull { it.id == habitId }
            if (cached != null) fill(cached) else load(habitId)
        }
    }

    fun onIntent(intent: HabitFormIntent) {
        when (intent) {
            is HabitFormIntent.NameChanged -> _state.update {
                // "Too long" shows while typing; "required" only after trying to save.
                it.copy(name = intent.value, nameProblem = if (it.copy(name = intent.value).nameTooLong) HabitNameProblem.TooLong else null)
            }
            is HabitFormIntent.EmojiPicked -> _state.update { it.copy(emoji = intent.emoji) }
            is HabitFormIntent.ColorPicked -> _state.update { it.copy(color = intent.color) }
            HabitFormIntent.ReminderToggled -> _state.update { it.copy(reminderOn = !it.reminderOn) }
            is HabitFormIntent.ReminderTimePicked -> _state.update { it.copy(reminderTime = intent.time) }
            is HabitFormIntent.GroupPicked -> _state.update { it.copy(groupId = intent.groupId) }
            HabitFormIntent.Save -> save()
            HabitFormIntent.DeleteClicked -> _state.update { it.copy(showDeleteDialog = true) }
            HabitFormIntent.DeleteDismissed -> _state.update { it.copy(showDeleteDialog = false) }
            HabitFormIntent.DeleteConfirmed -> delete()
        }
    }

    private fun load(id: String) {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = getHabit(id)) {
                is HabitResult.Success -> fill(result.value)
                is HabitResult.Failure -> {
                    _state.update { it.copy(isLoading = false) }
                    when (result.error) {
                        HabitError.NotFound -> _effects.send(HabitFormEffect.Gone)
                        HabitError.Network -> _state.update { it.copy(isOffline = true) }
                        else -> _effects.send(HabitFormEffect.ShowGenericError)
                    }
                }
            }
        }
    }

    private fun fill(habit: Habit) = _state.update {
        it.copy(
            name = habit.name,
            emoji = habit.emoji,
            color = habit.color,
            reminderOn = habit.reminderTime != null,
            reminderTime = habit.reminderTime ?: it.reminderTime,
            groupId = habit.groupId,
            isLoading = false,
        )
    }

    private fun save() {
        val current = _state.value
        if (current.isSaving || current.isLoading) return

        _state.update { it.copy(isSaving = true, isOffline = false) }
        viewModelScope.launch {
            val input = HabitInput(
                name = current.name,
                emoji = current.emoji,
                color = current.color,
                reminderTime = current.reminderTime.takeIf { current.reminderOn },
                groupId = current.groupId,
            )
            val result = saveHabit(current.habitId, input)
            _state.update { it.copy(isSaving = false) }
            when (result) {
                is HabitResult.Success -> _effects.send(HabitFormEffect.Saved)
                is HabitResult.Failure -> handleFailure(result.error)
            }
        }
    }

    private fun delete() {
        val id = _state.value.habitId ?: return
        _state.update { it.copy(showDeleteDialog = false, isSaving = true, isOffline = false) }
        viewModelScope.launch {
            val result = deleteHabit(id)
            _state.update { it.copy(isSaving = false) }
            when (result) {
                is HabitResult.Success -> _effects.send(HabitFormEffect.Deleted)
                // Already deleted somewhere else: the result the user wanted.
                is HabitResult.Failure -> if (result.error == HabitError.NotFound) _effects.send(HabitFormEffect.Deleted) else handleFailure(result.error)
            }
        }
    }

    private suspend fun handleFailure(error: HabitError) {
        when (error) {
            is HabitError.Validation -> {
                val nameCode = error.fields.firstOrNull { it.field == "name" }?.code
                val problem = when (nameCode) {
                    ErrorCodes.NAME_EMPTY -> HabitNameProblem.Required
                    ErrorCodes.NAME_TOO_LONG -> HabitNameProblem.TooLong
                    else -> null
                }
                // Icon, color and time come from pickers, so only the name can really be wrong.
                if (problem != null) _state.update { it.copy(nameProblem = problem) } else _effects.send(HabitFormEffect.ShowGenericError)
            }
            HabitError.NotFound -> _effects.send(HabitFormEffect.Gone)
            HabitError.Network -> _state.update { it.copy(isOffline = true) }
            // An expired login already logged the user out; the app leaves this screen by itself.
            HabitError.Unauthorized -> Unit
            HabitError.Unknown -> _effects.send(HabitFormEffect.ShowGenericError)
        }
    }
}
