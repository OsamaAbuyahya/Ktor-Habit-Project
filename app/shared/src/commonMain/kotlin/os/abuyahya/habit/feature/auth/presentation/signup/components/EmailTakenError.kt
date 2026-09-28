package os.abuyahya.habit.feature.auth.presentation.signup.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import os.abuyahya.habit.ui.components.FieldErrorText
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

/** "This email already has an account." with a "Log in instead" link under it. */
@Composable
fun EmailTakenError(onLogIn: () -> Unit) {
    val strings = HayyaTheme.strings
    FieldErrorText(strings.errorEmailTaken) {
        TextButton(onClick = onLogIn, contentPadding = PaddingValues(0.dp)) {
            Text(
                strings.logInInstead,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview
@Composable
private fun EmailTakenErrorPreview() = HayyaPreview { EmailTakenError(onLogIn = {}) }

@Preview
@Composable
private fun EmailTakenErrorArabicPreview() = HayyaPreview(Language.AR) { EmailTakenError(onLogIn = {}) }
