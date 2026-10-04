package os.abuyahya.habit.feature.habits.presentation.today.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.done_of_today
import habit_app.app.shared.generated.resources.start_nudge
import habit_app.app.shared.generated.resources.to_go
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

/** The blue card at the top: "2 of 4 done today", an encouraging line, and one bar per habit. */
@Composable
fun TodaySummaryCard(done: Int, total: Int, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(26.dp)
    val left = total - done
    Column(
        modifier
            .fillMaxWidth()
            .shadow(14.dp, shape, ambientColor = MaterialTheme.colorScheme.primary, spotColor = MaterialTheme.colorScheme.primary)
            .background(HayyaTheme.colors.doneGradient, shape)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(Res.string.done_of_today, done, total),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                color = Color.White,
            )
            Text(
                if (done == 0) stringResource(Res.string.start_nudge) else pluralStringResource(Res.plurals.to_go, left, left),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
            )
        }
        Row(
            Modifier.semantics { progressBarRangeInfo = ProgressBarRangeInfo(done.toFloat(), 0f..total.toFloat()) },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(total) { index ->
                val color by animateColorAsState(if (index < done) Color.White else Color.White.copy(alpha = 0.32f), label = "segment")
                Box(Modifier.weight(1f).height(8.dp).background(color, RoundedCornerShape(4.dp)))
            }
        }
    }
}

@Preview
@Composable
private fun TodaySummaryCardPreview() = HayyaPreview {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TodaySummaryCard(done = 0, total = 4)
        TodaySummaryCard(done = 2, total = 4)
        TodaySummaryCard(done = 3, total = 4)
    }
}

@Preview
@Composable
private fun TodaySummaryCardArabicPreview() = HayyaPreview(Language.AR) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TodaySummaryCard(done = 1, total = 3) // "two left": Arabic's dual form
        TodaySummaryCard(done = 1, total = 5) // 4 left: the 3–10 form
    }
}
