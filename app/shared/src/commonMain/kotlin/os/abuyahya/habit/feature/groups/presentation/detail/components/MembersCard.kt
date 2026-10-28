package os.abuyahya.habit.feature.groups.presentation.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.member_done
import habit_app.app.shared.generated.resources.member_not_yet
import habit_app.app.shared.generated.resources.no_shared_habit
import habit_app.app.shared.generated.resources.you
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.groups.domain.GroupMember
import os.abuyahya.habit.ui.components.AvatarWithBadge
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.components.avatarColorIndex
import os.abuyahya.habit.ui.components.cardShadow
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** Everyone in the group and how they're doing on their own today. */
@Composable
fun MembersCard(members: List<GroupMember>, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Column(modifier.fillMaxWidth().cardShadow(shape).background(MaterialTheme.colorScheme.surface, shape)) {
        members.forEachIndexed { index, member ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            MemberRow(member)
        }
    }
}

@Composable
private fun MemberRow(member: GroupMember) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AvatarWithBadge(member.name, avatarColorIndex(member.userId), done = member.doneToday)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(member.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp))
                if (member.isYou) {
                    Text(
                        stringResource(Res.string.you),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.background(colors.surfaceContainerHigh, MaterialTheme.shapes.extraSmall).padding(horizontal = 7.dp, vertical = 1.dp),
                    )
                }
            }
            Text(
                if (member.hasHabit) "🔥 ${member.currentStreak}" else stringResource(Res.string.no_shared_habit),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        // Status chip: icon + text, so color is never the only signal.
        Row(
            Modifier
                .background(if (member.doneToday) colors.primaryContainer else colors.surfaceContainerHigh, MaterialTheme.shapes.small)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val chipColor = if (member.doneToday) colors.onPrimaryContainer else colors.onSurfaceVariant
            HayyaIconImage(if (member.doneToday) HayyaIcon.Check else HayyaIcon.Schedule, contentDescription = null, size = 16.dp, tint = chipColor)
            Text(
                stringResource(if (member.doneToday) Res.string.member_done else Res.string.member_not_yet),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = chipColor,
            )
        }
    }
}

private val previewMembers = listOf(
    GroupMember("u1", "Layla Hassan", isYou = true, doneToday = true, currentStreak = 12, hasHabit = true),
    GroupMember("u2", "Omar Farouk", isYou = false, doneToday = false, currentStreak = 6, hasHabit = true),
    GroupMember("u3", "Noor Saleh", isYou = false, doneToday = false, currentStreak = 0, hasHabit = false),
)

@Preview
@Composable
private fun MembersCardPreview() = HayyaPreview { MembersCard(previewMembers) }

@Preview
@Composable
private fun MembersCardArabicPreview() = HayyaPreview(Language.AR) {
    MembersCard(previewMembers.map { it.copy(name = if (it.isYou) "ليلى حسن" else "عمر فاروق") })
}
