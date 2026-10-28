package os.abuyahya.habit.feature.groups.presentation.invite.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.invite_code
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.groups.presentation.invite.JoinProblem
import os.abuyahya.habit.feature.habits.presentation.form.components.FormLabel
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** A big, centered code field (always left to right), with the design's red box for errors. */
@Composable
fun JoinCodeField(code: String, problem: JoinProblem?, onChange: (String) -> Unit, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FormLabel(stringResource(Res.string.invite_code))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            val style = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.14.em, textAlign = TextAlign.Center, color = colors.onSurface)
            BasicTextField(
                value = code,
                onValueChange = onChange,
                singleLine = true,
                textStyle = style,
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    keyboardType = KeyboardType.Ascii,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Go,
                ),
                keyboardActions = KeyboardActions(onAny = { onDone() }),
                decorationBox = { inner ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .background(colors.surface, RoundedCornerShape(28.dp))
                            .border(1.5.dp, if (problem != null) colors.error else colors.outlineVariant, RoundedCornerShape(28.dp))
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (code.isEmpty()) Text("ABC-1234", style = style.copy(color = colors.onSurfaceVariant.copy(alpha = 0.5f)))
                        inner()
                    }
                },
            )
        }
        if (problem != null) {
            Row(
                Modifier.fillMaxWidth().background(colors.errorContainer, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HayyaIconImage(problem.icon, contentDescription = null, size = 20.dp, tint = colors.onErrorContainer)
                Text(stringResource(problem.resource), style = MaterialTheme.typography.bodyMedium, color = colors.onErrorContainer)
            }
        }
    }
}

@Preview
@Composable
private fun JoinCodeFieldPreview() = HayyaPreview { JoinCodeField("K7P-2Q", problem = null, onChange = {}, onDone = {}) }

@Preview
@Composable
private fun JoinCodeFieldFullArabicPreview() = HayyaPreview(Language.AR) { JoinCodeField("FUL-8888", JoinProblem.GroupFull, onChange = {}, onDone = {}) }
