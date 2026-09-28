package os.abuyahya.habit.feature.auth

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.feature.auth.domain.AuthError
import os.abuyahya.habit.feature.auth.domain.AuthResult
import os.abuyahya.habit.feature.auth.domain.usecase.RegisterUseCase
import os.abuyahya.habit.feature.auth.presentation.AuthMessage
import os.abuyahya.habit.feature.auth.presentation.FieldProblem
import os.abuyahya.habit.feature.auth.presentation.signup.SignUpEffect
import os.abuyahya.habit.feature.auth.presentation.signup.SignUpIntent
import os.abuyahya.habit.feature.auth.presentation.signup.SignUpViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SignUpViewModelTest {

    private val repository = FakeAuthRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(name: String = "Layla", email: String = "layla@example.com", password: String = "sunrise2026") =
        SignUpViewModel(RegisterUseCase(repository)).apply {
            onIntent(SignUpIntent.NameChanged(name))
            onIntent(SignUpIntent.EmailChanged(email))
            onIntent(SignUpIntent.PasswordChanged(password))
        }

    @Test
    fun invalidFormShowsErrorsWithoutCallingServer() = runTest {
        val vm = viewModel(name = " ", email = "layla@", password = "short")

        vm.onIntent(SignUpIntent.Submit)

        val state = vm.state.value
        assertEquals(FieldProblem.NameRequired, state.nameProblem)
        assertEquals(FieldProblem.EmailInvalid, state.emailProblem)
        assertEquals(FieldProblem.PasswordWeak, state.passwordProblem)
        assertTrue(repository.calls.isEmpty())
    }

    @Test
    fun passwordWithoutNumberIsWeak() = runTest {
        val vm = viewModel(password = "longpassword")
        vm.onIntent(SignUpIntent.Submit)
        assertEquals(FieldProblem.PasswordWeak, vm.state.value.passwordProblem)
    }

    @Test
    fun typingClearsThatFieldsError() = runTest {
        val vm = viewModel(email = "bad")
        vm.onIntent(SignUpIntent.Submit)
        assertEquals(FieldProblem.EmailInvalid, vm.state.value.emailProblem)

        vm.onIntent(SignUpIntent.EmailChanged("layla@example.com"))

        assertNull(vm.state.value.emailProblem)
    }

    @Test
    fun showsLoadingWhileWaitingForServer() = runTest {
        val gate = CompletableDeferred<Unit>()
        repository.gate = gate
        val vm = viewModel()

        vm.onIntent(SignUpIntent.Submit)
        assertTrue(vm.state.value.isLoading)

        // A second tap while loading doesn't send a second request.
        vm.onIntent(SignUpIntent.Submit)
        assertEquals(1, repository.calls.size)

        gate.complete(Unit)
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun emailTakenIsShownOnEmailField() = runTest {
        repository.nextResult = AuthResult.Failure(AuthError.EmailTaken)
        val vm = viewModel()

        vm.onIntent(SignUpIntent.Submit)

        assertEquals(FieldProblem.EmailTaken, vm.state.value.emailProblem)
    }

    @Test
    fun serverValidationErrorsAreShownOnFields() = runTest {
        repository.nextResult = AuthResult.Failure(AuthError.Validation(listOf(FieldError("name", ErrorCodes.NAME_TOO_LONG))))
        val vm = viewModel()

        vm.onIntent(SignUpIntent.Submit)

        assertEquals(FieldProblem.NameTooLong, vm.state.value.nameProblem)
    }

    @Test
    fun noConnectionShowsOfflineBanner() = runTest {
        repository.nextResult = AuthResult.Failure(AuthError.Network)
        val vm = viewModel()

        vm.onIntent(SignUpIntent.Submit)

        assertTrue(vm.state.value.isOffline)
    }

    @Test
    fun unknownErrorShowsSnackbar() = runTest {
        repository.nextResult = AuthResult.Failure(AuthError.Unknown)
        val vm = viewModel()

        vm.onIntent(SignUpIntent.Submit)

        assertEquals(SignUpEffect.ShowMessage(AuthMessage.Generic), vm.effects.first())
    }
}
