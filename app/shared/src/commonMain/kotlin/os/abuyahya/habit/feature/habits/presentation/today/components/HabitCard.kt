package os.abuyahya.habit.feature.habits.presentation.today.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.check_in_habit
import habit_app.app.shared.generated.resources.fresh_start
import habit_app.app.shared.generated.resources.status_done
import habit_app.app.shared.generated.resources.status_not_yet
import habit_app.app.shared.generated.resources.undo_check_in_habit
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.components.StreakChip
import os.abuyahya.habit.ui.components.cardShadow
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

/**
 * One habit on the Today screen. Tapping the left part opens edit; the round button checks in.
 * Under the name: 🔥 streak (or 🌱 fresh start) and the status, with an icon so color isn't the only signal.
 */
@Composable
fun HabitCard(
    habit: Habit,
    loading: Boolean,
    onOpen: () -> Unit,
    onToggleCheckIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .background(MaterialTheme.colorScheme.surface, shape)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpen)
                .heightIn(min = 60.dp)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            HabitTile(emoji = habit.emoji, color = habit.color)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(habit.name, style = MaterialTheme.typography.titleMedium)
                HabitStatusLine(habit)
            }
        }
        CheckInButton(
            done = habit.doneToday,
            loading = loading,
            contentDescription = stringResource(if (habit.doneToday) Res.string.undo_check_in_habit else Res.string.check_in_habit, habit.name),
            onToggle = onToggleCheckIn,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HabitStatusLine(habit: Habit) {
    val colors = MaterialTheme.colorScheme
    val freshStart = habit.currentStreak == 0 && !habit.doneToday
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (freshStart) {
            // A missed day is never shaming: "New day, fresh start", not "You broke your streak".
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("🌱", style = MaterialTheme.typography.bodySmall)
                Text(stringResource(Res.string.fresh_start), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        } else {
            StreakChip(streak = habit.currentStreak)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            val color = if (habit.doneToday) colors.primary else colors.onSurfaceVariant
            HayyaIconImage(
                if (habit.doneToday) HayyaIcon.CheckCircleFilled else HayyaIcon.RadioUnchecked,
                contentDescription = null,
                size = 16.dp,
                tint = color,
            )
            Text(
                stringResource(if (habit.doneToday) Res.string.status_done else Res.string.status_not_yet),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = color,
            )
        }
    }
}

/** The rounded square with the habit's emoji on its color. */
@Composable
fun HabitTile(emoji: String, color: Int, size: Dp = 52.dp, modifier: Modifier = Modifier) {
    val tiles = HayyaTheme.colors.habitTiles
    Box(
        modifier.size(size).background(tiles[color.mod(tiles.size)], RoundedCornerShape(size * 0.3f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, fontSize = (size.value / 2).sp)
    }
}

@Preview
@Composable
private fun HabitCardPreview() = HayyaPreview {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HabitCard(Habit("1", "Morning run", "🏃", 0, "06:30", doneToday = true, currentStreak = 12), loading = false, onOpen = {}, onToggleCheckIn = {})
        HabitCard(Habit("2", "Read 10 pages", "📖", 2, null, doneToday = false, currentStreak = 5), loading = false, onOpen = {}, onToggleCheckIn = {})
        HabitCard(Habit("3", "Pray Fajr on time", "🕌", 3, "04:25"), loading = true, onOpen = {}, onToggleCheckIn = {})
    }
}

@Preview
@Composable
private fun HabitCardArabicPreview() = HayyaPreview(Language.AR) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HabitCard(Habit("1", "الجري الصباحي", "🏃", 0, null, doneToday = true, currentStreak = 12), loading = false, onOpen = {}, onToggleCheckIn = {})
        HabitCard(Habit("2", "صلاة الفجر في وقتها", "🕌", 3, null), loading = false, onOpen = {}, onToggleCheckIn = {})
    }
}
