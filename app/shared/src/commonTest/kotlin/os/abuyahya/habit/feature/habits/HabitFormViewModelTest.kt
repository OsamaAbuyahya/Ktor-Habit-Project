package os.abuyahya.habit.feature.habits

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import os.abuyahya.habit.feature.auth.FakeAuthRepository
import os.abuyahya.habit.feature.auth.domain.usecase.LogoutUseCase
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.feature.habits.domain.HabitError
import os.abuyahya.habit.feature.habits.domain.usecase.DeleteHabitUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.GetHabitUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.ObserveHabitsUseCase
import os.abuyahya.habit.feature.habits.domain.usecase.SaveHabitUseCase
import os.abuyahya.habit.feature.habits.presentation.form.HabitFormEffect
import os.abuyahya.habit.feature.habits.presentation.form.HabitFormIntent
import os.abuyahya.habit.feature.habits.presentation.form.HabitFormViewModel
import os.abuyahya.habit.feature.habits.presentation.form.HabitNameProblem
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HabitFormViewModelTest {

    private val read = Habit("h1", "Read 10 pages", "📖", 2, "21:00")
    private val habits = FakeHabitRepository(initial = listOf(read))

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(habitId: String? = null): HabitFormViewModel {
        val logout = LogoutUseCase(FakeAuthRepository(), habits)
        return HabitFormViewModel(
            habitId,
            ObserveHabitsUseCase(habits),
            GetHabitUseCase(habits, logout),
            SaveHabitUseCase(habits, logout),
            DeleteHabitUseCase(habits, logout),
        )
    }

    @Test
    fun newHabitStartsWithDesignDefaults() {
        val state = viewModel().state.value
        assertFalse(state.isEdit)
        assertEquals("📖", state.emoji)
        assertEquals(2, state.color)
        assertTrue(state.reminderOn)
        assertEquals("08:00", state.reminderTime)
    }

    @Test
    fun editFillsFromTheListWithoutAServerCall() {
        val state = viewModel("h1").state.value
        assertEquals("Read 10 pages", state.name)
        assertEquals("21:00", state.reminderTime)
        assertTrue(habits.calls.none { it.startsWith("get") })
    }

    @Test
    fun editLoadsFromServerWhenNotInTheList() {
        habits.habits.value = null
        val state = viewModel("h1").state.value
        assertEquals("Read 10 pages", state.name)
        assertEquals(listOf("get:h1"), habits.calls)
    }

    @Test
    fun editingAHabitThatIsGoneClosesTheForm() = runTest {
        habits.habits.value = null
        habits.server.clear()
        assertEquals(HabitFormEffect.Gone, viewModel("h1").effects.first())
    }

    @Test
    fun emptyNameShowsErrorOnSave() = runTest {
        val vm = viewModel()
        vm.onIntent(HabitFormIntent.Save)
        assertEquals(HabitNameProblem.Required, vm.state.value.nameProblem)
        assertTrue(habits.calls.isEmpty())
    }

    @Test
    fun tooLongNameShowsErrorWhileTyping() {
        val vm = viewModel()
        vm.onIntent(HabitFormIntent.NameChanged("a".repeat(51)))
        assertEquals(HabitNameProblem.TooLong, vm.state.value.nameProblem)
        vm.onIntent(HabitFormIntent.NameChanged("a".repeat(50)))
        assertNull(vm.state.value.nameProblem)
    }

    @Test
    fun saveCreatesWithTheChosenFields() = runTest {
        val vm = viewModel()
        vm.onIntent(HabitFormIntent.NameChanged("Morning run"))
        vm.onIntent(HabitFormIntent.EmojiPicked("🏃"))
        vm.onIntent(HabitFormIntent.ColorPicked(0))
        vm.onIntent(HabitFormIntent.ReminderTimePicked("06:30"))

        vm.onIntent(HabitFormIntent.Save)

        assertEquals(HabitFormEffect.Saved, vm.effects.first())
        val created = habits.server.last()
        assertEquals(Habit(created.id, "Morning run", "🏃", 0, "06:30"), created)
    }

    @Test
    fun reminderOffSavesNoTime() = runTest {
        val vm = viewModel("h1")
        vm.onIntent(HabitFormIntent.ReminderToggled)
        vm.onIntent(HabitFormIntent.Save)

        assertEquals(HabitFormEffect.Saved, vm.effects.first())
        assertNull(habits.server.single { it.id == "h1" }.reminderTime)
    }

    @Test
    fun offlineSaveShowsBannerAndKeepsTheForm() {
        habits.failWith = HabitError.Network
        val vm = viewModel()
        vm.onIntent(HabitFormIntent.NameChanged("Read"))

        vm.onIntent(HabitFormIntent.Save)

        assertTrue(vm.state.value.isOffline)
        assertEquals("Read", vm.state.value.name)
    }

    @Test
    fun deleteAsksFirstThenDeletes() = runTest {
        val vm = viewModel("h1")

        vm.onIntent(HabitFormIntent.DeleteClicked)
        assertTrue(vm.state.value.showDeleteDialog)
        assertTrue(habits.calls.none { it.startsWith("delete") })

        vm.onIntent(HabitFormIntent.DeleteConfirmed)

        assertEquals(HabitFormEffect.Deleted, vm.effects.first())
        assertTrue(habits.server.none { it.id == "h1" })
    }

    @Test
    fun cancelDeleteKeepsTheHabit() {
        val vm = viewModel("h1")
        vm.onIntent(HabitFormIntent.DeleteClicked)
        vm.onIntent(HabitFormIntent.DeleteDismissed)
        assertFalse(vm.state.value.showDeleteDialog)
        assertEquals(1, habits.server.size)
    }
}
