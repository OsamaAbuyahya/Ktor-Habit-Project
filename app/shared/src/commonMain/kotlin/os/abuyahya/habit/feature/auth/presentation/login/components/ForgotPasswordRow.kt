package os.abuyahya.habit.feature.auth.presentation.login.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import os.abuyahya.habit.ui.components.LinkButton
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import org.jetbrains.compose.resources.stringResource
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.forgot_password

/** "Forgot password?" at the end side, right under the password field. */
@Composable
fun ForgotPasswordRow(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        LinkButton(stringResource(Res.string.forgot_password), onClick = onClick)
    }
}

@Preview
@Composable
private fun ForgotPasswordRowPreview() = HayyaPreview { ForgotPasswordRow(onClick = {}) }

@Preview
@Composable
private fun ForgotPasswordRowArabicPreview() = HayyaPreview(Language.AR) { ForgotPasswordRow(onClick = {}) }
