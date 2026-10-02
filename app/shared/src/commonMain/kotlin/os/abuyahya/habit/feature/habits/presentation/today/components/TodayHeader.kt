package os.abuyahya.habit.feature.habits.presentation.today.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.new_habit
import habit_app.app.shared.generated.resources.today
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.components.cardShadow
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** The date, a big "Today", and a round + button for a new habit. */
@Composable
fun TodayHeader(dateLabel: String, onNewHabit: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                dateLabel,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(stringResource(Res.string.today), style = MaterialTheme.typography.headlineMedium)
        }
        IconButton(
            onClick = onNewHabit,
            modifier = Modifier
                .size(52.dp)
                .cardShadow(CircleShape)
                .background(MaterialTheme.colorScheme.surface, CircleShape),
        ) {
            HayyaIconImage(HayyaIcon.Add, contentDescription = stringResource(Res.string.new_habit), size = 28.dp, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Preview
@Composable
private fun TodayHeaderPreview() = HayyaPreview { TodayHeader("Tuesday 30 September", onNewHabit = {}) }

@Preview
@Composable
private fun TodayHeaderArabicPreview() = HayyaPreview(Language.AR) { TodayHeader("الثلاثاء 30 سبتمبر", onNewHabit = {}) }
