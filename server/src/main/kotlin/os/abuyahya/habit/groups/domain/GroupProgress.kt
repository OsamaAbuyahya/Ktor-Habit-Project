package os.abuyahya.habit.groups.domain

import os.abuyahya.habit.habits.domain.Streaks
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/** The habit a member shares with a group. */
data class SharedHabit(val id: UUID, val emoji: String, val name: String)

/** Everything needed about one member to calculate the group's progress. */
data class MemberActivity(
    val userId: UUID,
    val name: String,
    val timeZone: ZoneId,
    val joinedAt: Instant,
    /** Null if they haven't shared a habit with the group yet. */
    val habit: SharedHabit?,
    /** Their shared habit's check-in dates, in THEIR local calendar. */
    val checkInDates: Set<LocalDate>,
) {
    /** The calendar day they joined, in their own time zone. */
    val joinedOn: LocalDate get() = joinedAt.atZone(timeZone).toLocalDate()
}

data class MemberStatus(val doneToday: Boolean, val currentStreak: Int)

/** One calendar day: how many members checked in, out of the members who were in the group that day. */
data class GroupDay(val date: LocalDate, val doneCount: Int, val memberCount: Int) {
    val everyoneDone: Boolean get() = memberCount > 0 && doneCount == memberCount
}

/** A page of history, newest first, and the cursor for the next (older) page. */
data class GroupHistoryPage(val days: List<GroupDay>, val nextBefore: LocalDate?)

/** Pure functions, like [Streaks]: everything is passed in, so every rule is easy to test. */
object GroupProgress {

    /**
     * A member's status uses THEIR today. At 21:30 UTC it's already tomorrow for Sara in Amman,
     * but still today for Omar in New York.
     */
    fun memberStatus(member: MemberActivity, now: Instant): MemberStatus {
        val theirToday = now.atZone(member.timeZone).toLocalDate()
        val progress = Streaks.progress(member.checkInDates, theirToday)
        return MemberStatus(progress.doneToday, progress.currentStreak)
    }

    /** Only people who were members that day count: a new member doesn't spoil the group's past. */
    fun day(members: List<MemberActivity>, date: LocalDate): GroupDay {
        val inGroup = members.filter { it.joinedOn <= date }
        return GroupDay(date, doneCount = inGroup.count { date in it.checkInDates }, memberCount = inGroup.size)
    }

    /**
     * Days in a row when everyone checked in, counted back from [today].
     * Like a personal streak: if today isn't complete yet, it counts from yesterday (the day isn't over).
     */
    fun streak(members: List<MemberActivity>, today: LocalDate): Int {
        if (members.isEmpty()) return 0
        val firstDay = members.minOf { it.joinedOn }
        var date = if (day(members, today).everyoneDone) today else today.minusDays(1)
        var streak = 0
        while (date >= firstDay && day(members, date).everyoneDone) {
            streak++
            date = date.minusDays(1)
        }
        return streak
    }

    /** The last 7 days, oldest first, ending on [today]. */
    fun week(members: List<MemberActivity>, today: LocalDate): List<GroupDay> =
        (6L downTo 0L).map { day(members, today.minusDays(it)) }

    /**
     * Keyset ("cursor") pagination: the page is the [limit] days before [before], newest first,
     * never going back past [firstDay]. The next page starts before the oldest day of this one.
     */
    fun history(members: List<MemberActivity>, before: LocalDate, limit: Int, firstDay: LocalDate): GroupHistoryPage {
        val days = generateSequence(before.minusDays(1)) { it.minusDays(1) }
            .takeWhile { it >= firstDay }
            .take(limit)
            .map { day(members, it) }
            .toList()
        val oldest = days.lastOrNull()?.date
        val nextBefore = oldest?.takeIf { it > firstDay }
        return GroupHistoryPage(days, nextBefore)
    }
}
