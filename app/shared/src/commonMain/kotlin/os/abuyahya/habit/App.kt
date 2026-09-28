package os.abuyahya.habit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import os.abuyahya.habit.feature.auth.domain.SessionState
import os.abuyahya.habit.feature.home.presentation.HomeScreen
import os.abuyahya.habit.navigation.AuthNavHost
import os.abuyahya.habit.ui.theme.HayyaTheme

/** The root: picks the language and shows the logged-out flow or the home screen, based on the session. */
@Composable
fun App(viewModel: AppViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    HayyaTheme(state.language) {
        when (val session = state.session) {
            // Usually a few milliseconds: reading the saved token from storage.
            SessionState.Restoring -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
            SessionState.LoggedOut -> AuthNavHost(
                onToggleLanguage = { viewModel.onIntent(AppIntent.ToggleLanguage) },
            )
            is SessionState.LoggedIn -> HomeScreen(
                user = session.user,
                onLogout = { viewModel.onIntent(AppIntent.Logout) },
            )
        }
    }
}
