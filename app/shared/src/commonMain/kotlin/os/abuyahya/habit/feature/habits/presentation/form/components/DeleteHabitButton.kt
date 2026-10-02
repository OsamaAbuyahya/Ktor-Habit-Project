package os.abuyahya.habit.feature.habits.presentation.form.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.delete_habit
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** Red "Delete habit" text button, only when editing. It asks for confirmation first. */
@Composable
fun DeleteHabitButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
    ) {
        HayyaIconImage(HayyaIcon.Delete, contentDescription = null, size = 20.dp)
        Text(stringResource(Res.string.delete_habit), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 8.dp))
    }
}

@Preview
@Composable
private fun DeleteHabitButtonPreview() = HayyaPreview { DeleteHabitButton(onClick = {}) }

@Preview
@Composable
private fun DeleteHabitButtonArabicPreview() = HayyaPreview(Language.AR) { DeleteHabitButton(onClick = {}) }
