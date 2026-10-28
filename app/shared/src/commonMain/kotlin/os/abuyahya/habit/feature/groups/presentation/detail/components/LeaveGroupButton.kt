package os.abuyahya.habit.feature.groups.presentation.detail.components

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
import habit_app.app.shared.generated.resources.leave_group
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** Red "Leave group" at the bottom of the group screen. It asks first. */
@Composable
fun LeaveGroupButton(onClick: () -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
    ) {
        HayyaIconImage(HayyaIcon.Logout, contentDescription = null, size = 20.dp)
        Text(stringResource(Res.string.leave_group), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 8.dp))
    }
}

@Preview
@Composable
private fun LeaveGroupButtonPreview() = HayyaPreview { LeaveGroupButton(onClick = {}) }

@Preview
@Composable
private fun LeaveGroupButtonArabicPreview() = HayyaPreview(Language.AR) { LeaveGroupButton(onClick = {}) }
