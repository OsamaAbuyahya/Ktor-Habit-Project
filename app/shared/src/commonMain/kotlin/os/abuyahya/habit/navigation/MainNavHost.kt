package os.abuyahya.habit.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.error_generic
import habit_app.app.shared.generated.resources.habit_deleted
import habit_app.app.shared.generated.resources.habit_saved
import habit_app.app.shared.generated.resources.joined_group
import habit_app.app.shared.generated.resources.left_group
import habit_app.app.shared.generated.resources.offline_title
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.groups.presentation.detail.GroupDetailResult
import os.abuyahya.habit.feature.groups.presentation.detail.GroupDetailRoute
import os.abuyahya.habit.feature.groups.presentation.invite.InviteRoute
import os.abuyahya.habit.feature.groups.presentation.invite.InviteTab
import os.abuyahya.habit.feature.groups.presentation.list.GroupsRoute
import os.abuyahya.habit.feature.habits.presentation.form.HabitFormResult
import os.abuyahya.habit.feature.habits.presentation.form.HabitFormRoute
import os.abuyahya.habit.feature.habits.presentation.today.TodayRoute
import os.abuyahya.habit.feature.profile.presentation.ProfileRoute
import os.abuyahya.habit.ui.components.HayyaNavBar
import os.abuyahya.habit.ui.components.HayyaSnackbar
import os.abuyahya.habit.ui.components.LocalAppSnackbarHostState
import os.abuyahya.habit.ui.components.NavTab

@Serializable private data object TodayDestination
@Serializable private data object GroupsDestination
@Serializable private data object ProfileDestination
@Serializable private data class GroupDetailDestination(val groupId: String)
/** [join] true opens the "Join with code" tab, false the "Create group" tab. */
@Serializable private data class InviteDestination(val join: Boolean)
/** [habitId] null means a new habit. */
@Serializable private data class HabitFormDestination(val habitId: String? = null)

/** Screens for a logged-in user: the tabs with the floating nav bar, and the habit form on top. */
@Composable
fun MainNavHost() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val selectedTab = when {
        destination?.hasRoute<ProfileDestination>() == true -> NavTab.Profile
        destination?.hasRoute<GroupsDestination>() == true -> NavTab.Groups
        destination?.hasRoute<TodayDestination>() == true -> NavTab.Today
        else -> null // the habit form and group screens: no nav bar
    }

    // Resolved here, in composition, because the language can change while the app runs.
    val savedText = stringResource(Res.string.habit_saved)
    val deletedText = stringResource(Res.string.habit_deleted)
    val errorText = stringResource(Res.string.error_generic)
    val offlineText = stringResource(Res.string.offline_title)
    val leftText = stringResource(Res.string.left_group)
    fun showMessage(text: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(text)
        }
    }

    // "You joined Morning Crew 👋" needs the group's name: keep the name, resolve the text in composition.
    var joinedName by remember { mutableStateOf<String?>(null) }
    joinedName?.let { name ->
        val text = stringResource(Res.string.joined_group, name)
        LaunchedEffect(name) {
            showMessage(text)
            joinedName = null
        }
    }

    Box(Modifier.fillMaxSize()) {
        // Every tab can show messages in this one snackbar, above the nav bar.
        CompositionLocalProvider(LocalAppSnackbarHostState provides snackbarHostState) {
        NavHost(navController, startDestination = TodayDestination) {
            composable<TodayDestination> {
                TodayRoute(
                    onOpenHabit = { navController.navigate(HabitFormDestination(it)) },
                    onNewHabit = { navController.navigate(HabitFormDestination()) },
                )
            }
            composable<GroupsDestination> {
                GroupsRoute(
                    onOpenGroup = { navController.navigate(GroupDetailDestination(it)) },
                    onCreate = { navController.navigate(InviteDestination(join = false)) },
                    onJoin = { navController.navigate(InviteDestination(join = true)) },
                )
            }
            composable<GroupDetailDestination> { entry ->
                GroupDetailRoute(
                    groupId = entry.toRoute<GroupDetailDestination>().groupId,
                    onBack = { navController.popBackStack() },
                    onClose = { result ->
                        navController.popBackStack()
                        if (result == GroupDetailResult.Left) showMessage(leftText)
                    },
                    onMessage = { offline -> showMessage(if (offline) offlineText else errorText) },
                )
            }
            composable<InviteDestination> { entry ->
                InviteRoute(
                    initialTab = if (entry.toRoute<InviteDestination>().join) InviteTab.Join else InviteTab.Create,
                    onBack = { navController.popBackStack() },
                    onOpenGroup = { groupId, joinedNameArg ->
                        // Replace the invite screen with the group, so Back goes to the group list.
                        navController.navigate(GroupDetailDestination(groupId)) {
                            popUpTo<InviteDestination> { inclusive = true }
                        }
                        joinedName = joinedNameArg
                    },
                    onError = { showMessage(errorText) },
                )
            }
            composable<ProfileDestination> { ProfileRoute() }
            composable<HabitFormDestination> { entry ->
                HabitFormRoute(
                    habitId = entry.toRoute<HabitFormDestination>().habitId,
                    onBack = { navController.popBackStack() },
                    onDone = { result ->
                        navController.popBackStack()
                        when (result) {
                            HabitFormResult.Saved -> showMessage(savedText)
                            HabitFormResult.Deleted -> showMessage(deletedText)
                            HabitFormResult.Closed -> Unit
                        }
                    },
                    onError = { showMessage(errorText) },
                )
            }
        }
        }

        val bottomInsets = Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.navigationBars)
        if (selectedTab != null) {
            HayyaNavBar(
                selected = selectedTab,
                onSelect = { tab ->
                    val target: Any = when (tab) {
                        NavTab.Today -> TodayDestination
                        NavTab.Groups -> GroupsDestination
                        NavTab.Profile -> ProfileDestination
                    }
                    // Standard tab behavior: one copy of each tab, and each tab keeps its scroll position.
                    navController.navigate(target) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = bottomInsets.padding(16.dp),
            )
        }
        SnackbarHost(
            snackbarHostState,
            // Above the nav bar on tabs, near the bottom elsewhere.
            modifier = bottomInsets.padding(start = 16.dp, end = 16.dp, bottom = if (selectedTab != null) 100.dp else 24.dp),
            snackbar = { HayyaSnackbar(it) },
        )
    }
}
