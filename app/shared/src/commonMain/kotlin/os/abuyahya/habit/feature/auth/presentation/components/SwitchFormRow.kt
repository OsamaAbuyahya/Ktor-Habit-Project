package os.abuyahya.habit.feature.auth.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import os.abuyahya.habit.ui.components.LinkButton
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import org.jetbrains.compose.resources.stringResource
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.have_account
import habit_app.app.shared.generated.resources.log_in

/** "Already have an account? Log in" at the bottom of a form. */
@Composable
fun SwitchFormRow(question: String, action: String, onAction: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text(
            question,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = MaterialTheme.typography.bodyLarge.fontSize * 0.94f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LinkButton(action, onAction)
    }
}

@Preview
@Composable
private fun SwitchFormRowPreview() = HayyaPreview {
    SwitchFormRow(stringResource(Res.string.have_account), stringResource(Res.string.log_in), onAction = {})
}

@Preview
@Composable
private fun SwitchFormRowArabicPreview() = HayyaPreview(Language.AR) {
    SwitchFormRow(stringResource(Res.string.have_account), stringResource(Res.string.log_in), onAction = {})
}
