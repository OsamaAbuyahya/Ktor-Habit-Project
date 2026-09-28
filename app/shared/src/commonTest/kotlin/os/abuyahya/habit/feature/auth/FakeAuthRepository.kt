package os.abuyahya.habit.feature.auth

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import os.abuyahya.habit.api.UserDto
import os.abuyahya.habit.feature.auth.domain.AuthRepository
import os.abuyahya.habit.feature.auth.domain.AuthResult
import os.abuyahya.habit.feature.auth.domain.SessionState

/** Answers with [nextResult]. Set [gate] to hold the answer until the test completes it (to see loading states). */
class FakeAuthRepository : AuthRepository {
    override val session = MutableStateFlow<SessionState>(SessionState.LoggedOut)
    var nextResult: AuthResult = AuthResult.Success(UserDto("u1", "Layla", "layla@example.com"))
    var gate: CompletableDeferred<Unit>? = null
    val calls = mutableListOf<String>()

    override suspend fun restoreSession() = Unit

    override suspend fun register(name: String, email: String, password: String): AuthResult {
        calls += "register:$name:$email"
        gate?.await()
        return nextResult
    }

    override suspend fun login(email: String, password: String): AuthResult {
        calls += "login:$email"
        gate?.await()
        return nextResult
    }

    override fun logout() {
        session.value = SessionState.LoggedOut
    }
}
