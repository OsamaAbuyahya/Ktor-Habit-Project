package os.abuyahya.habit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import os.abuyahya.habit.ui.theme.HayyaTheme
import org.jetbrains.compose.resources.stringResource
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.back

/**
 * Every screen's frame: the blue top wash fading into the background, safe-area and keyboard insets (safeDrawing includes the keyboard),
 * and a snackbar host at the bottom.
 */
@Composable
fun HayyaScreen(
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable BoxScope.() -> Unit,
) {
    val washEnd = with(LocalDensity.current) { 340.dp.toPx() }
    val background = Brush.verticalGradient(
        colors = listOf(HayyaTheme.colors.topWash, MaterialTheme.colorScheme.background),
        startY = 0f,
        endY = washEnd,
    )
    Box(Modifier.fillMaxSize().background(background)) {
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            content()
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 24.dp),
                snackbar = { HayyaSnackbar(it) },
            )
        }
    }
}

/** The top row with a back arrow (it points the other way in Arabic), an optional title, and optional actions at the end. */
@Composable
fun BackBar(onBack: () -> Unit, title: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            HayyaIconImage(HayyaIcon.ArrowBack, contentDescription = stringResource(Res.string.back), tint = MaterialTheme.colorScheme.onSurface)
        }
        Text(
            title.orEmpty(),
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 4.dp),
        )
        actions()
    }
}

/** The design's soft card shadow. Use it with a shape and a surface background. */
fun Modifier.cardShadow(shape: Shape): Modifier = composed {
    shadow(18.dp, shape, ambientColor = HayyaTheme.colors.cardShadow, spotColor = HayyaTheme.colors.cardShadow)
}
