package os.abuyahya.habit.feature.auth.domain.usecase

import kotlinx.coroutines.flow.StateFlow
import os.abuyahya.habit.feature.auth.domain.AuthRepository
import os.abuyahya.habit.feature.auth.domain.SessionState

/** Who is logged in, as it changes (login, logout, expired token). */
class ObserveSessionUseCase(private val repository: AuthRepository) {
    operator fun invoke(): StateFlow<SessionState> = repository.session
}

/** At app start: loads the saved session, then checks it with the server. */
class RestoreSessionUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.restoreSession()
}

class LogoutUseCase(private val repository: AuthRepository) {
    operator fun invoke() = repository.logout()
}
