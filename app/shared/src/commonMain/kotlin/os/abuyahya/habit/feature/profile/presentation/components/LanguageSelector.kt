package os.abuyahya.habit.feature.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.language
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** English | العربية. Each option is written in its own language, so anyone can find theirs. */
@Composable
fun LanguageSelector(selected: Language, onPick: (Language) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(Res.string.language), style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp))
        Row(
            Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerHigh, RoundedCornerShape(16.dp))
                .padding(4.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(Language.EN to "English", Language.AR to "العربية").forEach { (language, label) ->
                val isSelected = language == selected
                val shape = RoundedCornerShape(12.dp)
                Box(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .then(if (isSelected) Modifier.shadow(2.dp, shape) else Modifier)
                        .clip(shape)
                        .background(if (isSelected) colors.surface else Color.Transparent)
                        .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onPick(language) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                        color = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun LanguageSelectorPreview() = HayyaPreview { LanguageSelector(Language.EN, onPick = {}) }

@Preview
@Composable
private fun LanguageSelectorArabicPreview() = HayyaPreview(Language.AR) { LanguageSelector(Language.AR, onPick = {}) }
