package os.abuyahya.habit.feature.groups.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.groups
import habit_app.app.shared.generated.resources.group_load_error
import habit_app.app.shared.generated.resources.offline_body
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import os.abuyahya.habit.feature.groups.domain.GroupHabit
import os.abuyahya.habit.feature.groups.domain.GroupMember
import os.abuyahya.habit.feature.groups.domain.GroupSummary
import os.abuyahya.habit.feature.groups.presentation.list.components.GroupActions
import os.abuyahya.habit.feature.groups.presentation.list.components.GroupCard
import os.abuyahya.habit.feature.groups.presentation.list.components.GroupsEmptyState
import os.abuyahya.habit.feature.habits.presentation.today.components.TodaySkeleton
import os.abuyahya.habit.ui.components.Banner
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaScreen
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

@Composable
fun GroupsRoute(
    onOpenGroup: (id: String) -> Unit,
    onCreate: () -> Unit,
    onJoin: () -> Unit,
    viewModel: GroupsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(GroupsIntent.Refresh) }
    GroupsScreen(state, onOpenGroup, onCreate, onJoin)
}

@Composable
fun GroupsScreen(
    state: GroupsState,
    onOpenGroup: (id: String) -> Unit,
    onCreate: () -> Unit,
    onJoin: () -> Unit,
) {
    HayyaScreen {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(Res.string.groups), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(horizontal = 4.dp))
            when {
                state.showSkeleton -> TodaySkeleton()
                state.showError -> Banner(
                    icon = HayyaIcon.CloudOff,
                    title = stringResource(Res.string.group_load_error),
                    body = stringResource(Res.string.offline_body),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                )
                else -> {
                    if (state.showEmpty) GroupsEmptyState()
                    GroupActions(onCreate = onCreate, onJoin = onJoin)
                    state.groups.orEmpty().forEach { group ->
                        GroupCard(group, onClick = { onOpenGroup(group.id) })
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun GroupsListPreview() = HayyaPreview(padded = false) {
    val members = listOf("Layla Hassan", "Omar Farouk", "Noor Saleh").mapIndexed { i, n -> GroupMember("u$i", n, i == 0, i < 2, 4, true) }
    GroupsScreen(
        GroupsState(
            groups = listOf(GroupSummary("g1", "Morning Crew", "K7P-2QXM", 3, 2, 5, GroupHabit("🏃", "Morning run"), members)),
            isLoading = false,
        ),
        onOpenGroup = {}, onCreate = {}, onJoin = {},
    )
}

@Preview
@Composable
private fun GroupsEmptyArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    GroupsScreen(GroupsState(groups = emptyList(), isLoading = false), onOpenGroup = {}, onCreate = {}, onJoin = {})
}
