package os.abuyahya.habit.feature.groups.presentation.list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.checked_in_today
import habit_app.app.shared.generated.resources.no_shared_habit
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.groups.domain.GroupHabit
import os.abuyahya.habit.feature.groups.domain.GroupMember
import os.abuyahya.habit.feature.groups.domain.GroupSummary
import os.abuyahya.habit.ui.components.Avatar
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.components.StreakChip
import os.abuyahya.habit.ui.components.avatarColorIndex
import os.abuyahya.habit.ui.components.cardShadow
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** One group in the list: name, your shared habit, the streak, overlapping avatars, and today's progress. */
@Composable
fun GroupCard(group: GroupSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .background(colors.surface, shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(group.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp))
                Text(
                    group.myHabit?.let { "${it.emoji}  ${it.name}" } ?: stringResource(Res.string.no_shared_habit),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            StreakChip(group.groupStreak)
            HayyaIconImage(HayyaIcon.ChevronForward, contentDescription = null, tint = colors.onSurfaceVariant)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Overlapping circles: each one starts 26dp after the previous (36dp wide, so 10dp overlap),
            // with a white ring to separate them. Padding, not offset, so the row's width stays right.
            Box {
                group.membersPreview.forEachIndexed { index, member ->
                    Box(Modifier.padding(start = (26 * index).dp).border(2.dp, colors.surface, CircleShape)) {
                        Avatar(member.name, avatarColorIndex(member.userId), size = 36.dp)
                    }
                }
            }
            Text(
                stringResource(Res.string.checked_in_today, group.doneTodayCount, group.memberCount),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(group.memberCount) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .background(if (index < group.doneTodayCount) colors.primary else colors.surfaceContainerHigh, RoundedCornerShape(3.dp))
                )
            }
        }
    }
}

private fun previewGroup(names: List<String>, done: Int) = GroupSummary(
    id = "g1", name = "Morning Crew", inviteCode = "K7P-2QXM", memberCount = names.size, doneTodayCount = done,
    groupStreak = 5, myHabit = GroupHabit("🏃", "Morning run"),
    membersPreview = names.mapIndexed { i, n -> GroupMember("u$i", n, i == 0, i < done, 3, true) },
)

@Preview
@Composable
private fun GroupCardPreview() = HayyaPreview {
    GroupCard(previewGroup(listOf("Layla Hassan", "Omar Farouk", "Noor Saleh", "Yousef Karim", "Mariam Adel"), done = 4), onClick = {})
}

@Preview
@Composable
private fun GroupCardArabicPreview() = HayyaPreview(Language.AR) {
    GroupCard(previewGroup(listOf("ليلى حسن", "عمر فاروق", "نور صالح"), done = 1).copy(name = "شلة الصباح", myHabit = null), onClick = {})
}
