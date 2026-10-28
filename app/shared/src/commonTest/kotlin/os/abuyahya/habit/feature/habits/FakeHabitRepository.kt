package os.abuyahya.habit.feature.habits

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.feature.habits.domain.HabitError
import os.abuyahya.habit.feature.habits.domain.HabitInput
import os.abuyahya.habit.feature.habits.domain.HabitRepository
import os.abuyahya.habit.feature.habits.domain.HabitResult

/** An in-memory repository. Set [failWith] to make the next calls fail, and [gate] to hold answers. */
class FakeHabitRepository(initial: List<Habit>? = null) : HabitRepository {
    override val habits = MutableStateFlow(initial)
    /** What the "server" has; refresh() copies it into [habits]. */
    val server = initial.orEmpty().toMutableList()
    var failWith: HabitError? = null
    var gate: CompletableDeferred<Unit>? = null
    val calls = mutableListOf<String>()
    private var nextId = 100

    private suspend fun <T> answer(block: () -> T): HabitResult<T> {
        gate?.await()
        failWith?.let { return HabitResult.Failure(it) }
        return HabitResult.Success(block())
    }

    override suspend fun refresh() = answer { habits.value = server.toList() }.also { calls += "refresh" }

    override suspend fun get(id: String): HabitResult<Habit> {
        calls += "get:$id"
        return answer { server.firstOrNull { it.id == id } }.let {
            if (it is HabitResult.Success && it.value == null) HabitResult.Failure(HabitError.NotFound)
            else @Suppress("UNCHECKED_CAST") (it as HabitResult<Habit>)
        }
    }

    override suspend fun create(input: HabitInput) = answer {
        Habit("h${nextId++}", input.name, input.emoji, input.color, input.reminderTime, groupId = input.groupId).also {
            server += it
            habits.value = habits.value.orEmpty() + it
        }
    }.also { calls += "create:${input.name}" }

    override suspend fun update(id: String, input: HabitInput): HabitResult<Habit> {
        calls += "update:$id"
        return answer {
            val updated = Habit(id, input.name, input.emoji, input.color, input.reminderTime, groupId = input.groupId)
            server.indices.filter { server[it].id == id }.forEach { server[it] = updated }
            habits.value = habits.value?.map { if (it.id == id) updated else it }
            updated
        }
    }

    override suspend fun delete(id: String) = answer {
        server.removeAll { it.id == id }
        habits.value = habits.value?.filterNot { it.id == id }
        Unit
    }.also { calls += "delete:$id" }

    override suspend fun checkIn(id: String): HabitResult<Habit> = setDone(id, done = true).also { calls += "checkIn:$id" }

    override suspend fun undoCheckIn(id: String): HabitResult<Habit> = setDone(id, done = false).also { calls += "undo:$id" }

    private suspend fun setDone(id: String, done: Boolean): HabitResult<Habit> {
        val result = answer {
            val habit = server.firstOrNull { it.id == id } ?: return@answer null
            val streak = if (done == habit.doneToday) habit.currentStreak else habit.currentStreak + if (done) 1 else -1
            habit.copy(doneToday = done, currentStreak = streak).also { updated ->
                server.indices.filter { server[it].id == id }.forEach { server[it] = updated }
                habits.value = habits.value?.map { if (it.id == id) updated else it }
            }
        }
        if (result is HabitResult.Success && result.value == null) return HabitResult.Failure(HabitError.NotFound)
        @Suppress("UNCHECKED_CAST")
        return result as HabitResult<Habit>
    }

    override fun clear() {
        habits.value = null
        calls += "clear"
    }
}
