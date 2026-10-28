package os.abuyahya.habit.feature.habits

import os.abuyahya.habit.feature.groups.FakeGroupRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import os.abuyahya.habit.feature.auth.FakeAuthRepository
import os.abuyahya.habit.feature.auth.domain.usecase.LogoutUseCase
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.feature.habits.domain.HabitError
import os.abuyahya.habit.feature.habits.domain.usecase.ObserveHabitsUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.RefreshHabitsUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.ToggleCheckInUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.UndoCheckInUseCase
import os.abuyahya.habit.feature.habits.presentation.today.TodayEffect
import kotlinx.coroutines.flow.first
import os.abuyahya.habit.feature.habits.presentation.today.TodayIntent
import os.abuyahya.habit.feature.habits.presentation.today.TodayViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {

    private val read = Habit("h1", "Read", "📖", 2, "21:00")
    private val habits = FakeHabitRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(): TodayViewModel {
        val logout = LogoutUseCase(FakeAuthRepository(), habits, FakeGroupRepository())
        return TodayViewModel(
            ObserveHabitsUseCase(habits),
            RefreshHabitsUseCase(habits, logout),
            ToggleCheckInUseCase(habits, logout),
            UndoCheckInUseCase(habits, logout),
        )
    }

    @Test
    fun showsSkeletonWhileTheFirstLoadRuns() = runTest {
        habits.gate = CompletableDeferred()
        val vm = viewModel()

        assertTrue(vm.state.value.showSkeleton)

        habits.gate!!.complete(Unit)
        assertFalse(vm.state.value.showSkeleton)
    }

    @Test
    fun showsTheLoadedHabits() = runTest {
        habits.server += read
        val vm = viewModel()
        assertEquals(listOf(read), vm.state.value.habits)
        assertFalse(vm.state.value.showEmpty)
    }

    @Test
    fun showsEmptyStateForNoHabits() = runTest {
        assertTrue(viewModel().state.value.showEmpty)
    }

    @Test
    fun failedFirstLoadShowsErrorAndRetryRecovers() = runTest {
        habits.failWith = HabitError.Network
        val vm = viewModel()
        assertTrue(vm.state.value.showError)

        habits.failWith = null
        habits.server += read
        vm.onIntent(TodayIntent.Retry)

        assertFalse(vm.state.value.showError)
        assertEquals(listOf(read), vm.state.value.habits)
    }

    @Test
    fun failedRefreshKeepsTheListWeHave() = runTest {
        habits.habits.value = listOf(read)
        habits.failWith = HabitError.Network

        val vm = viewModel()

        assertEquals(listOf(read), vm.state.value.habits)
        assertFalse(vm.state.value.showError)
    }

    // Check-ins

    @Test
    fun checkInShowsSpinnerThenDone() = runTest {
        habits.server += read
        val vm = viewModel()
        habits.gate = CompletableDeferred()

        vm.onIntent(TodayIntent.ToggleCheckIn("h1"))
        assertEquals(setOf("h1"), vm.state.value.pendingIds)

        habits.gate!!.complete(Unit)
        assertEquals(emptySet(), vm.state.value.pendingIds)
        assertTrue(vm.state.value.habits!!.single().doneToday)
    }

    @Test
    fun newCheckInCelebratesWithTheStreak() = runTest {
        habits.server += read.copy(currentStreak = 5)
        val vm = viewModel()

        vm.onIntent(TodayIntent.ToggleCheckIn("h1"))

        assertEquals(TodayEffect.CheckedIn("h1", streak = 6), vm.effects.first())
    }

    @Test
    fun tappingADoneHabitUndoesQuietly() = runTest {
        habits.server += read.copy(doneToday = true, currentStreak = 3)
        val vm = viewModel()

        vm.onIntent(TodayIntent.ToggleCheckIn("h1"))

        assertFalse(vm.state.value.habits!!.single().doneToday)
        assertEquals(listOf("refresh", "undo:h1"), habits.calls)
    }

    @Test
    fun extraTapsWhileSendingAreIgnored() = runTest {
        habits.server += read
        val vm = viewModel()
        habits.gate = CompletableDeferred()

        repeat(3) { vm.onIntent(TodayIntent.ToggleCheckIn("h1")) }
        habits.gate!!.complete(Unit)

        assertEquals(1, habits.calls.count { it == "checkIn:h1" })
    }

    @Test
    fun snackbarUndoRemovesTheCheckIn() = runTest {
        habits.server += read
        val vm = viewModel()
        vm.onIntent(TodayIntent.ToggleCheckIn("h1"))

        vm.onIntent(TodayIntent.UndoCheckIn("h1"))

        assertFalse(vm.state.value.habits!!.single().doneToday)
    }

    @Test
    fun offlineCheckInShowsMessageAndStaysNotDone() = runTest {
        habits.server += read
        val vm = viewModel()
        habits.failWith = HabitError.Network

        vm.onIntent(TodayIntent.ToggleCheckIn("h1"))

        assertEquals(TodayEffect.ShowOffline, vm.effects.first())
        assertFalse(vm.state.value.habits!!.single().doneToday)
        assertEquals(emptySet(), vm.state.value.pendingIds)
    }

    @Test
    fun summaryCountsDoneHabits() = runTest {
        habits.server += listOf(read.copy(doneToday = true), read.copy(id = "h2"), read.copy(id = "h3"))
        val state = viewModel().state.value
        assertEquals(1, state.doneCount)
        assertEquals(3, state.total)
        assertTrue(state.showSummary)
        assertFalse(state.allDone)
    }

    @Test
    fun allDoneReplacesTheSummary() = runTest {
        habits.server += listOf(read.copy(doneToday = true), read.copy(id = "h2", doneToday = true))
        val state = viewModel().state.value
        assertTrue(state.allDone)
        assertFalse(state.showSummary)
    }
}
