package os.abuyahya.habit.feature.auth.presentation.welcome.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.components.StreakChip
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme
import org.jetbrains.compose.resources.stringResource
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.demo_group
import habit_app.app.shared.generated.resources.demo_status

private data class DemoMember(val en: String, val ar: String, val tile: Int, val done: Boolean)

private val demoMembers = listOf(
    DemoMember("Layla", "ليلى", 0, true),
    DemoMember("Omar", "عمر", 2, true),
    DemoMember("Noor", "نور", 4, true),
    DemoMember("Yousef", "يوسف", 1, false),
    DemoMember("Mariam", "مريم", 5, true),
)

/** The sample group card on the Welcome screen that shows what the app is about. It rises in once. */
@Composable
fun DemoGroupCard(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // Previews show the end state, so the card isn't invisible there.
    val rise = remember { Animatable(0f) }
    val inPreview = LocalInspectionMode.current
    LaunchedEffect(Unit) { if (inPreview) rise.snapTo(1f) else rise.animateTo(1f, tween(durationMillis = 600)) }

    Column(
        modifier = modifier
            .graphicsLayer {
                alpha = if (inPreview) 1f else rise.value
                translationY = if (inPreview) 0f else (1f - rise.value) * 20.dp.toPx()
            }
            .widthIn(max = 280.dp)
            .fillMaxWidth()
            .shadow(24.dp, RoundedCornerShape(28.dp), ambientColor = Color(0x24281409), spotColor = Color(0x24281409))
            .background(colors.surface, RoundedCornerShape(28.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.demo_group), style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp))
            StreakChip(streak = 5)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            demoMembers.forEach { member ->
                MemberAvatar(initial = (if (rtl) member.ar else member.en).take(1), tile = member.tile, done = member.done)
            }
        }
        Text(stringResource(Res.string.demo_status), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
    }
}

/** 40dp avatar with an initial, and a small check badge at the end corner when [done]. */
@Composable
private fun MemberAvatar(initial: String, tile: Int, done: Boolean) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.size(40.dp)) {
        Box(
            Modifier.size(40.dp).background(HayyaTheme.colors.habitTiles[tile], CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(initial, style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp))
        }
        if (done) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 3.dp, y = 3.dp)
                    .size(18.dp)
                    .background(colors.primary, CircleShape)
                    .border(2.dp, colors.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                HayyaIconImage(HayyaIcon.Check, contentDescription = null, size = 12.dp, tint = colors.onPrimary)
            }
        }
    }
}

@Preview
@Composable
private fun DemoGroupCardPreview() = HayyaPreview { DemoGroupCard() }

@Preview
@Composable
private fun DemoGroupCardArabicPreview() = HayyaPreview(Language.AR) { DemoGroupCard() }
