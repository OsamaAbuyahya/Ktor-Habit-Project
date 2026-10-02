package os.abuyahya.habit.feature.habits.presentation.form.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.icon
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.habits.presentation.form.HabitEmojis
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** The habit's icon: 8 emojis in two rows. The chosen one gets a primary border. */
@Composable
fun EmojiPicker(selected: String, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FormLabel(stringResource(Res.string.icon))
        HabitEmojis.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { emoji ->
                    val isSelected = emoji == selected
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(shape)
                            .background(if (isSelected) colors.primaryContainer else colors.surfaceContainerHigh)
                            .border(2.dp, if (isSelected) colors.primary else Color.Transparent, shape)
                            .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onPick(emoji) }),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(emoji, fontSize = 24.sp)
                    }
                }
            }
        }
    }
}

/** A small grey label above a form section, like "Icon" or "Color". */
@Composable
fun FormLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun EmojiPickerPreview() = HayyaPreview { EmojiPicker(selected = "📖", onPick = {}) }

@Preview
@Composable
private fun EmojiPickerArabicPreview() = HayyaPreview(Language.AR) { EmojiPicker(selected = "🕌", onPick = {}) }
