package os.abuyahya.habit.feature.auth.presentation.signup

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import os.abuyahya.habit.feature.auth.presentation.FieldProblem
import os.abuyahya.habit.feature.auth.presentation.authMessageTexts
import os.abuyahya.habit.feature.auth.presentation.components.AuthFormLayout
import os.abuyahya.habit.feature.auth.presentation.components.SwitchFormRow
import os.abuyahya.habit.feature.auth.presentation.signup.components.EmailTakenError
import os.abuyahya.habit.feature.auth.presentation.signup.components.PasswordMeter
import os.abuyahya.habit.ui.components.HayyaTextField
import os.abuyahya.habit.ui.components.OfflineBanner
import os.abuyahya.habit.ui.components.PasswordToggle
import os.abuyahya.habit.ui.components.PrimaryButton
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import org.jetbrains.compose.resources.stringResource
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.create_account
import habit_app.app.shared.generated.resources.creating_account
import habit_app.app.shared.generated.resources.email
import habit_app.app.shared.generated.resources.have_account
import habit_app.app.shared.generated.resources.hide_password
import habit_app.app.shared.generated.resources.log_in
import habit_app.app.shared.generated.resources.name
import habit_app.app.shared.generated.resources.password
import habit_app.app.shared.generated.resources.password_helper
import habit_app.app.shared.generated.resources.show_password
import habit_app.app.shared.generated.resources.sign_up_subtitle
import habit_app.app.shared.generated.resources.sign_up_title

/** Connects the screen to its ViewModel. The screen itself stays stateless, so it can be previewed. */
@Composable
fun SignUpRoute(
    onBack: () -> Unit,
    onLogIn: () -> Unit,
    viewModel: SignUpViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val messageTexts = authMessageTexts()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SignUpEffect.ShowMessage -> snackbarHostState.showSnackbar(messageTexts.getValue(effect.message))
            }
        }
    }

    SignUpScreen(state, viewModel::onIntent, onBack, onLogIn, snackbarHostState)
}

@Composable
fun SignUpScreen(
    state: SignUpState,
    onIntent: (SignUpIntent) -> Unit,
    onBack: () -> Unit,
    onLogIn: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    AuthFormLayout(stringResource(Res.string.sign_up_title), stringResource(Res.string.sign_up_subtitle), onBack, snackbarHostState) {
        if (state.isOffline) OfflineBanner()

        HayyaTextField(
            label = stringResource(Res.string.name),
            value = state.name,
            onValueChange = { onIntent(SignUpIntent.NameChanged(it)) },
            error = state.nameProblem?.message,
        )

        HayyaTextField(
            label = stringResource(Res.string.email),
            value = state.email,
            onValueChange = { onIntent(SignUpIntent.EmailChanged(it)) },
            placeholder = "name@example.com",
            keyboardType = KeyboardType.Email,
            forceLtr = true,
            // "Email taken" has its own error with a "Log in instead" link, drawn below.
            error = state.emailProblem?.takeIf { it != FieldProblem.EmailTaken }?.message,
            below = { if (state.emailProblem == FieldProblem.EmailTaken) EmailTakenError(onLogIn) },
        )

        HayyaTextField(
            label = stringResource(Res.string.password),
            value = state.password,
            onValueChange = { onIntent(SignUpIntent.PasswordChanged(it)) },
            forceLtr = true,
            imeAction = ImeAction.Done,
            onImeAction = { onIntent(SignUpIntent.Submit) },
            error = state.passwordProblem?.message,
            password = PasswordToggle(
                visible = state.passwordVisible,
                onToggle = { onIntent(SignUpIntent.TogglePasswordVisibility) },
                contentDescription = if (state.passwordVisible) stringResource(Res.string.hide_password) else stringResource(Res.string.show_password),
            ),
            below = {
                state.passwordStrength?.let { PasswordMeter(it) }
                if (state.passwordProblem == null) {
                    Text(stringResource(Res.string.password_helper), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )

        PrimaryButton(
            text = if (state.isLoading) stringResource(Res.string.creating_account) else stringResource(Res.string.create_account),
            loading = state.isLoading,
            onClick = { onIntent(SignUpIntent.Submit) },
            modifier = Modifier.padding(top = 4.dp),
        )

        SwitchFormRow(stringResource(Res.string.have_account), stringResource(Res.string.log_in), onLogIn)
    }
}

// Previews: one per important state.

@Preview
@Composable
private fun SignUpEmptyPreview() = HayyaPreview(padded = false) {
    SignUpScreen(SignUpState(), onIntent = {}, onBack = {}, onLogIn = {})
}

@Preview
@Composable
private fun SignUpFilledPreview() = HayyaPreview(padded = false) {
    SignUpScreen(
        SignUpState(name = "Layla Hassan", email = "layla@example.com", password = "sunrise2026"),
        onIntent = {}, onBack = {}, onLogIn = {},
    )
}

@Preview
@Composable
private fun SignUpErrorsArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    SignUpScreen(
        SignUpState(
            email = "layla@example.com",
            password = "layla1",
            passwordVisible = true,
            nameProblem = FieldProblem.NameRequired,
            emailProblem = FieldProblem.EmailTaken,
            passwordProblem = FieldProblem.PasswordWeak,
        ),
        onIntent = {}, onBack = {}, onLogIn = {},
    )
}

@Preview
@Composable
private fun SignUpLoadingOfflinePreview() = HayyaPreview(padded = false) {
    SignUpScreen(
        SignUpState(name = "Layla Hassan", email = "layla@example.com", password = "sunrise2026", isLoading = true, isOffline = true),
        onIntent = {}, onBack = {}, onLogIn = {},
    )
}
