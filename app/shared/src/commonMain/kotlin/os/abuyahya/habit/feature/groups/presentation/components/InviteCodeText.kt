package os.abuyahya.habit.feature.groups.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import os.abuyahya.habit.ui.components.dashedBorder
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** An invite code in a dashed box, spaced out and always left to right (codes never mirror). */
@Composable
fun InviteCodeText(code: String, fontSize: TextUnit = 34.sp, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            code,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.14.em,
            maxLines = 1,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = modifier
                .dashedBorder(MaterialTheme.colorScheme.outline, 2.dp, 14.dp)
                .padding(horizontal = 18.dp, vertical = 10.dp),
        )
    }
}

@Preview
@Composable
private fun InviteCodeTextPreview() = HayyaPreview { InviteCodeText("K7P-2QXM") }

@Preview
@Composable
private fun InviteCodeTextArabicPreview() = HayyaPreview(Language.AR) { InviteCodeText("K7P-2QXM", fontSize = 22.sp) }
