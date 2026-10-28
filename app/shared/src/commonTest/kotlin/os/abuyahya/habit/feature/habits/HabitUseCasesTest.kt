package os.abuyahya.habit.feature.habits

import os.abuyahya.habit.feature.groups.FakeGroupRepository
import kotlinx.coroutines.test.runTest
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.api.UserDto
import os.abuyahya.habit.feature.auth.FakeAuthRepository
import os.abuyahya.habit.feature.auth.domain.SessionState
import os.abuyahya.habit.feature.auth.domain.usecase.LogoutUseCase
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.feature.habits.domain.HabitError
import os.abuyahya.habit.feature.habits.domain.HabitInput
import os.abuyahya.habit.feature.habits.domain.HabitResult
import os.abuyahya.habit.feature.habits.domain.usecase.RefreshHabitsUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.SaveHabitUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.ToggleCheckInUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class HabitUseCasesTest {

    private val auth = FakeAuthRepository().apply { session.value = SessionState.LoggedIn(UserDto("u1", "Layla", "l@x.com")) }
    private val habits = FakeHabitRepository(initial = emptyList())
    private val logout = LogoutUseCase(auth, habits, FakeGroupRepository())

    @Test
    fun saveRejectsInvalidInputWithoutCallingTheServer() = runTest {
        val result = SaveHabitUseCase(habits, logout)(id = null, HabitInput(name = "  ", emoji = "📖", color = 9, reminderTime = "7am"))

        val error = assertIs<HabitError.Validation>(assertIs<HabitResult.Failure>(result).error)
        assertEquals(
            setOf(
                FieldError("name", ErrorCodes.NAME_EMPTY),
                FieldError("color", ErrorCodes.COLOR_INVALID),
                FieldError("reminderTime", ErrorCodes.REMINDER_TIME_INVALID),
            ),
            error.fields.toSet(),
        )
        assertTrue(habits.calls.isEmpty())
    }

    @Test
    fun saveWithoutIdCreatesAndTrimsTheName() = runTest {
        SaveHabitUseCase(habits, logout)(id = null, HabitInput("  Read  ", "📖", 2, null))
        assertEquals(listOf("create:Read"), habits.calls)
    }

    @Test
    fun saveWithIdUpdates() = runTest {
        SaveHabitUseCase(habits, logout)(id = "h1", HabitInput("Read", "📖", 2, "21:00"))
        assertEquals(listOf("update:h1"), habits.calls)
    }

    @Test
    fun toggleChecksInOrUndoesDependingOnToday() = runTest {
        val notDone = Habit("h1", "Read", "📖", 2, null, doneToday = false)
        habits.server += notDone
        val toggle = ToggleCheckInUseCase(habits, logout)

        toggle(notDone)
        toggle(notDone.copy(doneToday = true))

        assertEquals(listOf("checkIn:h1", "undo:h1"), habits.calls)
    }

    @Test
    fun expiredLoginLogsOut() = runTest {
        habits.failWith = HabitError.Unauthorized

        RefreshHabitsUseCase(habits, logout)()

        assertEquals(SessionState.LoggedOut, auth.session.value)
    }

    @Test
    fun otherErrorsKeepTheUserLoggedIn() = runTest {
        habits.failWith = HabitError.Network

        RefreshHabitsUseCase(habits, logout)()

        assertIs<SessionState.LoggedIn>(auth.session.value)
    }
}
