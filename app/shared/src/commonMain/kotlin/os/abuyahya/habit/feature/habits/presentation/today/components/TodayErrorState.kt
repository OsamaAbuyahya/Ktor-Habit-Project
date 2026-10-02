package os.abuyahya.habit.feature.habits.presentation.today.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.error_calm
import habit_app.app.shared.generated.resources.load_error
import habit_app.app.shared.generated.resources.offline_body
import habit_app.app.shared.generated.resources.try_again
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.components.Banner
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** Shown when the habits couldn't load: what happened, a calm "your streaks are safe", and Try again. */
@Composable
fun TodayErrorState(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Banner(
            icon = HayyaIcon.CloudOff,
            title = stringResource(Res.string.load_error),
            body = stringResource(Res.string.offline_body),
            containerColor = colors.errorContainer,
            contentColor = colors.onErrorContainer,
        )
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(104.dp).background(colors.surfaceContainerHigh, RoundedCornerShape(36.dp)), contentAlignment = Alignment.Center) {
                Text("☁️", fontSize = 48.sp)
            }
            Text(
                stringResource(Res.string.error_calm),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 260.dp),
            )
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier.heightIn(min = 52.dp),
                shape = CircleShape,
                border = BorderStroke(1.5.dp, colors.outline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
            ) {
                HayyaIconImage(HayyaIcon.Refresh, contentDescription = null, size = 20.dp)
                Text(stringResource(Res.string.try_again), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Preview
@Composable
private fun TodayErrorStatePreview() = HayyaPreview { TodayErrorState(onRetry = {}) }

@Preview
@Composable
private fun TodayErrorStateArabicPreview() = HayyaPreview(Language.AR) { TodayErrorState(onRetry = {}) }
