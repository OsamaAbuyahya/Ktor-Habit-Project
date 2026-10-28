package os.abuyahya.habit.feature.groups.presentation.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import habit_app.app.shared.generated.resources.group_streak
import habit_app.app.shared.generated.resources.group_streak_none
import habit_app.app.shared.generated.resources.no_shared_habit
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.groups.domain.GroupHabit
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** The big group streak: "5 🔥 — Everyone checked in 5 days in a row", and the habit you share. */
@Composable
fun GroupStreakHero(streak: Int, myHabit: GroupHabit?, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.primaryContainer, RoundedCornerShape(28.dp))
            .padding(horizontal = 22.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(streak.toString(), fontSize = 56.sp, fontWeight = FontWeight.Bold, color = colors.onPrimaryContainer, lineHeight = 56.sp)
            Text("🔥", fontSize = 40.sp, lineHeight = 40.sp)
        }
        Text(
            if (streak == 0) stringResource(Res.string.group_streak_none) else pluralStringResource(Res.plurals.group_streak, streak, streak),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onPrimaryContainer,
        )
        Text(
            myHabit?.let { "${it.emoji}  ${it.name}" } ?: "🤝  ${stringResource(Res.string.no_shared_habit)}",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onPrimaryContainer,
        )
    }
}

@Preview
@Composable
private fun GroupStreakHeroPreview() = HayyaPreview { GroupStreakHero(5, GroupHabit("🏃", "Morning run")) }

@Preview
@Composable
private fun GroupStreakHeroArabicPreview() = HayyaPreview(Language.AR) { GroupStreakHero(2, null) } // the dual form
