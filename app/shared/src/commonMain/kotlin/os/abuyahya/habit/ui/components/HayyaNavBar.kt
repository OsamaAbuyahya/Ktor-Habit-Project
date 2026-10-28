package os.abuyahya.habit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.groups
import habit_app.app.shared.generated.resources.profile
import habit_app.app.shared.generated.resources.today
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

enum class NavTab(val icon: HayyaIcon, val selectedIcon: HayyaIcon) {
    Today(HayyaIcon.TodayTab, HayyaIcon.TodayTabSelected),
    Groups(HayyaIcon.GroupsTab, HayyaIcon.GroupsTabSelected),
    Profile(HayyaIcon.ProfileTab, HayyaIcon.ProfileTabSelected),
}

/** The floating capsule at the bottom. Labels are always shown; the selected tab gets a filled icon and a pill. */
@Composable
fun HayyaNavBar(selected: NavTab, onSelect: (NavTab) -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier
            .fillMaxWidth()
            .shadow(20.dp, shape, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
            .background(MaterialTheme.colorScheme.surface, shape)
            .padding(6.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        NavTab.entries.forEach { tab ->
            val isSelected = tab == selected
            val label = when (tab) {
                NavTab.Today -> stringResource(Res.string.today)
                NavTab.Groups -> stringResource(Res.string.groups)
                NavTab.Profile -> stringResource(Res.string.profile)
            }
            Column(
                Modifier
                    .weight(1f)
                    .heightIn(min = 60.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(tab) }),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            ) {
                val color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                HayyaIconImage(if (isSelected) tab.selectedIcon else tab.icon, contentDescription = null, tint = color)
                Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            }
        }
    }
}

@Preview
@Composable
private fun HayyaNavBarPreview() = HayyaPreview { HayyaNavBar(NavTab.Today, onSelect = {}) }

@Preview
@Composable
private fun HayyaNavBarArabicPreview() = HayyaPreview(Language.AR) { HayyaNavBar(NavTab.Groups, onSelect = {}) }
