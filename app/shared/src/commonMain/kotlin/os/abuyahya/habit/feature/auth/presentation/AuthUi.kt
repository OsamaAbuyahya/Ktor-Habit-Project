package os.abuyahya.habit.feature.auth.presentation

import androidx.compose.runtime.Composable
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.ui.theme.HayyaTheme

/**
 * A problem with one form field. ViewModels use these, not text, so they stay testable
 * and the message follows the current language.
 */
enum class FieldProblem {
    NameRequired, NameTooLong, EmailInvalid, EmailTaken, PasswordWeak, PasswordRequired, PasswordWrong;

    val message: String
        @Composable get() = HayyaTheme.strings.let {
            when (this) {
                NameRequired -> it.errorNameRequired
                NameTooLong -> it.errorNameTooLong
                EmailInvalid -> it.errorEmailInvalid
                EmailTaken -> it.errorEmailTaken
                PasswordWeak -> it.errorPasswordWeak
                PasswordRequired -> it.errorPasswordRequired
                PasswordWrong -> it.errorPasswordWrong
            }
        }
}

/** A one-time message shown in a snackbar. */
enum class AuthMessage {
    ForgotPasswordSoon, Generic;

    val text: String
        @Composable get() = when (this) {
            ForgotPasswordSoon -> HayyaTheme.strings.forgotPasswordSoon
            Generic -> HayyaTheme.strings.errorGeneric
        }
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
