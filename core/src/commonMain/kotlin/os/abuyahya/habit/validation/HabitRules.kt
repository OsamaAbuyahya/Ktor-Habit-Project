package os.abuyahya.habit.validation

import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.api.HabitRequest

/** Habit rules shared by the app (instant feedback) and the server (the real guard). */
object HabitRules {
    const val NAME_MAX_LENGTH = 50
    /** The design has 6 habit colors. */
    const val COLOR_COUNT = 6
    /** One emoji can be several characters (skin tones, flags, ✍️), so allow a few. */
    const val EMOJI_MAX_LENGTH = 16

    private val timePattern = Regex("^([01][0-9]|2[0-3]):[0-5][0-9]$")

    fun isValidReminderTime(time: String): Boolean = timePattern.matches(time)

    fun validate(request: HabitRequest): List<FieldError> = buildList {
        val name = request.name.trim()
        when {
            name.isEmpty() -> add(FieldError("name", ErrorCodes.NAME_EMPTY))
            name.length > NAME_MAX_LENGTH -> add(FieldError("name", ErrorCodes.NAME_TOO_LONG))
        }
        val emoji = request.emoji.trim()
        if (emoji.isEmpty() || emoji.length > EMOJI_MAX_LENGTH || emoji.any { it.isLetterOrDigit() }) {
            add(FieldError("emoji", ErrorCodes.EMOJI_INVALID))
        }
        if (request.color !in 0 until COLOR_COUNT) {
            add(FieldError("color", ErrorCodes.COLOR_INVALID))
        }
        request.reminderTime?.let {
            if (!isValidReminderTime(it)) add(FieldError("reminderTime", ErrorCodes.REMINDER_TIME_INVALID))
        }
    }
}
