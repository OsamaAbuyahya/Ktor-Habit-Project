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
import org.jetbrains.compose.resources.stringResource
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.email
import habit_app.app.shared.generated.resources.hide_password
import habit_app.app.shared.generated.resources.log_in
import habit_app.app.shared.generated.resources.log_in_subtitle
import habit_app.app.shared.generated.resources.log_in_title
import habit_app.app.shared.generated.resources.logging_in
import habit_app.app.shared.generated.resources.no_account
import habit_app.app.shared.generated.resources.password
import habit_app.app.shared.generated.resources.show_password
import habit_app.app.shared.generated.resources.sign_up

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
    AuthFormLayout(stringResource(Res.string.log_in_title), stringResource(Res.string.log_in_subtitle), onBack, snackbarHostState) {
        if (state.isOffline) OfflineBanner()

        HayyaTextField(
            label = stringResource(Res.string.email),
            value = state.email,
            onValueChange = { onIntent(LoginIntent.EmailChanged(it)) },
            placeholder = "name@example.com",
            keyboardType = KeyboardType.Email,
            forceLtr = true,
            error = state.emailProblem?.message,
        )

        HayyaTextField(
            label = stringResource(Res.string.password),
            value = state.password,
            onValueChange = { onIntent(LoginIntent.PasswordChanged(it)) },
            forceLtr = true,
            imeAction = ImeAction.Done,
            onImeAction = { onIntent(LoginIntent.Submit) },
            error = state.passwordProblem?.message,
            password = PasswordToggle(
                visible = state.passwordVisible,
                onToggle = { onIntent(LoginIntent.TogglePasswordVisibility) },
                contentDescription = if (state.passwordVisible) stringResource(Res.string.hide_password) else stringResource(Res.string.show_password),
            ),
            // Sits right under the field, closer than the normal form spacing, like in the design.
            below = { ForgotPasswordRow(onClick = { onIntent(LoginIntent.ForgotPassword) }) },
        )

        PrimaryButton(
            text = if (state.isLoading) stringResource(Res.string.logging_in) else stringResource(Res.string.log_in),
            loading = state.isLoading,
            onClick = { onIntent(LoginIntent.Submit) },
        )

        SwitchFormRow(stringResource(Res.string.no_account), stringResource(Res.string.sign_up), onSignUp)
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
