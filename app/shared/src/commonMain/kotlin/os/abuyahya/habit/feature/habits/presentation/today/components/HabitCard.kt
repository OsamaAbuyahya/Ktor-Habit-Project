package os.abuyahya.habit.feature.habits.presentation.today.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.reminder_at
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.components.cardShadow
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

/**
 * One habit on the Today screen: colored emoji tile, name, and reminder time. Tapping opens edit.
 * M3 adds the check-in button and the streak here.
 */
@Composable
fun HabitCard(habit: Habit, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .background(MaterialTheme.colorScheme.surface, shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .heightIn(min = 72.dp)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HabitTile(emoji = habit.emoji, color = habit.color)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(habit.name, style = MaterialTheme.typography.titleMedium)
            habit.reminderTime?.let { time ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    HayyaIconImage(HayyaIcon.Schedule, contentDescription = null, size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        stringResource(Res.string.reminder_at, time),
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Content),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** The rounded square with the habit's emoji on its color. */
@Composable
fun HabitTile(emoji: String, color: Int, size: androidx.compose.ui.unit.Dp = 52.dp, modifier: Modifier = Modifier) {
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
        HabitCard(Habit("1", "Read 10 pages", "📖", 2, "21:00"), onClick = {})
        HabitCard(Habit("2", "Drink 8 glasses of water", "💧", 1, null), onClick = {})
    }
}

@Preview
@Composable
private fun HabitCardArabicPreview() = HayyaPreview(Language.AR) {
    HabitCard(Habit("1", "صلاة الفجر في وقتها", "🕌", 3, "04:25"), onClick = {})
}
