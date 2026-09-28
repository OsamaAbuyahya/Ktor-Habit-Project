package os.abuyahya.habit.validation

import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.api.RegisterRequest

/**
 * Sign-up rules shared by the app (to show errors before sending) and the server (to enforce them).
 * The server is the real guard: never trust that the app already checked.
 */
object UserRules {
    const val NAME_MAX_LENGTH = 50
    const val EMAIL_MAX_LENGTH = 254
    const val PASSWORD_MIN_LENGTH = 8
    const val PASSWORD_MAX_LENGTH = 128

    // Simple on purpose: something@something.something. Real proof of an email is a verification link.
    private val emailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    fun isValidEmail(email: String): Boolean {
        val normalized = normalizeEmail(email)
        return normalized.length <= EMAIL_MAX_LENGTH && emailPattern.matches(normalized)
    }

    fun validateRegister(request: RegisterRequest): List<FieldError> = buildList {
        val name = request.name.trim()
        when {
            name.isEmpty() -> add(FieldError("name", ErrorCodes.NAME_EMPTY))
            name.length > NAME_MAX_LENGTH -> add(FieldError("name", ErrorCodes.NAME_TOO_LONG))
        }

        if (!isValidEmail(request.email)) {
            add(FieldError("email", ErrorCodes.EMAIL_INVALID))
        }

        when {
            request.password.length < PASSWORD_MIN_LENGTH -> add(FieldError("password", ErrorCodes.PASSWORD_TOO_SHORT))
            request.password.length > PASSWORD_MAX_LENGTH -> add(FieldError("password", ErrorCodes.PASSWORD_TOO_LONG))
            request.password.none { it.isDigit() } -> add(FieldError("password", ErrorCodes.PASSWORD_NEEDS_NUMBER))
        }
    }
}
