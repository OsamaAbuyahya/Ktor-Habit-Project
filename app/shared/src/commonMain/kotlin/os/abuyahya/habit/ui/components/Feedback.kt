package os.abuyahya.habit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import os.abuyahya.habit.ui.theme.HayyaTheme
import org.jetbrains.compose.resources.stringResource
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.offline_body
import habit_app.app.shared.generated.resources.offline_title

/** A full-width message box, for example "You're offline". */
@Composable
fun Banner(
    icon: HayyaIcon,
    title: String,
    body: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor, MaterialTheme.shapes.medium)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HayyaIconImage(icon, contentDescription = null, size = 22.dp, tint = contentColor, modifier = Modifier.padding(top = 1.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = MaterialTheme.typography.labelLarge.fontSize), color = contentColor)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = contentColor)
        }
    }
}

@Composable
fun OfflineBanner(modifier: Modifier = Modifier) {
    Banner(
        icon = HayyaIcon.WifiOff,
        title = stringResource(Res.string.offline_title),
        body = stringResource(Res.string.offline_body),
        containerColor = HayyaTheme.colors.warningContainer,
        contentColor = HayyaTheme.colors.onWarningContainer,
        modifier = modifier,
    )
}

/** The dark pill snackbar from the design. */
@Composable
fun HayyaSnackbar(data: SnackbarData, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .shadow(12.dp, RoundedCornerShape(28.dp))
            .background(colors.inverseSurface, RoundedCornerShape(28.dp))
            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            data.visuals.message,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, fontSize = MaterialTheme.typography.bodyLarge.fontSize * 0.94f),
            color = colors.inverseOnSurface,
            modifier = Modifier.weight(1f).padding(vertical = 10.dp),
        )
        data.visuals.actionLabel?.let { label ->
            TextButton(onClick = data::performAction, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(label, color = colors.inversePrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}
