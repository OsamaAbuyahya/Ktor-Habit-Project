package os.abuyahya.habit.feature.auth

import os.abuyahya.habit.feature.groups.FakeGroupRepository
import kotlinx.coroutines.test.runTest
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.api.UserDto
import os.abuyahya.habit.feature.auth.domain.AuthError
import os.abuyahya.habit.feature.auth.domain.AuthResult
import os.abuyahya.habit.feature.auth.domain.SessionState
import os.abuyahya.habit.feature.auth.domain.usecase.LoginUseCase
import os.abuyahya.habit.feature.auth.domain.usecase.LogoutUseCase
import os.abuyahya.habit.feature.auth.domain.usecase.RegisterUseCase
import os.abuyahya.habit.feature.habits.FakeHabitRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class AuthUseCasesTest {

    private val repository = FakeAuthRepository()

    @Test
    fun registerRejectsInvalidFormWithoutCallingRepository() = runTest {
        val result = RegisterUseCase(repository)(name = "", email = "layla@", password = "short")

        val error = assertIs<AuthError.Validation>(assertIs<AuthResult.Failure>(result).error)
        assertEquals(
            setOf(
                FieldError("name", ErrorCodes.NAME_EMPTY),
                FieldError("email", ErrorCodes.EMAIL_INVALID),
                FieldError("password", ErrorCodes.PASSWORD_TOO_SHORT),
            ),
            error.fields.toSet(),
        )
        assertTrue(repository.calls.isEmpty())
    }

    @Test
    fun registerWithValidFormCallsRepository() = runTest {
        val result = RegisterUseCase(repository)("Layla", "layla@example.com", "sunrise2026")

        assertIs<AuthResult.Success>(result)
        assertEquals(listOf("register:Layla:layla@example.com"), repository.calls)
    }

    @Test
    fun loginRejectsBadEmailAndEmptyPassword() = runTest {
        val result = LoginUseCase(repository)(email = "nope", password = "")

        val error = assertIs<AuthError.Validation>(assertIs<AuthResult.Failure>(result).error)
        assertEquals(
            listOf(FieldError("email", ErrorCodes.EMAIL_INVALID), FieldError("password", ErrorCodes.PASSWORD_EMPTY)),
            error.fields,
        )
        assertTrue(repository.calls.isEmpty())
    }

    @Test
    fun loginDoesNotCheckPasswordRulesLocally() = runTest {
        // Old accounts may have passwords from before a rule changed; only the server decides.
        LoginUseCase(repository)("layla@example.com", "old")
        assertEquals(listOf("login:layla@example.com"), repository.calls)
    }

    @Test
    fun logoutEndsSessionAndForgetsHabits() {
        val habits = FakeHabitRepository(initial = emptyList())
        repository.session.value = SessionState.LoggedIn(UserDto("u1", "Layla", "layla@example.com"))

        LogoutUseCase(repository, habits, FakeGroupRepository())()

        assertEquals(SessionState.LoggedOut, repository.session.value)
        assertEquals(null, habits.habits.value)
    }
}
