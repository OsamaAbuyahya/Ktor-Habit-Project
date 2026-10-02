package os.abuyahya.habit.feature.profile.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.account
import habit_app.app.shared.generated.resources.app_version
import habit_app.app.shared.generated.resources.log_out
import habit_app.app.shared.generated.resources.preferences
import habit_app.app.shared.generated.resources.profile
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import os.abuyahya.habit.feature.profile.presentation.components.LanguageSelector
import os.abuyahya.habit.feature.profile.presentation.components.ProfileCard
import os.abuyahya.habit.feature.profile.presentation.components.ProfileRow
import os.abuyahya.habit.feature.profile.presentation.components.ProfileSection
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaScreen
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

private const val APP_VERSION = "1.0"

@Composable
fun ProfileRoute(viewModel: ProfileViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProfileScreen(state, viewModel::onIntent)
}

/**
 * Name and email, language, and log out.
 * Coming later: daily reminder settings (M5), delete account (M7).
 */
@Composable
fun ProfileScreen(state: ProfileState, onIntent: (ProfileIntent) -> Unit) {
    HayyaScreen {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(Res.string.profile), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(horizontal = 4.dp))

            ProfileCard(state.name, state.email)

            ProfileSection(stringResource(Res.string.preferences)) {
                LanguageSelector(state.language, onPick = { onIntent(ProfileIntent.LanguagePicked(it)) })
            }

            ProfileSection(stringResource(Res.string.account)) {
                ProfileRow(HayyaIcon.Logout, stringResource(Res.string.log_out), onClick = { onIntent(ProfileIntent.Logout) })
            }

            Text(
                stringResource(Res.string.app_version, APP_VERSION),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            )
        }
    }
}

@Preview
@Composable
private fun ProfileScreenPreview() = HayyaPreview(padded = false) {
    ProfileScreen(ProfileState("Layla Hassan", "layla@example.com", Language.EN), onIntent = {})
}

@Preview
@Composable
private fun ProfileScreenArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    ProfileScreen(ProfileState("ليلى حسن", "layla@example.com", Language.AR), onIntent = {})
}
