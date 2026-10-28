package os.abuyahya.habit.feature.groups.presentation.list.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.create_group
import habit_app.app.shared.generated.resources.join_group
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** "Create group" and "Join with code", side by side. */
@Composable
fun GroupActions(onCreate: () -> Unit, onJoin: () -> Unit, modifier: Modifier = Modifier) {
    val label = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp)
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = onCreate, modifier = Modifier.weight(1f).heightIn(min = 56.dp), shape = CircleShape) {
            HayyaIconImage(HayyaIcon.GroupAdd, contentDescription = null, size = 22.dp)
            Text(stringResource(Res.string.create_group), style = label, modifier = Modifier.padding(start = 6.dp))
        }
        OutlinedButton(
            onClick = onJoin,
            modifier = Modifier.weight(1f).heightIn(min = 56.dp),
            shape = CircleShape,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        ) {
            HayyaIconImage(HayyaIcon.Tag, contentDescription = null, size = 22.dp)
            Text(stringResource(Res.string.join_group), style = label, modifier = Modifier.padding(start = 6.dp))
        }
    }
}

@Preview
@Composable
private fun GroupActionsPreview() = HayyaPreview { GroupActions(onCreate = {}, onJoin = {}) }

@Preview
@Composable
private fun GroupActionsArabicPreview() = HayyaPreview(Language.AR) { GroupActions(onCreate = {}, onJoin = {}) }
