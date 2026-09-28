package os.abuyahya.habit.feature.auth.presentation.signup

import os.abuyahya.habit.feature.auth.presentation.AuthMessage
import os.abuyahya.habit.feature.auth.presentation.FieldProblem

data class SignUpState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val nameProblem: FieldProblem? = null,
    val emailProblem: FieldProblem? = null,
    val passwordProblem: FieldProblem? = null,
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
) {
    val passwordStrength: PasswordStrength? get() = PasswordStrength.of(password)
}

sealed interface SignUpIntent {
    data class NameChanged(val value: String) : SignUpIntent
    data class EmailChanged(val value: String) : SignUpIntent
    data class PasswordChanged(val value: String) : SignUpIntent
    data object TogglePasswordVisibility : SignUpIntent
    data object Submit : SignUpIntent
}

sealed interface SignUpEffect {
    data class ShowMessage(val message: AuthMessage) : SignUpEffect
}

/** The meter under the password field. Only a hint: the real rule is `UserRules` (8+ characters with a number). */
enum class PasswordStrength(val bars: Int) {
    Weak(1), Okay(2), Strong(4);

    companion object {
        /** Same scoring as the prototype. Null when the field is empty (no meter). */
        fun of(password: String): PasswordStrength? {
            if (password.isEmpty()) return null
            val hasDigit = password.any { it.isDigit() }
            if (password.length < 8 || !hasDigit) return Weak
            var score = 2 // 8+ characters and a digit
            if (password.any { it.isUpperCase() || !it.isLetterOrDigit() }) score++
            if (password.length >= 12) score++
            return if (score >= 3) Strong else Okay
        }
    }
}
