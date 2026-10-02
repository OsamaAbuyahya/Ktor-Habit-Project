package os.abuyahya.habit.feature.habits.presentation.form.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.color
import habit_app.app.shared.generated.resources.color_amber
import habit_app.app.shared.generated.resources.color_blue
import habit_app.app.shared.generated.resources.color_pink
import habit_app.app.shared.generated.resources.color_tangerine
import habit_app.app.shared.generated.resources.color_teal
import habit_app.app.shared.generated.resources.color_violet
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

private val colorNames = listOf(
    Res.string.color_tangerine, Res.string.color_teal, Res.string.color_blue,
    Res.string.color_violet, Res.string.color_pink, Res.string.color_amber,
)

/** The habit's color: 6 circles. The chosen one gets a dark ring and a check, so color isn't the only signal. */
@Composable
fun ColorPicker(selected: Int, onPick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val swatches = HayyaTheme.colors.habitSwatches
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FormLabel(stringResource(Res.string.color))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            swatches.forEachIndexed { index, swatch ->
                val isSelected = index == selected
                val name = stringResource(colorNames[index])
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(2.dp, if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent, CircleShape)
                        .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onPick(index) })
                        .semantics { contentDescription = name }
                        .padding(3.dp),
                ) {
                    Box(Modifier.fillMaxSize().background(swatch, CircleShape), contentAlignment = Alignment.Center) {
                        if (isSelected) HayyaIconImage(HayyaIcon.Check, contentDescription = null, size = 20.dp, tint = Color.White)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ColorPickerPreview() = HayyaPreview { ColorPicker(selected = 2, onPick = {}) }

@Preview
@Composable
private fun ColorPickerArabicPreview() = HayyaPreview(Language.AR) { ColorPicker(selected = 0, onPick = {}) }
