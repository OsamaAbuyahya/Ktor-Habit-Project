package os.abuyahya.habit.feature.groups.presentation.invite.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.create_group
import habit_app.app.shared.generated.resources.join_group
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.groups.presentation.invite.InviteTab
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** "Create group | Join with code" switch at the top. */
@Composable
fun InviteTabs(selected: InviteTab, onSelect: (InviteTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().background(colors.surfaceContainerHigh, RoundedCornerShape(28.dp)).padding(4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        InviteTab.entries.forEach { tab ->
            val isSelected = tab == selected
            val shape = RoundedCornerShape(14.dp)
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .then(if (isSelected) Modifier.shadow(2.dp, shape) else Modifier)
                    .clip(shape)
                    .background(if (isSelected) colors.surface else Color.Transparent)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(tab) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(if (tab == InviteTab.Create) Res.string.create_group else Res.string.join_group),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                    color = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview
@Composable
private fun InviteTabsPreview() = HayyaPreview { InviteTabs(InviteTab.Create, onSelect = {}) }

@Preview
@Composable
private fun InviteTabsArabicPreview() = HayyaPreview(Language.AR) { InviteTabs(InviteTab.Join, onSelect = {}) }
