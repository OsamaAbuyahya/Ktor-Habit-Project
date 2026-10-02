package os.abuyahya.habit.feature.habits.presentation.form.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.habit_preview
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.habits.presentation.today.components.HabitTile
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** A live preview at the top of the form: how the habit will look with the chosen icon, color and name. */
@Composable
fun HabitPreviewCard(name: String, emoji: String, color: Int, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    val hasName = name.isNotBlank()
    Row(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, shape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HabitTile(emoji = emoji, color = color, size = 56.dp)
        Text(
            if (hasName) name.trim() else stringResource(Res.string.habit_preview),
            style = MaterialTheme.typography.titleMedium,
            color = if (hasName) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview
@Composable
private fun HabitPreviewCardPreview() = HayyaPreview { HabitPreviewCard("Read 10 pages", "📖", 2) }

@Preview
@Composable
private fun HabitPreviewCardEmptyArabicPreview() = HayyaPreview(Language.AR) { HabitPreviewCard("", "🧘", 3) }
