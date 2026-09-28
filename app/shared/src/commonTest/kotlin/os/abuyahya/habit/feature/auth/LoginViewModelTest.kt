package os.abuyahya.habit.feature.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import os.abuyahya.habit.feature.auth.domain.AuthError
import os.abuyahya.habit.feature.auth.domain.AuthResult
import os.abuyahya.habit.feature.auth.domain.usecase.LoginUseCase
import os.abuyahya.habit.feature.auth.presentation.AuthMessage
import os.abuyahya.habit.feature.auth.presentation.FieldProblem
import os.abuyahya.habit.feature.auth.presentation.login.LoginEffect
import os.abuyahya.habit.feature.auth.presentation.login.LoginIntent
import os.abuyahya.habit.feature.auth.presentation.login.LoginViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val repository = FakeAuthRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(email: String = "layla@example.com", password: String = "sunrise2026") =
        LoginViewModel(LoginUseCase(repository)).apply {
            onIntent(LoginIntent.EmailChanged(email))
            onIntent(LoginIntent.PasswordChanged(password))
        }

    @Test
    fun emptyFormShowsErrorsWithoutCallingServer() = runTest {
        val vm = viewModel(email = "", password = "")

        vm.onIntent(LoginIntent.Submit)

        assertEquals(FieldProblem.EmailInvalid, vm.state.value.emailProblem)
        assertEquals(FieldProblem.PasswordRequired, vm.state.value.passwordProblem)
        assertTrue(repository.calls.isEmpty())
    }

    @Test
    fun validFormCallsServer() = runTest {
        viewModel().onIntent(LoginIntent.Submit)
        assertEquals(listOf("login:layla@example.com"), repository.calls)
    }

    @Test
    fun wrongCredentialsAreShownOnPassword() = runTest {
        repository.nextResult = AuthResult.Failure(AuthError.InvalidCredentials)
        val vm = viewModel()

        vm.onIntent(LoginIntent.Submit)

        assertEquals(FieldProblem.PasswordWrong, vm.state.value.passwordProblem)
    }

    @Test
    fun noConnectionShowsOfflineBanner() = runTest {
        repository.nextResult = AuthResult.Failure(AuthError.Network)
        val vm = viewModel()

        vm.onIntent(LoginIntent.Submit)

        assertTrue(vm.state.value.isOffline)
    }

    @Test
    fun forgotPasswordShowsComingSoon() = runTest {
        val vm = viewModel()
        vm.onIntent(LoginIntent.ForgotPassword)
        assertEquals(LoginEffect.ShowMessage(AuthMessage.ForgotPasswordSoon), vm.effects.first())
    }
}
