package os.abuyahya.habit.feature.auth.presentation.login

import os.abuyahya.habit.feature.auth.presentation.AuthMessage
import os.abuyahya.habit.feature.auth.presentation.FieldProblem

data class LoginState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val emailProblem: FieldProblem? = null,
    val passwordProblem: FieldProblem? = null,
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
)

sealed interface LoginIntent {
    data class EmailChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object TogglePasswordVisibility : LoginIntent
    data object ForgotPassword : LoginIntent
    data object Submit : LoginIntent
}

sealed interface LoginEffect {
    data class ShowMessage(val message: AuthMessage) : LoginEffect
}
