package os.abuyahya.habit.feature.habits.presentation.today.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import os.abuyahya.habit.ui.preview.HayyaPreview

/** Pulsing grey cards while the first load runs. */
@Composable
fun TodaySkeleton(modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "alpha",
    )
    Column(modifier.fillMaxWidth().semantics { stateDescription = "Loading" }, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(80, 80, 80).forEach { height ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(height.dp)
                    .alpha(pulse)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(24.dp))
            )
        }
    }
}

@Preview
@Composable
private fun TodaySkeletonPreview() = HayyaPreview { TodaySkeleton() }
