package os.abuyahya.habit.feature.habits.presentation.today.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import os.abuyahya.habit.ui.components.PrimaryButton
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import org.jetbrains.compose.resources.stringResource
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.create_first_habit
import habit_app.app.shared.generated.resources.empty_body
import habit_app.app.shared.generated.resources.empty_title

/** The design's "No habits yet" state: a tilted 🌱 tile, a short message, and one action. */
@Composable
fun TodayEmptyState(onCreateHabit: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .padding(bottom = 8.dp)
                .size(128.dp)
                .rotate(-6f)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(44.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("🌱", fontSize = 60.sp)
        }
        Text(stringResource(Res.string.empty_title), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            stringResource(Res.string.empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 280.dp),
        )
        PrimaryButton(
            text = stringResource(Res.string.create_first_habit),
            onClick = onCreateHabit,
            modifier = Modifier.padding(top = 8.dp).widthIn(max = 320.dp),
        )
    }
}

@Preview
@Composable
private fun TodayEmptyStatePreview() = HayyaPreview { TodayEmptyState(onCreateHabit = {}) }

@Preview
@Composable
private fun TodayEmptyStateArabicPreview() = HayyaPreview(Language.AR) { TodayEmptyState(onCreateHabit = {}) }
