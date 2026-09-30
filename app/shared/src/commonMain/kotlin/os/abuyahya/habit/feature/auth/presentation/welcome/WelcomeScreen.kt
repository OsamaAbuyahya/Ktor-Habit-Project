package os.abuyahya.habit.feature.auth.presentation.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import os.abuyahya.habit.feature.auth.presentation.welcome.components.DemoGroupCard
import os.abuyahya.habit.feature.auth.presentation.welcome.components.LanguageButton
import os.abuyahya.habit.ui.components.HayyaScreen
import os.abuyahya.habit.ui.components.PrimaryButton
import os.abuyahya.habit.ui.components.SecondaryButton
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import org.jetbrains.compose.resources.stringResource
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.app_name
import habit_app.app.shared.generated.resources.log_in
import habit_app.app.shared.generated.resources.sign_up
import habit_app.app.shared.generated.resources.tagline
import habit_app.app.shared.generated.resources.welcome_body

@Composable
fun WelcomeScreen(
    onToggleLanguage: () -> Unit,
    onSignUp: () -> Unit,
    onLogIn: () -> Unit,
) {
    HayyaScreen {
        // Fills the screen on tall phones (the card area takes the extra space) and scrolls on small ones.
        BoxWithConstraints(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    LanguageButton(onClick = onToggleLanguage)
                }

                Box(Modifier.fillMaxWidth().weight(1f).heightIn(min = 210.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(230.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape))
                    DemoGroupCard()
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(Res.string.app_name),
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 36.sp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(stringResource(Res.string.tagline), style = MaterialTheme.typography.headlineSmall)
                    Text(stringResource(Res.string.welcome_body), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PrimaryButton(text = stringResource(Res.string.sign_up), onClick = onSignUp)
                    SecondaryButton(text = stringResource(Res.string.log_in), onClick = onLogIn)
                }
            }
        }
    }
}

@Preview
@Composable
private fun WelcomeScreenPreview() = HayyaPreview(padded = false) {
    WelcomeScreen(onToggleLanguage = {}, onSignUp = {}, onLogIn = {})
}

@Preview
@Composable
private fun WelcomeScreenArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    WelcomeScreen(onToggleLanguage = {}, onSignUp = {}, onLogIn = {})
}
