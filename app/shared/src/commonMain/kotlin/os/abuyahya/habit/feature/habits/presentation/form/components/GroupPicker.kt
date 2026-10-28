package os.abuyahya.habit.feature.habits.presentation.form.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.group_help
import habit_app.app.shared.generated.resources.group_optional
import habit_app.app.shared.generated.resources.just_me
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.habits.presentation.form.GroupOption
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** "Just me" or one of your groups. Friends in the chosen group see your check-ins. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupPicker(groups: List<GroupOption>, selectedId: String?, onPick: (String?) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FormLabel(stringResource(Res.string.group_optional))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(stringResource(Res.string.just_me), selected = selectedId == null, onClick = { onPick(null) })
            groups.forEach { group -> Chip(group.name, selected = group.id == selectedId, onClick = { onPick(group.id) }) }
        }
        Text(stringResource(Res.string.group_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp).semantics { role = Role.RadioButton; this.selected = selected },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, if (selected) colors.primaryContainer else colors.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) colors.primaryContainer else colors.surface.copy(alpha = 0f),
            contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        ),
    ) {
        if (selected) HayyaIconImage(HayyaIcon.Check, contentDescription = null, size = 18.dp, modifier = Modifier.padding(end = 6.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium))
    }
}

@Preview
@Composable
private fun GroupPickerPreview() = HayyaPreview {
    GroupPicker(listOf(GroupOption("g1", "Morning Crew"), GroupOption("g2", "Book Club")), selectedId = "g1", onPick = {})
}

@Preview
@Composable
private fun GroupPickerArabicPreview() = HayyaPreview(Language.AR) {
    GroupPicker(listOf(GroupOption("g1", "شلة الصباح")), selectedId = null, onPick = {})
}
