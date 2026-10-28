package os.abuyahya.habit.feature.auth.domain.usecase

import kotlinx.coroutines.flow.StateFlow
import os.abuyahya.habit.feature.auth.domain.AuthRepository
import os.abuyahya.habit.feature.auth.domain.SessionState
import os.abuyahya.habit.feature.groups.domain.GroupRepository
import os.abuyahya.habit.feature.habits.domain.HabitRepository

/** Who is logged in, as it changes (login, logout, expired token). */
class ObserveSessionUseCase(private val repository: AuthRepository) {
    operator fun invoke(): StateFlow<SessionState> = repository.session
}

/** At app start: loads the saved session, then checks it with the server. */
class RestoreSessionUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.restoreSession()
}

/** Ends the session and forgets the user's data on this phone. */
class LogoutUseCase(
    private val repository: AuthRepository,
    private val habits: HabitRepository,
    private val groups: GroupRepository,
) {
    operator fun invoke() {
        habits.clear()
        groups.clear()
        repository.logout()
    }
}
