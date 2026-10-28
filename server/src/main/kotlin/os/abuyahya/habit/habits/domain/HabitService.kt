package os.abuyahya.habit.habits.domain

import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.api.HabitRequest
import os.abuyahya.habit.errors.ValidationException
import os.abuyahya.habit.groups.domain.GroupRepository
import os.abuyahya.habit.validation.HabitRules
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID

/** A habit and how it's going today. */
data class HabitWithProgress(val habit: Habit, val progress: HabitProgress)

/** The result of a check-in: [created] is false when today was already checked in. */
data class CheckInResult(val created: Boolean, val habit: HabitWithProgress)

/**
 * @param clock the current time. Tests pass a fixed clock, so they can test midnight, time zones and missed days.
 *
 * Methods that depend on "today" take the user's [ZoneId]: 23:30 in Amman and 23:30 in New York are different dates in UTC.
 */
class HabitService(
    private val habits: HabitRepository,
    private val checkins: CheckinRepository,
    private val groups: GroupRepository,
    private val clock: Clock,
) {
    /** The user's calendar date right now, in their time zone. */
    fun today(zone: ZoneId): LocalDate = LocalDate.now(clock.withZone(zone))

    suspend fun list(userId: UUID, zone: ZoneId): List<HabitWithProgress> {
        val list = habits.listFor(userId)
        val dates = checkins.datesFor(list.map { it.id })
        val today = today(zone)
        return list.map { HabitWithProgress(it, Streaks.progress(dates[it.id].orEmpty(), today)) }
    }

    suspend fun get(userId: UUID, habitId: UUID, zone: ZoneId): HabitWithProgress =
        withProgress(findOwned(userId, habitId), zone)

    suspend fun create(userId: UUID, input: HabitRequest): HabitWithProgress =
        // A new habit has no check-ins yet.
        HabitWithProgress(habits.create(userId, input.toDraft(userId)), HabitProgress.None)

    suspend fun update(userId: UUID, habitId: UUID, input: HabitRequest, zone: ZoneId): HabitWithProgress {
        val habit = habits.update(userId, habitId, input.toDraft(userId)) ?: throw HabitNotFoundException()
        return withProgress(habit, zone)
    }

    suspend fun delete(userId: UUID, habitId: UUID) {
        if (!habits.delete(userId, habitId)) throw HabitNotFoundException()
    }

    /** Checks in for the user's today. Doing it twice is safe: the second time changes nothing (idempotent). */
    suspend fun checkIn(userId: UUID, habitId: UUID, zone: ZoneId): CheckInResult {
        val habit = findOwned(userId, habitId)
        val created = checkins.add(habit.id, today(zone))
        return CheckInResult(created, withProgress(habit, zone))
    }

    /** Removes today's check-in, if there is one. Also safe to repeat. */
    suspend fun undoCheckIn(userId: UUID, habitId: UUID, zone: ZoneId): HabitWithProgress {
        val habit = findOwned(userId, habitId)
        checkins.remove(habit.id, today(zone))
        return withProgress(habit, zone)
    }

    /** The authorization rule: only the owner's habit is found. */
    private suspend fun findOwned(userId: UUID, habitId: UUID): Habit =
        habits.find(userId, habitId) ?: throw HabitNotFoundException()

    private suspend fun withProgress(habit: Habit, zone: ZoneId): HabitWithProgress {
        val dates = checkins.datesFor(listOf(habit.id))[habit.id].orEmpty()
        return HabitWithProgress(habit, Streaks.progress(dates, today(zone)))
    }

    /**
     * Checks the shared rules, then turns the request into clean domain values.
     * Sharing with a group needs a second authorization check: the habit is yours (checked by the repository),
     * AND you are a member of that group (checked here).
     */
    private suspend fun HabitRequest.toDraft(userId: UUID): HabitDraft {
        val errors = HabitRules.validate(this).toMutableList()
        val group = groupId?.let { runCatching { UUID.fromString(it) }.getOrNull() }
        if (groupId != null && (group == null || !groups.isMember(group, userId))) {
            errors += FieldError("groupId", ErrorCodes.GROUP_NOT_FOUND)
        }
        if (errors.isNotEmpty()) throw ValidationException(errors)
        return HabitDraft(
            name = name.trim(),
            emoji = emoji.trim(),
            color = color,
            reminderTime = reminderTime?.let(LocalTime::parse),
            groupId = group,
        )
    }
}
