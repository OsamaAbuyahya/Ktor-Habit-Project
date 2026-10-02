package os.abuyahya.habit.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import os.abuyahya.habit.ui.i18n.AppLocale
import os.abuyahya.habit.ui.i18n.Language

/** 4dp grid. Screen margin is `xl` (24) on forms and 20 on lists. */
@Immutable
data class HayyaSpacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 48.dp,
)

internal val HayyaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp), // tags
    small = RoundedCornerShape(12.dp), // chips, status pills
    medium = RoundedCornerShape(16.dp), // fields, tiles, banners
    large = RoundedCornerShape(24.dp), // cards
    extraLarge = RoundedCornerShape(28.dp), // dialogs, nav, hero cards, pill buttons
)

private val LocalHayyaColors = staticCompositionLocalOf { HayyaColors() }
private val LocalHayyaSpacing = staticCompositionLocalOf { HayyaSpacing() }
private val LocalLanguage = staticCompositionLocalOf { Language.EN }

/** The Hayya tokens that don't fit in [MaterialTheme]. */
object HayyaTheme {
    val colors: HayyaColors
        @Composable @ReadOnlyComposable get() = LocalHayyaColors.current
    val spacing: HayyaSpacing
        @Composable @ReadOnlyComposable get() = LocalHayyaSpacing.current
    /** The app's current language, for things that aren't string resources (like formatted dates). */
    val language: Language
        @Composable @ReadOnlyComposable get() = LocalLanguage.current
}

/** Applies colors, type, shapes, the texts' language and layout direction (RTL for Arabic) for [language]. */
@Composable
fun HayyaTheme(language: Language, content: @Composable () -> Unit) {
    val rtl = language == Language.AR
    AppLocale(language) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            LocalHayyaColors provides HayyaColors(),
            LocalHayyaSpacing provides HayyaSpacing(),
            LocalLanguage provides language,
        ) {
            MaterialTheme(
                colorScheme = HayyaLightColors,
                typography = hayyaTypography(rtl),
                shapes = HayyaShapes,
                content = content,
            )
        }
    }
}
