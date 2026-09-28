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
import os.abuyahya.habit.ui.i18n.ArabicStrings
import os.abuyahya.habit.ui.i18n.EnglishStrings
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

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
    SwitchFormRow(EnglishStrings.haveAccount, EnglishStrings.logIn, onAction = {})
}

@Preview
@Composable
private fun SwitchFormRowArabicPreview() = HayyaPreview(Language.AR) {
    SwitchFormRow(ArabicStrings.haveAccount, ArabicStrings.logIn, onAction = {})
}
