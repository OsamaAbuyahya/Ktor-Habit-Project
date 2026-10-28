package os.abuyahya.habit.habits.domain

import kotlinx.coroutines.runBlocking
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.api.HabitRequest
import os.abuyahya.habit.errors.ValidationException
import os.abuyahya.habit.groups.domain.GroupRepository
import java.time.Instant
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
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
            Habit(UUID.randomUUID(), userId, draft.name, draft.emoji, draft.color, draft.reminderTime, draft.groupId, Instant.EPOCH, Instant.EPOCH)
                .also { habits += it }
        override suspend fun update(userId: UUID, habitId: UUID, draft: HabitDraft): Habit? {
            val index = habits.indexOfFirst { it.id == habitId && it.userId == userId }
            if (index < 0) return null
            habits[index] = habits[index].copy(name = draft.name, emoji = draft.emoji, color = draft.color, reminderTime = draft.reminderTime, groupId = draft.groupId)
            return habits[index]
        }
        override suspend fun delete(userId: UUID, habitId: UUID) = habits.removeIf { it.id == habitId && it.userId == userId }
    }

    /** Check-ins in a map: habit id → dates. */
    private class FakeCheckinRepository : CheckinRepository {
        val dates = mutableMapOf<UUID, MutableSet<LocalDate>>()
        override suspend fun add(habitId: UUID, date: LocalDate) = dates.getOrPut(habitId) { mutableSetOf() }.add(date)
        override suspend fun remove(habitId: UUID, date: LocalDate) = dates[habitId]?.remove(date) ?: false
        override suspend fun datesFor(habitIds: Collection<UUID>) =
            habitIds.mapNotNull { id -> dates[id]?.let { id to it.toList() } }.toMap()
    }

    private val repository = FakeHabitRepository()
    private val checkins = FakeCheckinRepository()
    // 2026-10-03 at 21:30 UTC: already Oct 4 in Amman (UTC+3), still Oct 3 in New York (UTC-4).
    private val clock = Clock.fixed(Instant.parse("2026-10-03T21:30:00Z"), ZoneOffset.UTC)
    /** Only membership matters to HabitService: [memberships] holds (group, user) pairs. */
    private class FakeGroups(val memberships: MutableSet<Pair<UUID, UUID>> = mutableSetOf()) : GroupRepository {
        override suspend fun isMember(groupId: UUID, userId: UUID) = (groupId to userId) in memberships
        override suspend fun create(name: String, inviteCode: String, creatorId: UUID, now: Instant) = error("not used")
        override suspend fun findByCode(inviteCode: String) = error("not used")
        override suspend fun findForMember(groupId: UUID, userId: UUID) = error("not used")
        override suspend fun listForUser(userId: UUID) = error("not used")
        override suspend fun addMember(groupId: UUID, userId: UUID, maxMembers: Int, now: Instant) = error("not used")
        override suspend fun removeMember(groupId: UUID, userId: UUID) = error("not used")
    }

    private val groups = FakeGroups()
    private val service = HabitService(repository, checkins, groups, clock)
    private val amman = ZoneId.of("Asia/Amman")
    private val newYork = ZoneId.of("America/New_York")
    private val sara = UUID.randomUUID()
    private val omar = UUID.randomUUID()

    @Test
    fun createCleansInputAndParsesTime(): Unit = runBlocking {
        val habit = service.create(sara, HabitRequest("  Read  ", " 📖 ", 2, "07:30")).habit

        assertEquals("Read", habit.name)
        assertEquals("📖", habit.emoji)
        assertEquals(LocalTime.of(7, 30), habit.reminderTime)
    }

    @Test
    fun invalidInputIsNotSaved(): Unit = runBlocking {
        assertFailsWith<ValidationException> { service.create(sara, HabitRequest("", "📖", 2)) }
        assertTrue(repository.habits.isEmpty())
    }

    @Test
    fun missingHabitsBecomeNotFound(): Unit = runBlocking {
        val sarasHabit = service.create(sara, HabitRequest("Read", "📖", 2)).habit

        assertFailsWith<HabitNotFoundException> { service.get(omar, sarasHabit.id, amman) }
        assertFailsWith<HabitNotFoundException> { service.update(omar, sarasHabit.id, HabitRequest("Mine now", "📖", 2), amman) }
        assertFailsWith<HabitNotFoundException> { service.delete(omar, sarasHabit.id) }
        assertFailsWith<HabitNotFoundException> { service.checkIn(omar, sarasHabit.id, amman) }
        assertEquals(listOf(sarasHabit), service.list(sara, amman).map { it.habit })
        assertTrue(checkins.dates.isEmpty())
    }

    @Test
    fun sharingNeedsMembershipOfThatGroup(): Unit = runBlocking {
        val crew = UUID.randomUUID()
        val strangers = UUID.randomUUID()
        groups.memberships += crew to sara

        val shared = service.create(sara, HabitRequest("Run", "🏃", 0, groupId = crew.toString())).habit
        assertEquals(crew, shared.groupId)

        val error = assertFailsWith<ValidationException> {
            service.create(sara, HabitRequest("Run", "🏃", 0, groupId = strangers.toString()))
        }
        assertEquals(listOf(FieldError("groupId", ErrorCodes.GROUP_NOT_FOUND)), error.fields)
    }

    @Test
    fun todayDependsOnTheUsersTimeZone() {
        assertEquals(LocalDate.of(2026, 10, 4), service.today(amman))
        assertEquals(LocalDate.of(2026, 10, 3), service.today(newYork))
    }

    @Test
    fun checkInSavesTheUsersLocalDate(): Unit = runBlocking {
        val habit = service.create(sara, HabitRequest("Read", "📖", 2)).habit

        val result = service.checkIn(sara, habit.id, amman)

        assertTrue(result.created)
        assertEquals(setOf(LocalDate.of(2026, 10, 4)), checkins.dates[habit.id]?.toSet())
        assertEquals(HabitProgress(doneToday = true, currentStreak = 1, bestStreak = 1), result.habit.progress)
    }

    @Test
    fun secondCheckInChangesNothing(): Unit = runBlocking {
        val habit = service.create(sara, HabitRequest("Read", "📖", 2)).habit
        service.checkIn(sara, habit.id, amman)

        val again = service.checkIn(sara, habit.id, amman)

        assertEquals(false, again.created)
        assertEquals(1, checkins.dates[habit.id]?.size)
    }

    @Test
    fun undoRemovesOnlyToday(): Unit = runBlocking {
        val habit = service.create(sara, HabitRequest("Read", "📖", 2)).habit
        checkins.add(habit.id, LocalDate.of(2026, 10, 3)) // yesterday in Amman
        service.checkIn(sara, habit.id, amman)

        val after = service.undoCheckIn(sara, habit.id, amman)

        assertEquals(setOf(LocalDate.of(2026, 10, 3)), checkins.dates[habit.id]?.toSet())
        // Not done today, but yesterday still counts: the streak isn't broken until the day ends.
        // Best is 1 again: streaks are calculated from the check-ins that exist, and today's is gone.
        assertEquals(HabitProgress(doneToday = false, currentStreak = 1, bestStreak = 1), after.progress)
    }
}
