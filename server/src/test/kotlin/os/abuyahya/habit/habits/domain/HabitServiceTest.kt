package os.abuyahya.habit.habits.domain

import kotlinx.coroutines.runBlocking
import os.abuyahya.habit.api.HabitRequest
import os.abuyahya.habit.errors.ValidationException
import java.time.Instant
import java.time.LocalTime
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class HabitServiceTest {

    /** Keeps habits in a list, and applies the owner rule like the real repository. */
    private class FakeHabitRepository : HabitRepository {
        val habits = mutableListOf<Habit>()
        override suspend fun listFor(userId: UUID) = habits.filter { it.userId == userId }
        override suspend fun find(userId: UUID, habitId: UUID) = habits.firstOrNull { it.id == habitId && it.userId == userId }
        override suspend fun create(userId: UUID, draft: HabitDraft) =
            Habit(UUID.randomUUID(), userId, draft.name, draft.emoji, draft.color, draft.reminderTime, Instant.EPOCH, Instant.EPOCH)
                .also { habits += it }
        override suspend fun update(userId: UUID, habitId: UUID, draft: HabitDraft): Habit? {
            val index = habits.indexOfFirst { it.id == habitId && it.userId == userId }
            if (index < 0) return null
            habits[index] = habits[index].copy(name = draft.name, emoji = draft.emoji, color = draft.color, reminderTime = draft.reminderTime)
            return habits[index]
        }
        override suspend fun delete(userId: UUID, habitId: UUID) = habits.removeIf { it.id == habitId && it.userId == userId }
    }

    private val repository = FakeHabitRepository()
    private val service = HabitService(repository)
    private val sara = UUID.randomUUID()
    private val omar = UUID.randomUUID()

    @Test
    fun createCleansInputAndParsesTime() = runBlocking {
        val habit = service.create(sara, HabitRequest("  Read  ", " 📖 ", 2, "07:30"))

        assertEquals("Read", habit.name)
        assertEquals("📖", habit.emoji)
        assertEquals(LocalTime.of(7, 30), habit.reminderTime)
    }

    @Test
    fun invalidInputIsNotSaved() = runBlocking {
        assertFailsWith<ValidationException> { service.create(sara, HabitRequest("", "📖", 2)) }
        assertTrue(repository.habits.isEmpty())
    }

    @Test
    fun missingHabitsBecomeNotFound() = runBlocking {
        val sarasHabit = service.create(sara, HabitRequest("Read", "📖", 2))

        assertFailsWith<HabitNotFoundException> { service.get(omar, sarasHabit.id) }
        assertFailsWith<HabitNotFoundException> { service.update(omar, sarasHabit.id, HabitRequest("Mine now", "📖", 2)) }
        assertFailsWith<HabitNotFoundException> { service.delete(omar, sarasHabit.id) }
        assertEquals(listOf(sarasHabit), service.list(sara))
    }
}
