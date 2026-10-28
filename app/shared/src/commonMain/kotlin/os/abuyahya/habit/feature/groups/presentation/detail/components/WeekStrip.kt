package os.abuyahya.habit.feature.groups.presentation.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.member_done
import habit_app.app.shared.generated.resources.member_not_yet
import habit_app.app.shared.generated.resources.this_week
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.groups.domain.GroupDay
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.components.cardShadow
import os.abuyahya.habit.ui.components.dashedBorder
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.i18n.weekdayLabel
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

/**
 * Seven circles, one per day: filled with ✓ when everyone checked in, a solid ring with "1/2" for today
 * (still open), a dashed ring for missed days. Oldest on the start side, like reading a week.
 */
@Composable
fun WeekStrip(days: List<GroupDay>, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val language = HayyaTheme.language
    val shape = RoundedCornerShape(24.dp)
    val doneLabel = stringResource(Res.string.member_done)
    val notYetLabel = stringResource(Res.string.member_not_yet)
    Column(
        modifier.fillMaxWidth().cardShadow(shape).background(colors.surface, shape).padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            stringResource(Res.string.this_week),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            days.forEachIndexed { index, day ->
                val isToday = index == days.lastIndex
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val circle = Modifier.size(38.dp).semantics { contentDescription = if (day.everyoneDone) doneLabel else notYetLabel }
                    Box(
                        when {
                            day.everyoneDone -> circle.background(colors.primary, CircleShape)
                            isToday -> circle.border(2.dp, colors.primary, CircleShape)
                            else -> circle.dashedBorder(colors.outline, 2.dp, 19.dp)
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            day.everyoneDone -> HayyaIconImage(HayyaIcon.Check, contentDescription = null, size = 20.dp, tint = colors.onPrimary)
                            // Numbers read left to right in both languages.
                            isToday -> Text("${day.doneCount}/${day.memberCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        weekdayLabel(day.date, language),
                        fontSize = 11.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (isToday) colors.onSurface else colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private val previewWeek = listOf(
    GroupDay("2026-10-22", 2, 2), GroupDay("2026-10-23", 2, 2), GroupDay("2026-10-24", 1, 2), GroupDay("2026-10-25", 2, 2),
    GroupDay("2026-10-26", 2, 2), GroupDay("2026-10-27", 2, 2), GroupDay("2026-10-28", 1, 2),
)

@Preview
@Composable
private fun WeekStripPreview() = HayyaPreview { WeekStrip(previewWeek) }

@Preview
@Composable
private fun WeekStripArabicPreview() = HayyaPreview(Language.AR) { WeekStrip(previewWeek) }
