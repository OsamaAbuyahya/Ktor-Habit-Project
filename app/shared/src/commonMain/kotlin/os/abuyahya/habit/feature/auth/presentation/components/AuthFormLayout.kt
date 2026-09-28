package os.abuyahya.habit.feature.auth.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import os.abuyahya.habit.ui.components.BackBar
import os.abuyahya.habit.ui.components.HayyaScreen
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** Shared frame of the sign-up and login forms: back arrow, title, subtitle, then the fields. */
@Composable
fun AuthFormLayout(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    content: @Composable ColumnScope.() -> Unit,
) {
    HayyaScreen(snackbarHostState) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            BackBar(onBack)
            Column(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(title, style = MaterialTheme.typography.headlineSmall)
                    Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                content()
            }
        }
    }
}

@Preview
@Composable
private fun AuthFormLayoutPreview() = HayyaPreview(padded = false) {
    AuthFormLayout("Create your account", "Takes less than a minute.", onBack = {}, remember { SnackbarHostState() }) {
        Text("Form fields go here")
    }
}

@Preview
@Composable
private fun AuthFormLayoutArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    AuthFormLayout("أنشئ حسابك", "لن يستغرق أكثر من دقيقة.", onBack = {}, remember { SnackbarHostState() }) {
        Text("الحقول هنا")
    }
}
