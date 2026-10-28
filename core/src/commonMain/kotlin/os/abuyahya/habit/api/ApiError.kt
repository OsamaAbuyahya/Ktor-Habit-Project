package os.abuyahya.habit.api

import kotlinx.serialization.Serializable

/**
 * The body of every error response.
 *
 * The app shows a translated message based on [code]; [message] is English text for logs and debugging.
 * Codes are plain strings, not an enum, so an older app version doesn't crash on a code it doesn't know yet.
 */
@Serializable
data class ApiError(
    val code: String,
    val message: String,
    val fields: List<FieldError> = emptyList(),
)

/** A validation problem with one input field, for example `FieldError("email", ErrorCodes.EMAIL_INVALID)`. */
@Serializable
data class FieldError(
    val field: String,
    val code: String,
)

object ErrorCodes {
    // General
    const val VALIDATION_FAILED = "VALIDATION_FAILED"
    const val INVALID_BODY = "INVALID_BODY"
    const val UNAUTHORIZED = "UNAUTHORIZED"
    const val NOT_FOUND = "NOT_FOUND"
    const val INTERNAL = "INTERNAL"

    // Auth
    const val EMAIL_TAKEN = "EMAIL_TAKEN"
    const val INVALID_CREDENTIALS = "INVALID_CREDENTIALS"

    // Habits
    const val HABIT_NOT_FOUND = "HABIT_NOT_FOUND"

    // Groups
    const val GROUP_NOT_FOUND = "GROUP_NOT_FOUND"
    const val INVITE_CODE_INVALID = "INVITE_CODE_INVALID"
    const val GROUP_FULL = "GROUP_FULL"

    // Field validation
    const val NAME_EMPTY = "NAME_EMPTY"
    const val NAME_TOO_LONG = "NAME_TOO_LONG"
    const val EMAIL_INVALID = "EMAIL_INVALID"
    const val PASSWORD_EMPTY = "PASSWORD_EMPTY"
    const val PASSWORD_TOO_SHORT = "PASSWORD_TOO_SHORT"
    const val PASSWORD_TOO_LONG = "PASSWORD_TOO_LONG"
    const val PASSWORD_NEEDS_NUMBER = "PASSWORD_NEEDS_NUMBER"
    const val EMOJI_INVALID = "EMOJI_INVALID"
    const val COLOR_INVALID = "COLOR_INVALID"
    const val REMINDER_TIME_INVALID = "REMINDER_TIME_INVALID"

    // Query parameters
    const val DATE_INVALID = "DATE_INVALID"
    const val LIMIT_INVALID = "LIMIT_INVALID"
}
