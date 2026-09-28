package os.abuyahya.habit.feature.auth.presentation.login

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import os.abuyahya.habit.feature.auth.presentation.FieldProblem
import os.abuyahya.habit.feature.auth.presentation.authMessageTexts
import os.abuyahya.habit.feature.auth.presentation.components.AuthFormLayout
import os.abuyahya.habit.feature.auth.presentation.components.SwitchFormRow
import os.abuyahya.habit.feature.auth.presentation.login.components.ForgotPasswordRow
import os.abuyahya.habit.ui.components.HayyaTextField
import os.abuyahya.habit.ui.components.OfflineBanner
import os.abuyahya.habit.ui.components.PasswordToggle
import os.abuyahya.habit.ui.components.PrimaryButton
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

/** Connects the screen to its ViewModel. The screen itself stays stateless, so it can be previewed. */
@Composable
fun LoginRoute(
    onBack: () -> Unit,
    onSignUp: () -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val messageTexts = authMessageTexts()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is LoginEffect.ShowMessage -> snackbarHostState.showSnackbar(messageTexts.getValue(effect.message))
            }
        }
    }

    LoginScreen(state, viewModel::onIntent, onBack, onSignUp, snackbarHostState)
}

@Composable
fun LoginScreen(
    state: LoginState,
    onIntent: (LoginIntent) -> Unit,
    onBack: () -> Unit,
    onSignUp: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val strings = HayyaTheme.strings
    AuthFormLayout(strings.logInTitle, strings.logInSubtitle, onBack, snackbarHostState) {
        if (state.isOffline) OfflineBanner()

        HayyaTextField(
            label = strings.email,
            value = state.email,
            onValueChange = { onIntent(LoginIntent.EmailChanged(it)) },
            placeholder = "name@example.com",
            keyboardType = KeyboardType.Email,
            forceLtr = true,
            error = state.emailProblem?.message,
        )

        HayyaTextField(
            label = strings.password,
            value = state.password,
            onValueChange = { onIntent(LoginIntent.PasswordChanged(it)) },
            forceLtr = true,
            imeAction = ImeAction.Done,
            onImeAction = { onIntent(LoginIntent.Submit) },
            error = state.passwordProblem?.message,
            password = PasswordToggle(
                visible = state.passwordVisible,
                onToggle = { onIntent(LoginIntent.TogglePasswordVisibility) },
                contentDescription = if (state.passwordVisible) strings.hidePassword else strings.showPassword,
            ),
            // Sits right under the field, closer than the normal form spacing, like in the design.
            below = { ForgotPasswordRow(onClick = { onIntent(LoginIntent.ForgotPassword) }) },
        )

        PrimaryButton(
            text = if (state.isLoading) strings.loggingIn else strings.logIn,
            loading = state.isLoading,
            onClick = { onIntent(LoginIntent.Submit) },
        )

        SwitchFormRow(strings.noAccount, strings.signUp, onSignUp)
    }
}

// Previews: one per important state.

@Preview
@Composable
private fun LoginEmptyPreview() = HayyaPreview(padded = false) {
    LoginScreen(LoginState(), onIntent = {}, onBack = {}, onSignUp = {})
}

@Preview
@Composable
private fun LoginWrongPasswordArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    LoginScreen(
        LoginState(email = "layla@example.com", password = "sunrise", passwordProblem = FieldProblem.PasswordWrong),
        onIntent = {}, onBack = {}, onSignUp = {},
    )
}

@Preview
@Composable
private fun LoginLoadingOfflinePreview() = HayyaPreview(padded = false) {
    LoginScreen(
        LoginState(email = "layla@example.com", password = "sunrise2026", isLoading = true, isOffline = true),
        onIntent = {}, onBack = {}, onSignUp = {},
    )
}
