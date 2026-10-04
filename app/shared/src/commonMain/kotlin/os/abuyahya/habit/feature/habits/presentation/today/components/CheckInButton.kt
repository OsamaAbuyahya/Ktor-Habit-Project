package os.abuyahya.habit.feature.habits.presentation.today.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

/**
 * The big round check-in button: not done (grey ring), loading (spinner), done (blue gradient with a white check).
 * When it turns done, it pops (0.86 → 1.14 → 1) and a ring bursts outward, like in the design.
 */
@Composable
fun CheckInButton(
    done: Boolean,
    loading: Boolean,
    contentDescription: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val scale = remember { Animatable(1f) }
    val burst = remember { Animatable(0f) }

    // Animate only when it changes to done while on screen, not for habits that load already done.
    var wasDone by remember { mutableStateOf(done) }
    LaunchedEffect(done) {
        if (done && !wasDone) {
            launchCelebration(scale, burst)
        }
        wasDone = done
    }

    val shape = CircleShape
    Box(
        modifier
            .size(64.dp)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .drawBehind {
                // The ring burst: grows from 0.85x to 1.55x while fading out.
                if (burst.value > 0f) {
                    val progress = burst.value
                    drawCircle(
                        color = colors.primary.copy(alpha = 0.9f * (1f - progress)),
                        radius = size.minDimension / 2 * (0.85f + 0.7f * progress),
                        style = Stroke(width = 3.dp.toPx()),
                    )
                }
            }
            .then(if (done) Modifier.shadow(8.dp, shape, ambientColor = colors.primary, spotColor = colors.primary) else Modifier)
            .clip(shape)
            .then(
                when {
                    done -> Modifier.background(HayyaTheme.colors.doneGradient)
                    loading -> Modifier.background(colors.primaryContainer)
                    else -> Modifier.background(colors.surfaceContainerHigh).border(2.dp, colors.outline, shape)
                }
            )
            .toggleable(
                value = done,
                enabled = !loading,
                role = Role.Checkbox,
                onValueChange = {
                    if (!done) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggle()
                },
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(24.dp), color = colors.primary, strokeWidth = 3.dp)
        } else {
            HayyaIconImage(
                HayyaIcon.Check,
                contentDescription = null,
                size = 34.dp,
                tint = if (done) Color.White else colors.onSurfaceVariant,
            )
        }
    }
}

private suspend fun launchCelebration(scale: Animatable<Float, *>, burst: Animatable<Float, *>) {
    coroutineScope {
        launch {
            scale.snapTo(0.86f)
            scale.animateTo(1f, keyframes {
                durationMillis = 450
                1.14f at 200 using FastOutSlowInEasing
            })
        }
        launch {
            burst.snapTo(0.01f)
            burst.animateTo(1f, tween(600, easing = LinearOutSlowInEasing))
            burst.snapTo(0f)
        }
    }
}

@Preview
@Composable
private fun CheckInButtonPreview() = HayyaPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
        CheckInButton(done = false, loading = false, contentDescription = "Check in", onToggle = {})
        CheckInButton(done = false, loading = true, contentDescription = "Check in", onToggle = {})
        CheckInButton(done = true, loading = false, contentDescription = "Undo check-in", onToggle = {})
    }
}
