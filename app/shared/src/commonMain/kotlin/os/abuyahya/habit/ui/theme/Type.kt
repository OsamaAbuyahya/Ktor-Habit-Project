package os.abuyahya.habit.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.readex_pro
import org.jetbrains.compose.resources.Font

/** Readex Pro covers Latin and Arabic in one variable font; each weight below picks a point on its weight axis. */
@Composable
private fun readexPro() = FontFamily(
    Font(Res.font.readex_pro, FontWeight.Normal),
    Font(Res.font.readex_pro, FontWeight.Medium),
    Font(Res.font.readex_pro, FontWeight.SemiBold),
    Font(Res.font.readex_pro, FontWeight.Bold),
)

/** Same sizes in both languages; Arabic gets more line height. All sizes are sp, so they follow the system font size. */
@Composable
internal fun hayyaTypography(rtl: Boolean): Typography {
    val family = readexPro()
    fun style(size: Int, lineHeightEn: Int, lineHeightAr: Int, weight: FontWeight) = TextStyle(
        fontFamily = family,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = (if (rtl) lineHeightAr else lineHeightEn).sp,
    )
    return Typography(
        displaySmall = style(34, 40, 52, FontWeight.Bold),
        headlineMedium = style(32, 38, 48, FontWeight.Bold),
        headlineSmall = style(26, 32, 40, FontWeight.SemiBold),
        titleLarge = style(22, 28, 34, FontWeight.SemiBold),
        titleMedium = style(17, 22, 26, FontWeight.SemiBold),
        bodyLarge = style(16, 24, 26, FontWeight.Normal),
        bodyMedium = style(14, 20, 22, FontWeight.Normal),
        bodySmall = style(13, 18, 20, FontWeight.Normal),
        labelLarge = style(16, 20, 24, FontWeight.SemiBold),
        labelMedium = style(13, 16, 20, FontWeight.SemiBold),
        labelSmall = style(12, 16, 18, FontWeight.SemiBold),
    )
}
