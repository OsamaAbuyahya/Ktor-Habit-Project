package os.abuyahya.habit.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import os.abuyahya.habit.api.UserDto
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.theme.HayyaTheme

/** Wraps a preview in the Hayya theme. Use [Language.AR] to check the RTL layout. */
@Composable
fun HayyaPreview(
    language: Language = Language.EN,
    padded: Boolean = true,
    content: @Composable () -> Unit,
) {
    HayyaTheme(language) {
        Box(
            Modifier
                .background(MaterialTheme.colorScheme.background)
                .then(if (padded) Modifier.padding(16.dp) else Modifier)
        ) {
            content()
        }
    }
}

/** Sample data for previews. */
object PreviewData {
    val user = UserDto(id = "preview", name = "Layla Hassan", email = "layla@example.com")
    val userAr = UserDto(id = "preview", name = "ليلى حسن", email = "layla@example.com")
}
