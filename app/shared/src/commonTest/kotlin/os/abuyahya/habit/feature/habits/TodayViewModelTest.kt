package os.abuyahya.habit.feature.habits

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

    private fun viewModel() = TodayViewModel(
        ObserveHabitsUseCase(habits),
        RefreshHabitsUseCase(habits, LogoutUseCase(FakeAuthRepository(), habits)),
    )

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
}
