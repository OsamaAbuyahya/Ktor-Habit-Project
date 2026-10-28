package os.abuyahya.habit.feature.profile

import os.abuyahya.habit.feature.groups.FakeGroupRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import os.abuyahya.habit.api.UserDto
import os.abuyahya.habit.data.storage.InMemoryKeyValueStore
import os.abuyahya.habit.feature.auth.FakeAuthRepository
import os.abuyahya.habit.feature.auth.domain.SessionState
import os.abuyahya.habit.feature.auth.domain.usecase.LogoutUseCase
import os.abuyahya.habit.feature.auth.domain.usecase.ObserveSessionUseCase
import os.abuyahya.habit.feature.habits.FakeHabitRepository
import os.abuyahya.habit.feature.profile.presentation.ProfileIntent
import os.abuyahya.habit.feature.profile.presentation.ProfileViewModel
import os.abuyahya.habit.feature.settings.data.LanguageRepositoryImpl
import os.abuyahya.habit.feature.settings.domain.usecase.ObserveLanguageUseCase
import os.abuyahya.habit.feature.settings.domain.usecase.SetLanguageUseCase
import os.abuyahya.habit.ui.i18n.Language
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val auth = FakeAuthRepository().apply {
        session.value = SessionState.LoggedIn(UserDto("u1", "Layla Hassan", "layla@example.com"))
    }
    private val habits = FakeHabitRepository(initial = emptyList())
    private val language = LanguageRepositoryImpl(InMemoryKeyValueStore(), "en")

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = ProfileViewModel(
        ObserveSessionUseCase(auth),
        ObserveLanguageUseCase(language),
        SetLanguageUseCase(language),
        LogoutUseCase(auth, habits, FakeGroupRepository()),
    )

    @Test
    fun showsTheUserAndLanguage() {
        val state = viewModel().state.value
        assertEquals("Layla Hassan", state.name)
        assertEquals("layla@example.com", state.email)
        assertEquals(Language.EN, state.language)
    }

    @Test
    fun pickingArabicSwitchesTheApp() {
        val vm = viewModel()
        vm.onIntent(ProfileIntent.LanguagePicked(Language.AR))
        assertEquals(Language.AR, language.language.value)
        assertEquals(Language.AR, vm.state.value.language)
    }

    @Test
    fun logoutEndsTheSessionAndForgetsHabits() {
        viewModel().onIntent(ProfileIntent.Logout)
        assertEquals(SessionState.LoggedOut, auth.session.value)
        assertNull(habits.habits.value)
    }
}
