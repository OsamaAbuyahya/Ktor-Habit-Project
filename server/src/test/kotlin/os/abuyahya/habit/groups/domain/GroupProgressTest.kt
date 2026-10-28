package os.abuyahya.habit.groups.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GroupProgressTest {

    private val today = LocalDate.of(2026, 10, 7)
    private val habit = SharedHabit(UUID.randomUUID(), "🏃", "Run")

    /** A member who joined [joinedDaysAgo] days ago (UTC), and checked in on these days ago. */
    private fun member(name: String, joinedDaysAgo: Long, vararg checkedInDaysAgo: Long, zone: ZoneId = ZoneOffset.UTC, hasHabit: Boolean = true) =
        MemberActivity(
            userId = UUID.randomUUID(),
            name = name,
            timeZone = zone,
            joinedAt = today.minusDays(joinedDaysAgo).atTime(9, 0).toInstant(ZoneOffset.UTC),
            habit = habit.takeIf { hasHabit },
            checkInDates = checkedInDaysAgo.map { today.minusDays(it) }.toSet(),
        )

    // Each member's own "today"

    @Test
    fun memberStatusUsesTheirOwnTimeZone() {
        // 21:30 UTC on Oct 7: already Oct 8 in Amman, still Oct 7 in New York.
        val now = Instant.parse("2026-10-07T21:30:00Z")
        val oct8 = LocalDate.of(2026, 10, 8)
        val sara = member("Sara", 10, zone = ZoneId.of("Asia/Amman")).copy(checkInDates = setOf(oct8))
        val omar = member("Omar", 10, 0, zone = ZoneId.of("America/New_York")) // checked in Oct 7

        assertTrue(GroupProgress.memberStatus(sara, now).doneToday) // her today is Oct 8
        assertTrue(GroupProgress.memberStatus(omar, now).doneToday) // his today is Oct 7
    }

    // One day

    @Test
    fun dayCountsOnlyPeopleWhoWereMembersThatDay() {
        val members = listOf(member("Sara", 10, 3), member("Omar", 10, 3), member("New", 1))

        val threeDaysAgo = GroupProgress.day(members, today.minusDays(3))

        // "New" joined after that day, so the day was complete for the 2 members it had.
        assertEquals(GroupDay(today.minusDays(3), doneCount = 2, memberCount = 2), threeDaysAgo)
        assertTrue(threeDaysAgo.everyoneDone)
    }

    @Test
    fun memberWithoutASharedHabitCountsAsNotDone() {
        val members = listOf(member("Sara", 10, 0), member("Omar", 10, hasHabit = false))
        assertEquals(1, GroupProgress.day(members, today).doneCount)
        assertEquals(2, GroupProgress.day(members, today).memberCount)
    }

    // Group streak

    @Test
    fun streakCountsDaysWhenEveryoneCheckedIn() {
        val members = listOf(member("Sara", 10, 0, 1, 2), member("Omar", 10, 0, 1, 2, 4))
        assertEquals(3, GroupProgress.streak(members, today))
    }

    @Test
    fun todayNotCompleteYetKeepsYesterdaysStreak() {
        // Omar hasn't checked in today yet: the streak isn't broken until the day is over.
        val members = listOf(member("Sara", 10, 0, 1, 2), member("Omar", 10, 1, 2))
        assertEquals(2, GroupProgress.streak(members, today))
    }

    @Test
    fun aMissedDayBreaksTheGroupStreak() {
        val members = listOf(member("Sara", 10, 1, 2, 3), member("Omar", 10, 1, 3))
        assertEquals(1, GroupProgress.streak(members, today))
    }

    @Test
    fun aNewMemberDoesNotBreakTheGroupsPast() {
        // The group had a 3-day streak; "New" joined today and checked in.
        val members = listOf(member("Sara", 10, 0, 1, 2), member("Omar", 10, 0, 1, 2), member("New", 0, 0))
        assertEquals(3, GroupProgress.streak(members, today))
    }

    @Test
    fun streakStopsAtTheFirstDay() {
        // Both checked in every day since joining 2 days ago: the streak can't be longer than the group's life.
        val members = listOf(member("Sara", 2, 0, 1, 2), member("Omar", 2, 0, 1, 2))
        assertEquals(3, GroupProgress.streak(members, today))
    }

    @Test
    fun noMembersNoStreak() = assertEquals(0, GroupProgress.streak(emptyList(), today))

    // Week and history

    @Test
    fun weekIsTheLastSevenDaysOldestFirst() {
        val week = GroupProgress.week(listOf(member("Sara", 30, 0)), today)
        assertEquals((6L downTo 0L).map { today.minusDays(it) }, week.map { it.date })
        assertTrue(week.last().everyoneDone)
    }

    @Test
    fun historyPagesWalkBackwardsWithACursor() {
        val members = listOf(member("Sara", 9, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9))
        val firstDay = today.minusDays(9) // 10 days of history in total

        val page1 = GroupProgress.history(members, before = today.plusDays(1), limit = 4, firstDay = firstDay)
        assertEquals((0L..3L).map { today.minusDays(it) }, page1.days.map { it.date })
        assertEquals(today.minusDays(3), page1.nextBefore)

        val page2 = GroupProgress.history(members, before = page1.nextBefore!!, limit = 4, firstDay = firstDay)
        assertEquals((4L..7L).map { today.minusDays(it) }, page2.days.map { it.date })

        val page3 = GroupProgress.history(members, before = page2.nextBefore!!, limit = 4, firstDay = firstDay)
        assertEquals(listOf(today.minusDays(8), today.minusDays(9)), page3.days.map { it.date })
        assertNull(page3.nextBefore) // reached the group's first day: nothing older
    }
}
