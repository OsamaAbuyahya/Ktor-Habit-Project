package os.abuyahya.habit.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Values from the Hayya design system ("Design System.dc.html"). v1 ships light mode only.
internal val HayyaLightColors = lightColorScheme(
    primary = Color(0xFF2A6FDB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFB),
    onPrimaryContainer = Color(0xFF174A9C),
    background = Color(0xFFF4F8FC),
    onBackground = Color(0xFF18222E),
    surface = Color.White,
    onSurface = Color(0xFF18222E),
    surfaceContainerHigh = Color(0xFFEDF3FA),
    onSurfaceVariant = Color(0xFF5A6878),
    outline = Color(0xFFC5D3E3),
    outlineVariant = Color(0xFFE1E9F2),
    error = Color(0xFFC4314B),
    onError = Color.White,
    errorContainer = Color(0xFFFDE7EA),
    onErrorContainer = Color(0xFF6B0F20),
    inverseSurface = Color(0xFF18222E),
    inverseOnSurface = Color(0xFFF4F8FC),
    inversePrimary = Color(0xFF8DB8FF),
)

/** Colors Material 3 doesn't have a role for. Read them with `HayyaTheme.colors`. */
@Immutable
data class HayyaColors(
    val success: Color = Color(0xFF1D7A4B),
    val successContainer: Color = Color(0xFFD9F2E3),
    val warning: Color = Color(0xFF8A5A00),
    val warningContainer: Color = Color(0xFFFFF1D2),
    val onWarningContainer: Color = Color(0xFF4A3200),
    /** The soft glow around a focused text field. */
    val focusRing: Color = Color(0x2E2A6FDB),
    /** The light blue wash at the top of every screen. */
    val topWash: Color = Color(0xFFDCEBFB),
    val doneGradient: Brush = Brush.linearGradient(listOf(Color(0xFF3A7BE6), Color(0xFF1F5FC4))),
    /** Habit tile backgrounds the user can pick: Tangerine, Teal, Blue, Violet, Pink, Amber. */
    val habitTiles: List<Color> = listOf(
        Color(0xFFFFE7DC), Color(0xFFDBF2EC), Color(0xFFDCEBFB),
        Color(0xFFEAE4FC), Color(0xFFFFE0EC), Color(0xFFFFF1D2),
    ),
    /** The strong version of each habit color, for the color picker. Same order as [habitTiles]. */
    val habitSwatches: List<Color> = listOf(
        Color(0xFFE0622F), Color(0xFF1E9C8A), Color(0xFF2A6FDB),
        Color(0xFF7B5CE0), Color(0xFFD8467E), Color(0xFFC98A00),
    ),
    /** Soft card shadow color (design: 0 4 18, 7%). */
    val cardShadow: Color = Color(0x12143250),
)
