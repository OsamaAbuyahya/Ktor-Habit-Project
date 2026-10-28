package os.abuyahya.habit.feature.habits.domain.usecase

import kotlinx.coroutines.flow.StateFlow
import os.abuyahya.habit.api.HabitRequest
import os.abuyahya.habit.feature.auth.domain.usecase.LogoutUseCase
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.feature.habits.domain.HabitError
import os.abuyahya.habit.feature.habits.domain.HabitInput
import os.abuyahya.habit.feature.habits.domain.HabitRepository
import os.abuyahya.habit.feature.habits.domain.HabitResult
import os.abuyahya.habit.validation.HabitRules

/** The habit list as it changes. Null until it has loaded once. */
class ObserveHabitsUseCase(private val repository: HabitRepository) {
    operator fun invoke(): StateFlow<List<Habit>?> = repository.habits
}

/** Loads the list from the server. An expired login logs the user out. */
class RefreshHabitsUseCase(
    private val repository: HabitRepository,
    private val logout: LogoutUseCase,
) {
    suspend operator fun invoke(): HabitResult<Unit> = repository.refresh().logoutIfUnauthorized(logout)
}

class GetHabitUseCase(
    private val repository: HabitRepository,
    private val logout: LogoutUseCase,
) {
    suspend operator fun invoke(id: String): HabitResult<Habit> = repository.get(id).logoutIfUnauthorized(logout)
}

/** Creates a habit (no [id]) or updates one. Checks the shared `HabitRules` first, like the server does. */
class SaveHabitUseCase(
    private val repository: HabitRepository,
    private val logout: LogoutUseCase,
) {
    suspend operator fun invoke(id: String?, input: HabitInput): HabitResult<Habit> {
        val errors = HabitRules.validate(HabitRequest(input.name, input.emoji, input.color, input.reminderTime, input.groupId))
        if (errors.isNotEmpty()) return HabitResult.Failure(HabitError.Validation(errors))

        val clean = input.copy(name = input.name.trim())
        val result = if (id == null) repository.create(clean) else repository.update(id, clean)
        return result.logoutIfUnauthorized(logout)
    }
}

class DeleteHabitUseCase(
    private val repository: HabitRepository,
    private val logout: LogoutUseCase,
) {
    suspend operator fun invoke(id: String): HabitResult<Unit> = repository.delete(id).logoutIfUnauthorized(logout)
}

/** Today's check-in: checks in if not done yet, undoes it if already done (tapping the button again). */
class ToggleCheckInUseCase(
    private val repository: HabitRepository,
    private val logout: LogoutUseCase,
) {
    suspend operator fun invoke(habit: Habit): HabitResult<Habit> {
        val result = if (habit.doneToday) repository.undoCheckIn(habit.id) else repository.checkIn(habit.id)
        return result.logoutIfUnauthorized(logout)
    }
}

/** The snackbar's Undo: removes today's check-in. */
class UndoCheckInUseCase(
    private val repository: HabitRepository,
    private val logout: LogoutUseCase,
) {
    suspend operator fun invoke(id: String): HabitResult<Habit> = repository.undoCheckIn(id).logoutIfUnauthorized(logout)
}

private fun <T> HabitResult<T>.logoutIfUnauthorized(logout: LogoutUseCase): HabitResult<T> = also {
    if (it is HabitResult.Failure && it.error == HabitError.Unauthorized) logout()
}
