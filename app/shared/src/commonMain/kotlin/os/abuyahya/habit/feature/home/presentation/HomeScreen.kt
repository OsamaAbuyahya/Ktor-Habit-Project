package os.abuyahya.habit.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import os.abuyahya.habit.api.UserDto
import os.abuyahya.habit.feature.home.presentation.components.HomeEmptyState
import os.abuyahya.habit.feature.home.presentation.components.HomeHeader
import os.abuyahya.habit.ui.components.HayyaScreen
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.preview.PreviewData
import os.abuyahya.habit.ui.theme.HayyaTheme

/**
 * Temporary home screen for M1: proves login works and lets you log out.
 * M2 replaces it with the real Today screen (habit list, check-ins, bottom navigation).
 */
@Composable
fun HomeScreen(user: UserDto, onLogout: () -> Unit) {
    val strings = HayyaTheme.strings
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    HayyaScreen(snackbarHostState) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            HomeHeader(userName = user.name, onLogout = onLogout)
            HomeEmptyState(onCreateHabit = { scope.launch { snackbarHostState.showSnackbar(strings.habitsComingSoon) } })
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() = HayyaPreview(padded = false) { HomeScreen(PreviewData.user, onLogout = {}) }

@Preview
@Composable
private fun HomeScreenArabicPreview() = HayyaPreview(Language.AR, padded = false) { HomeScreen(PreviewData.userAr, onLogout = {}) }
