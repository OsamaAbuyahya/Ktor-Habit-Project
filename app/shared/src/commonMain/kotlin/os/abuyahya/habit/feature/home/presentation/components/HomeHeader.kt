package os.abuyahya.habit.feature.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.preview.PreviewData
import os.abuyahya.habit.ui.theme.HayyaTheme

/** "Hi, Layla" over a big "Today", with a log out button at the end. */
@Composable
fun HomeHeader(userName: String, onLogout: () -> Unit, modifier: Modifier = Modifier) {
    val strings = HayyaTheme.strings
    Row(modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(strings.hello(userName), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(strings.today, style = MaterialTheme.typography.headlineMedium)
        }
        IconButton(onClick = onLogout, modifier = Modifier.size(48.dp)) {
            HayyaIconImage(HayyaIcon.Logout, contentDescription = strings.logOut, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview
@Composable
private fun HomeHeaderPreview() = HayyaPreview { HomeHeader(PreviewData.user.name, onLogout = {}) }

@Preview
@Composable
private fun HomeHeaderArabicPreview() = HayyaPreview(Language.AR) { HomeHeader(PreviewData.userAr.name, onLogout = {}) }
