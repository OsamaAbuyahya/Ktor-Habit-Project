package os.abuyahya.habit.feature.auth.presentation

import androidx.compose.runtime.Composable
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.error_name_required
import habit_app.app.shared.generated.resources.error_name_too_long
import habit_app.app.shared.generated.resources.error_email_invalid
import habit_app.app.shared.generated.resources.error_email_taken
import habit_app.app.shared.generated.resources.error_password_weak
import habit_app.app.shared.generated.resources.error_password_required
import habit_app.app.shared.generated.resources.error_password_wrong
import habit_app.app.shared.generated.resources.forgot_password_soon
import habit_app.app.shared.generated.resources.error_generic
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError

/**
 * A problem with one form field. ViewModels use these, not text, so they stay testable
 * and the message follows the current language.
 */
enum class FieldProblem(val resource: StringResource) {
    NameRequired(Res.string.error_name_required),
    NameTooLong(Res.string.error_name_too_long),
    EmailInvalid(Res.string.error_email_invalid),
    EmailTaken(Res.string.error_email_taken),
    PasswordWeak(Res.string.error_password_weak),
    PasswordRequired(Res.string.error_password_required),
    PasswordWrong(Res.string.error_password_wrong);

    val message: String
        @Composable get() = stringResource(resource)
}

/** A one-time message shown in a snackbar. */
enum class AuthMessage(val resource: StringResource) {
    ForgotPasswordSoon(Res.string.forgot_password_soon),
    Generic(Res.string.error_generic);

    val text: String
        @Composable get() = stringResource(resource)
}

/** Maps shared validation codes (from the app's own check or the server) to form problems, by field. */
fun List<FieldError>.toProblems(): Map<String, FieldProblem> = mapNotNull { error ->
    val problem = when (error.code) {
        ErrorCodes.NAME_EMPTY -> FieldProblem.NameRequired
        ErrorCodes.NAME_TOO_LONG -> FieldProblem.NameTooLong
        ErrorCodes.EMAIL_INVALID -> FieldProblem.EmailInvalid
        ErrorCodes.PASSWORD_EMPTY -> FieldProblem.PasswordRequired
        ErrorCodes.PASSWORD_TOO_SHORT,
        ErrorCodes.PASSWORD_TOO_LONG,
        ErrorCodes.PASSWORD_NEEDS_NUMBER -> FieldProblem.PasswordWeak
        else -> null
    }
    problem?.let { error.field to it }
}.toMap()

/** The snackbar text for each message in the current language. Resolved in composition, used in effect handlers. */
@Composable
fun authMessageTexts(): Map<AuthMessage, String> = AuthMessage.entries.associateWith { it.text }
