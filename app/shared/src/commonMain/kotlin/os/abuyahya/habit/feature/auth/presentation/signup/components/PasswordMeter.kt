package os.abuyahya.habit.feature.auth.presentation.signup.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import os.abuyahya.habit.feature.auth.presentation.signup.PasswordStrength
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme
import org.jetbrains.compose.resources.stringResource
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.password_okay
import habit_app.app.shared.generated.resources.password_strong
import habit_app.app.shared.generated.resources.password_weak

/** Four bars and a label under the password field: Weak (red), Okay (amber), Strong (green). */
@Composable
fun PasswordMeter(strength: PasswordStrength, modifier: Modifier = Modifier) {
    val color = when (strength) {
        PasswordStrength.Weak -> MaterialTheme.colorScheme.error
        PasswordStrength.Okay -> HayyaTheme.colors.warning
        PasswordStrength.Strong -> HayyaTheme.colors.success
    }
    val label = when (strength) {
        PasswordStrength.Weak -> stringResource(Res.string.password_weak)
        PasswordStrength.Okay -> stringResource(Res.string.password_okay)
        PasswordStrength.Strong -> stringResource(Res.string.password_strong)
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(4) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(
                            if (index < strength.bars) color else MaterialTheme.colorScheme.surfaceContainerHigh,
                            RoundedCornerShape(2.dp),
                        )
                )
            }
        }
        // Color alone never carries meaning: the label says it too.
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Preview
@Composable
private fun PasswordMeterPreview() = HayyaPreview {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PasswordStrength.entries.forEach { PasswordMeter(it) }
    }
}

@Preview
@Composable
private fun PasswordMeterArabicPreview() = HayyaPreview(Language.AR) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PasswordStrength.entries.forEach { PasswordMeter(it) }
    }
}
