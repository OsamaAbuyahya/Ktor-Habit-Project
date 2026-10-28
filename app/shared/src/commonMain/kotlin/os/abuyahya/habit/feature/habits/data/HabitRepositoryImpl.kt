package os.abuyahya.habit.feature.habits.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.HabitDto
import os.abuyahya.habit.api.HabitRequest
import os.abuyahya.habit.data.network.ApiResult
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.feature.habits.domain.HabitError
import os.abuyahya.habit.feature.habits.domain.HabitInput
import os.abuyahya.habit.feature.habits.domain.HabitRepository
import os.abuyahya.habit.feature.habits.domain.HabitResult

class HabitRepositoryImpl(private val api: HabitApi) : HabitRepository {

    private val _habits = MutableStateFlow<List<Habit>?>(null)
    override val habits: StateFlow<List<Habit>?> = _habits.asStateFlow()

    override suspend fun refresh(): HabitResult<Unit> = api.list().map { list ->
        _habits.value = list.map { it.toDomain() }
    }

    override suspend fun get(id: String): HabitResult<Habit> = api.get(id).map { it.toDomain() }

    override suspend fun create(input: HabitInput): HabitResult<Habit> = api.create(input.toRequest()).map { dto ->
        dto.toDomain().also { habit -> _habits.update { (it ?: emptyList()) + habit } }
    }

    override suspend fun update(id: String, input: HabitInput): HabitResult<Habit> =
        api.update(id, input.toRequest()).map { it.toDomain().also(::replaceInList) }

    override suspend fun checkIn(id: String): HabitResult<Habit> =
        api.checkIn(id).map { it.toDomain().also(::replaceInList) }

    override suspend fun undoCheckIn(id: String): HabitResult<Habit> =
        api.undoCheckIn(id).map { it.toDomain().also(::replaceInList) }

    private fun replaceInList(habit: Habit) {
        _habits.update { list -> list?.map { if (it.id == habit.id) habit else it } }
    }

    override suspend fun delete(id: String): HabitResult<Unit> {
        val result = api.delete(id).map { }
        // Already gone on the server is fine too: remove it here either way.
        if (result is HabitResult.Success || (result as HabitResult.Failure).error == HabitError.NotFound) {
            _habits.update { list -> list?.filterNot { it.id == id } }
        }
        return result
    }

    override fun clear() {
        _habits.value = null
    }

    private inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): HabitResult<R> = when (this) {
        is ApiResult.Success -> HabitResult.Success(transform(value))
        is ApiResult.NetworkError -> HabitResult.Failure(HabitError.Network)
        is ApiResult.HttpError -> HabitResult.Failure(
            when {
                status == 401 -> HabitError.Unauthorized
                error?.code == ErrorCodes.HABIT_NOT_FOUND -> HabitError.NotFound
                error?.code == ErrorCodes.VALIDATION_FAILED -> HabitError.Validation(error.fields)
                else -> HabitError.Unknown
            }
        )
    }
}

private fun HabitDto.toDomain() = Habit(
    id = id,
    name = name,
    emoji = emoji,
    color = color,
    reminderTime = reminderTime,
    doneToday = doneToday,
    currentStreak = currentStreak,
    bestStreak = bestStreak,
    groupId = groupId,
)

private fun HabitInput.toRequest() = HabitRequest(name = name, emoji = emoji, color = color, reminderTime = reminderTime, groupId = groupId)
