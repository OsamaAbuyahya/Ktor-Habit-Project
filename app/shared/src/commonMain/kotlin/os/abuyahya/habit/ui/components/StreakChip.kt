package os.abuyahya.habit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** 🔥 and a number, the design's StreakBadge. Numbers are never mirrored. */
@Composable
fun StreakChip(streak: Int, modifier: Modifier = Modifier) {
    Row(
        modifier
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("🔥", style = MaterialTheme.typography.labelMedium)
        Text(streak.toString(), style = MaterialTheme.typography.labelMedium)
    }
}

@Preview
@Composable
private fun StreakChipPreview() = HayyaPreview { StreakChip(streak = 12) }

@Preview
@Composable
private fun StreakChipArabicPreview() = HayyaPreview(Language.AR) { StreakChip(streak = 12) }
