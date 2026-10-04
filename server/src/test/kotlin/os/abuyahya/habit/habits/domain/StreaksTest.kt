package os.abuyahya.habit.habits.domain

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class StreaksTest {

    private val today = LocalDate.of(2026, 10, 3)
    private fun daysAgo(vararg n: Long) = n.map { today.minusDays(it) }
    private fun progress(dates: List<LocalDate>) = Streaks.progress(dates, today)

    @Test
    fun noCheckIns() = assertEquals(HabitProgress(doneToday = false, currentStreak = 0, bestStreak = 0), progress(emptyList()))

    @Test
    fun onlyToday() = assertEquals(HabitProgress(true, 1, 1), progress(daysAgo(0)))

    @Test
    fun threeDaysInARowIncludingToday() = assertEquals(HabitProgress(true, 3, 3), progress(daysAgo(0, 1, 2)))

    @Test
    fun todayNotDoneYetKeepsYesterdaysStreak() {
        // The day isn't over: the streak isn't broken yet, so the user still sees 🔥 2.
        assertEquals(HabitProgress(false, 2, 2), progress(daysAgo(1, 2)))
    }

    @Test
    fun missingYesterdayBreaksTheStreak() {
        assertEquals(HabitProgress(false, 0, 3), progress(daysAgo(2, 3, 4)))
    }

    @Test
    fun aGapStartsANewRun() {
        // Done today and yesterday, missed 2 days ago, then a run of 4 before that.
        assertEquals(HabitProgress(true, 2, 4), progress(daysAgo(0, 1, 3, 4, 5, 6)))
    }

    @Test
    fun orderAndDuplicatesDoNotMatter() {
        assertEquals(HabitProgress(true, 3, 3), progress(daysAgo(2, 0, 1, 0)))
    }

    @Test
    fun streakCrossesMonthAndYearEnds() {
        val newYear = LocalDate.of(2027, 1, 1)
        val dates = listOf(LocalDate.of(2026, 12, 30), LocalDate.of(2026, 12, 31), newYear)
        assertEquals(HabitProgress(true, 3, 3), Streaks.progress(dates, newYear))
    }

    @Test
    fun leapDayCounts() {
        val march1 = LocalDate.of(2028, 3, 1)
        val dates = listOf(LocalDate.of(2028, 2, 28), LocalDate.of(2028, 2, 29), march1)
        assertEquals(3, Streaks.progress(dates, march1).currentStreak)
    }

    @Test
    fun aCheckInDatedTomorrowDoesNotCountAsToday() {
        // Possible after flying west: the check-in was "tomorrow" in the old time zone.
        assertEquals(HabitProgress(false, 0, 1), progress(listOf(today.plusDays(1))))
    }
}
