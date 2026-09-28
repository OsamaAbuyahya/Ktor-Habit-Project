package os.abuyahya.habit.feature.auth.domain

import kotlinx.coroutines.flow.StateFlow
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.api.UserDto

sealed interface SessionState {
    /** Reading the saved session at app start. */
    data object Restoring : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val user: UserDto) : SessionState
}

sealed interface AuthResult {
    data class Success(val user: UserDto) : AuthResult
    data class Failure(val error: AuthError) : AuthResult
}

sealed interface AuthError {
    /** The server rejected some fields. Codes are from `ErrorCodes`. */
    data class Validation(val fields: List<FieldError>) : AuthError
    data object EmailTaken : AuthError
    data object InvalidCredentials : AuthError
    data object Network : AuthError
    data object Unknown : AuthError
}

interface AuthRepository {
    val session: StateFlow<SessionState>

    /** Loads the saved session, then checks it with the server in the background. */
    suspend fun restoreSession()
    suspend fun register(name: String, email: String, password: String): AuthResult
    suspend fun login(email: String, password: String): AuthResult
    fun logout()
}
