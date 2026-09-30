package os.abuyahya.habit.validation

import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.api.HabitRequest
import kotlin.test.Test
import kotlin.test.assertEquals

class HabitRulesTest {

    private fun validate(name: String = "Read 10 pages", emoji: String = "📖", color: Int = 2, reminderTime: String? = "21:00") =
        HabitRules.validate(HabitRequest(name, emoji, color, reminderTime))

    @Test
    fun validHabitHasNoErrors() = assertEquals(emptyList(), validate())

    @Test
    fun noReminderIsFine() = assertEquals(emptyList(), validate(reminderTime = null))

    @Test
    fun arabicNameAndComplexEmojiAreFine() = assertEquals(emptyList(), validate(name = "صلاة الفجر في وقتها", emoji = "✍️"))

    @Test
    fun nameRules() {
        assertEquals(listOf(FieldError("name", ErrorCodes.NAME_EMPTY)), validate(name = "  "))
        assertEquals(listOf(FieldError("name", ErrorCodes.NAME_TOO_LONG)), validate(name = "a".repeat(51)))
    }

    @Test
    fun emojiMustBeAnEmoji() {
        listOf("", "abc", "📖1", "🏃".repeat(9)).forEach {
            assertEquals(listOf(FieldError("emoji", ErrorCodes.EMOJI_INVALID)), validate(emoji = it), it)
        }
    }

    @Test
    fun colorMustBeOneOfSix() {
        listOf(-1, 6, 99).forEach {
            assertEquals(listOf(FieldError("color", ErrorCodes.COLOR_INVALID)), validate(color = it), "$it")
        }
    }

    @Test
    fun reminderTimeMustBeHoursAndMinutes() {
        listOf("24:00", "7:30", "07:60", "0730", "morning").forEach {
            assertEquals(listOf(FieldError("reminderTime", ErrorCodes.REMINDER_TIME_INVALID)), validate(reminderTime = it), it)
        }
        listOf("00:00", "04:25", "23:59").forEach { assertEquals(emptyList(), validate(reminderTime = it), it) }
    }
}
