package os.abuyahya.habit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import os.abuyahya.habit.ui.theme.HayyaTheme

private val FieldShape = RoundedCornerShape(16.dp)

/**
 * The Hayya text field: label above, 56dp box, primary border and glow when focused, red when [error] is set.
 *
 * [forceLtr] keeps emails and passwords left-to-right even in Arabic, as the design asks.
 * [password]: pass the current visibility and a toggle to get the eye button.
 */
@Composable
fun HayyaTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    forceLtr: Boolean = false,
    password: PasswordToggle? = null,
    labelTrailing: (@Composable () -> Unit)? = null,
    below: @Composable () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor = when {
        error != null -> colors.error
        focused -> colors.primary
        else -> colors.outlineVariant
    }
    val textStyle = MaterialTheme.typography.bodyLarge.copy(
        color = colors.onSurface,
        textDirection = if (forceLtr) TextDirection.Ltr else TextDirection.Content,
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium),
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            labelTrailing?.invoke()
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = textStyle,
            cursorBrush = SolidColor(colors.primary),
            interactionSource = interaction,
            visualTransformation = if (password != null && !password.visible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (password != null) KeyboardType.Password else keyboardType,
                imeAction = imeAction,
                autoCorrectEnabled = password == null && keyboardType == KeyboardType.Text,
            ),
            keyboardActions = KeyboardActions(onAny = { onImeAction() }),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { if (error != null) error(error) },
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .focusGlow(if (focused) HayyaTheme.colors.focusRing else null)
                        .clip(FieldShape)
                        .background(colors.surface)
                        .border(1.5.dp, borderColor, FieldShape)
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(start = 16.dp, end = if (password != null) 4.dp else 16.dp),
                ) {
                    Row(Modifier.fillMaxWidth().align(Alignment.CenterStart), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            if (value.isEmpty() && placeholder != null) {
                                Text(placeholder, style = textStyle, color = colors.onSurfaceVariant.copy(alpha = 0.7f))
                            }
                            inner()
                        }
                        if (password != null) {
                            IconButton(onClick = password.onToggle, modifier = Modifier.size(48.dp)) {
                                HayyaIconImage(
                                    icon = if (password.visible) HayyaIcon.VisibilityOff else HayyaIcon.Visibility,
                                    contentDescription = password.contentDescription,
                                    tint = colors.onSurfaceVariant,
                                    size = 22.dp,
                                )
                            }
                        }
                    }
                }
            },
        )
        if (error != null) FieldErrorText(error)
        below()
    }
}

data class PasswordToggle(
    val visible: Boolean,
    val onToggle: () -> Unit,
    val contentDescription: String,
)

@Composable
fun FieldErrorText(message: String, trailing: @Composable () -> Unit = {}) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
        HayyaIconImage(HayyaIcon.Error, contentDescription = null, size = 18.dp, tint = MaterialTheme.colorScheme.error)
        Column {
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            trailing()
        }
    }
}

/** A 4dp ring drawn just outside the field, like the design's focus `box-shadow`. It doesn't change the layout. */
private fun Modifier.focusGlow(color: Color?): Modifier = if (color == null) this else drawBehind {
    val width = 4.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(-width / 2, -width / 2),
        size = Size(size.width + width, size.height + width),
        cornerRadius = CornerRadius(16.dp.toPx() + width / 2),
        style = Stroke(width),
    )
}
