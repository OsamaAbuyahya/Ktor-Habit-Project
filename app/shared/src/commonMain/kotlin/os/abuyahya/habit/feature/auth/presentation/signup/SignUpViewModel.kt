package os.abuyahya.habit.feature.auth.presentation.signup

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
import os.abuyahya.habit.feature.auth.domain.usecase.RegisterUseCase
import os.abuyahya.habit.feature.auth.presentation.AuthMessage
import os.abuyahya.habit.feature.auth.presentation.FieldProblem
import os.abuyahya.habit.feature.auth.presentation.toProblems

class SignUpViewModel(private val register: RegisterUseCase) : ViewModel() {

    private val _state = MutableStateFlow(SignUpState())
    val state: StateFlow<SignUpState> = _state.asStateFlow()

    private val _effects = Channel<SignUpEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onIntent(intent: SignUpIntent) {
        when (intent) {
            // Typing in a field clears that field's error, like in the design.
            is SignUpIntent.NameChanged -> _state.update { it.copy(name = intent.value, nameProblem = null) }
            is SignUpIntent.EmailChanged -> _state.update { it.copy(email = intent.value, emailProblem = null) }
            is SignUpIntent.PasswordChanged -> _state.update { it.copy(password = intent.value, passwordProblem = null) }
            SignUpIntent.TogglePasswordVisibility -> _state.update { it.copy(passwordVisible = !it.passwordVisible) }
            SignUpIntent.Submit -> submit()
        }
    }

    private fun submit() {
        val current = _state.value
        if (current.isLoading) return

        _state.update { it.copy(isLoading = true, isOffline = false) }
        viewModelScope.launch {
            val result = register(current.name, current.email, current.password)
            _state.update { it.copy(isLoading = false) }
            // On success the session changes and the app switches to the home screen by itself.
            if (result is AuthResult.Failure) handle(result.error)
        }
    }

    private suspend fun handle(error: AuthError) {
        when (error) {
            is AuthError.Validation -> _state.update { it.withProblems(error.fields.toProblems()) }
            AuthError.EmailTaken -> _state.update { it.copy(emailProblem = FieldProblem.EmailTaken) }
            AuthError.Network -> _state.update { it.copy(isOffline = true) }
            AuthError.InvalidCredentials, AuthError.Unknown -> _effects.send(SignUpEffect.ShowMessage(AuthMessage.Generic))
        }
    }

    private fun SignUpState.withProblems(problems: Map<String, FieldProblem>) = copy(
        nameProblem = problems["name"],
        emailProblem = problems["email"],
        passwordProblem = problems["password"],
    )
}
