package os.abuyahya.habit.habits.domain

import java.time.LocalDate

/** How a habit is going, as of the user's "today". */
data class HabitProgress(
    val doneToday: Boolean,
    /** Days in a row ending today, or ending yesterday if today isn't done yet (the streak isn't broken until the day ends). */
    val currentStreak: Int,
    /** The longest run of days in a row, ever. */
    val bestStreak: Int,
) {
    companion object {
        val None = HabitProgress(doneToday = false, currentStreak = 0, bestStreak = 0)
    }
}

/** Pure functions: no database, no clock. Everything they need is passed in, so they're easy to test. */
object Streaks {

    fun progress(checkInDates: Collection<LocalDate>, today: LocalDate): HabitProgress {
        val days = checkInDates.toSortedSet()
        val doneToday = today in days

        var current = 0
        var day = if (doneToday) today else today.minusDays(1)
        while (day in days) {
            current++
            day = day.minusDays(1)
        }

        var best = 0
        var run = 0
        var previous: LocalDate? = null
        for (date in days) {
            run = if (previous != null && date == previous.plusDays(1)) run + 1 else 1
            best = maxOf(best, run)
            previous = date
        }

        return HabitProgress(doneToday, current, best)
    }
}
