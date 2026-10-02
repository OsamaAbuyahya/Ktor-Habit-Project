package os.abuyahya.habit.feature.habits.presentation.form.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.cancel
import habit_app.app.shared.generated.resources.ok
import habit_app.app.shared.generated.resources.reminder
import habit_app.app.shared.generated.resources.reminder_sub
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/**
 * Reminder on/off, and the time when it's on. The time is 24h "HH:mm" and never mirrored in Arabic.
 * The notification itself comes in M5; for now the time is saved with the habit.
 */
@Composable
fun ReminderSection(
    enabled: Boolean,
    time: String,
    onToggle: () -> Unit,
    onTimePicked: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var picking by remember { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .toggleable(value = enabled, role = Role.Switch, onValueChange = { onToggle() }),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(Res.string.reminder), style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp))
                Text(stringResource(Res.string.reminder_sub), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            // The whole row is the toggle, so the switch itself doesn't need its own click.
            Switch(
                checked = enabled,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
            )
        }
        if (enabled) {
            OutlinedButton(
                onClick = { picking = true },
                modifier = Modifier.heightIn(min = 52.dp).widthIn(min = 140.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface),
            ) {
                Text(time, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold))
            }
        }
    }
    if (picking) {
        ReminderTimeDialog(
            initial = time,
            onConfirm = { picking = false; onTimePicked(it) },
            onDismiss = { picking = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimeDialog(initial: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    val (hour, minute) = initial.split(":").map { it.toInt() }
    val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm("${state.hour.toString().padStart(2, '0')}:${state.minute.toString().padStart(2, '0')}") }) {
                Text(stringResource(Res.string.ok))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
        title = { Text(stringResource(Res.string.reminder)) },
        // Hours and minutes read left to right in every language.
        text = { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { TimeInput(state) } },
    )
}

@Preview
@Composable
private fun ReminderSectionPreview() = HayyaPreview { ReminderSection(enabled = true, time = "08:00", onToggle = {}, onTimePicked = {}) }

@Preview
@Composable
private fun ReminderSectionOffArabicPreview() = HayyaPreview(Language.AR) { ReminderSection(enabled = false, time = "08:00", onToggle = {}, onTimePicked = {}) }
