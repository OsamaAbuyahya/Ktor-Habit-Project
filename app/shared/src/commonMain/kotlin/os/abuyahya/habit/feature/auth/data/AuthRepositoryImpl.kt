package os.abuyahya.habit.feature.auth.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import os.abuyahya.habit.api.AuthResponse
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.LoginRequest
import os.abuyahya.habit.api.RegisterRequest
import os.abuyahya.habit.data.network.ApiResult
import os.abuyahya.habit.data.session.SessionStore
import os.abuyahya.habit.feature.auth.domain.AuthError
import os.abuyahya.habit.feature.auth.domain.AuthRepository
import os.abuyahya.habit.feature.auth.domain.AuthResult
import os.abuyahya.habit.feature.auth.domain.SessionState

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val store: SessionStore,
) : AuthRepository {

    private val _session = MutableStateFlow<SessionState>(SessionState.Restoring)
    override val session: StateFlow<SessionState> = _session.asStateFlow()

    override suspend fun restoreSession() {
        val user = store.savedUser()
        if (store.token == null || user == null) {
            store.clear()
            _session.value = SessionState.LoggedOut
            return
        }
        // Show the app right away with the saved user; it works offline too.
        _session.value = SessionState.LoggedIn(user)

        // Then ask the server if the token is still good.
        when (val result = api.me()) {
            is ApiResult.Success -> {
                store.updateUser(result.value)
                _session.value = SessionState.LoggedIn(result.value)
            }
            // Expired token, or the account was deleted: log out.
            is ApiResult.HttpError -> if (result.status == 401) logout()
            // Offline: keep the saved session and try again next launch.
            is ApiResult.NetworkError -> Unit
        }
    }

    override suspend fun register(name: String, email: String, password: String): AuthResult =
        handle(api.register(RegisterRequest(name, email, password)))

    override suspend fun login(email: String, password: String): AuthResult =
        handle(api.login(LoginRequest(email, password)))

    override fun logout() {
        store.clear()
        _session.value = SessionState.LoggedOut
    }

    private fun handle(result: ApiResult<AuthResponse>): AuthResult = when (result) {
        is ApiResult.Success -> {
            store.save(result.value.token, result.value.user)
            _session.value = SessionState.LoggedIn(result.value.user)
            AuthResult.Success(result.value.user)
        }
        is ApiResult.HttpError -> AuthResult.Failure(
            when (result.error?.code) {
                ErrorCodes.VALIDATION_FAILED -> AuthError.Validation(result.error.fields)
                ErrorCodes.EMAIL_TAKEN -> AuthError.EmailTaken
                ErrorCodes.INVALID_CREDENTIALS -> AuthError.InvalidCredentials
                else -> AuthError.Unknown
            }
        )
        is ApiResult.NetworkError -> AuthResult.Failure(AuthError.Network)
    }
}
