package os.abuyahya.habit.feature.habits.presentation.today.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.all_done_body
import habit_app.app.shared.generated.resources.all_done_title
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

/** The celebration when every habit is done: it rises in, and the 🎉 pops. */
@Composable
fun AllDoneCard(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(28.dp)
    val inPreview = LocalInspectionMode.current
    val rise = remember { Animatable(if (inPreview) 1f else 0f) }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        if (inPreview) return@LaunchedEffect
        rise.animateTo(1f, tween(500))
    }
    LaunchedEffect(Unit) {
        if (inPreview) return@LaunchedEffect
        pop.snapTo(0.86f)
        pop.animateTo(1f, keyframes {
            durationMillis = 600
            delayMillis = 100
            1.14f at 270 using FastOutSlowInEasing
        })
    }

    Box(
        modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = rise.value; translationY = (1f - rise.value) * 10.dp.toPx() }
            .shadow(14.dp, shape, ambientColor = MaterialTheme.colorScheme.primary, spotColor = MaterialTheme.colorScheme.primary)
            .clip(shape)
            .background(HayyaTheme.colors.doneGradient),
    ) {
        // Decoration from the design: a soft ring and two dots in the end corner.
        Box(Modifier.align(Alignment.TopEnd).offset(x = 30.dp, y = (-30).dp).size(120.dp).border(14.dp, Color.White.copy(alpha = 0.14f), CircleShape))
        Box(Modifier.align(Alignment.BottomEnd).padding(end = 40.dp, bottom = 18.dp).size(10.dp).background(Color.White.copy(alpha = 0.35f), CircleShape))
        Box(Modifier.align(Alignment.TopEnd).padding(end = 100.dp, top = 36.dp).size(6.dp).background(Color.White.copy(alpha = 0.5f), CircleShape))

        Column(Modifier.padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("🎉", fontSize = 42.sp, modifier = Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value })
            Text(
                stringResource(Res.string.all_done_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
            Text(stringResource(Res.string.all_done_body), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), color = Color.White)
        }
    }
}

@Preview
@Composable
private fun AllDoneCardPreview() = HayyaPreview { AllDoneCard() }

@Preview
@Composable
private fun AllDoneCardArabicPreview() = HayyaPreview(Language.AR) { AllDoneCard() }
