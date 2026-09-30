package os.abuyahya.habit.habits.domain

import os.abuyahya.habit.api.HabitRequest
import os.abuyahya.habit.errors.ValidationException
import os.abuyahya.habit.validation.HabitRules
import java.time.LocalTime
import java.util.UUID

class HabitService(private val habits: HabitRepository) {

    suspend fun list(userId: UUID): List<Habit> = habits.listFor(userId)

    suspend fun get(userId: UUID, habitId: UUID): Habit =
        habits.find(userId, habitId) ?: throw HabitNotFoundException()

    suspend fun create(userId: UUID, input: HabitRequest): Habit =
        habits.create(userId, input.toDraft())

    suspend fun update(userId: UUID, habitId: UUID, input: HabitRequest): Habit =
        habits.update(userId, habitId, input.toDraft()) ?: throw HabitNotFoundException()

    suspend fun delete(userId: UUID, habitId: UUID) {
        if (!habits.delete(userId, habitId)) throw HabitNotFoundException()
    }

    /** Checks the shared rules, then turns the request into clean domain values. */
    private fun HabitRequest.toDraft(): HabitDraft {
        val errors = HabitRules.validate(this)
        if (errors.isNotEmpty()) throw ValidationException(errors)
        return HabitDraft(
            name = name.trim(),
            emoji = emoji.trim(),
            color = color,
            reminderTime = reminderTime?.let(LocalTime::parse),
        )
    }
}
