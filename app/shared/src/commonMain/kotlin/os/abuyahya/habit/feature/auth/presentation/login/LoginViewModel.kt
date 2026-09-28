package os.abuyahya.habit.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import os.abuyahya.habit.feature.auth.domain.AuthError
import os.abuyahya.habit.feature.auth.domain.AuthResult
import os.abuyahya.habit.feature.auth.domain.usecase.LoginUseCase
import os.abuyahya.habit.feature.auth.presentation.AuthMessage
import os.abuyahya.habit.feature.auth.presentation.FieldProblem
import os.abuyahya.habit.feature.auth.presentation.toProblems

class LoginViewModel(private val login: LoginUseCase) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val _effects = Channel<LoginEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.EmailChanged -> _state.update { it.copy(email = intent.value, emailProblem = null) }
            is LoginIntent.PasswordChanged -> _state.update { it.copy(password = intent.value, passwordProblem = null) }
            LoginIntent.TogglePasswordVisibility -> _state.update { it.copy(passwordVisible = !it.passwordVisible) }
            LoginIntent.ForgotPassword -> viewModelScope.launch { _effects.send(LoginEffect.ShowMessage(AuthMessage.ForgotPasswordSoon)) }
            LoginIntent.Submit -> submit()
        }
    }

    private fun submit() {
        val current = _state.value
        if (current.isLoading) return

        _state.update { it.copy(isLoading = true, isOffline = false) }
        viewModelScope.launch {
            val result = login(current.email, current.password)
            _state.update { it.copy(isLoading = false) }
            if (result is AuthResult.Failure) {
                when (val error = result.error) {
                    is AuthError.Validation -> {
                        val problems = error.fields.toProblems()
                        _state.update { it.copy(emailProblem = problems["email"], passwordProblem = problems["password"]) }
                    }
                    // The server doesn't say if the email or the password was wrong (on purpose), so we show it on the password.
                    AuthError.InvalidCredentials -> _state.update { it.copy(passwordProblem = FieldProblem.PasswordWrong) }
                    AuthError.Network -> _state.update { it.copy(isOffline = true) }
                    AuthError.EmailTaken, AuthError.Unknown -> _effects.send(LoginEffect.ShowMessage(AuthMessage.Generic))
                }
            }
        }
    }
}
