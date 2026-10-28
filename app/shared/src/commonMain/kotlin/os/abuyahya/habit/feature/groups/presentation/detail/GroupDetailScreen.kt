package os.abuyahya.habit.feature.groups.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.cancel
import habit_app.app.shared.generated.resources.checked_in_today
import habit_app.app.shared.generated.resources.group_load_error
import habit_app.app.shared.generated.resources.leave
import habit_app.app.shared.generated.resources.leave_group_body
import habit_app.app.shared.generated.resources.leave_group_question
import habit_app.app.shared.generated.resources.offline_body
import habit_app.app.shared.generated.resources.share_invite
import habit_app.app.shared.generated.resources.share_invite_message
import habit_app.app.shared.generated.resources.today_in_group
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import os.abuyahya.habit.feature.groups.domain.GroupDay
import os.abuyahya.habit.feature.groups.domain.GroupDetail
import os.abuyahya.habit.feature.groups.domain.GroupHabit
import os.abuyahya.habit.feature.groups.domain.GroupMember
import os.abuyahya.habit.feature.groups.presentation.detail.components.GroupStreakHero
import os.abuyahya.habit.feature.groups.presentation.detail.components.JustYouCard
import os.abuyahya.habit.feature.groups.presentation.detail.components.LeaveGroupButton
import os.abuyahya.habit.feature.groups.presentation.detail.components.MembersCard
import os.abuyahya.habit.feature.groups.presentation.detail.components.WeekStrip
import os.abuyahya.habit.feature.habits.presentation.today.components.TodaySkeleton
import os.abuyahya.habit.ui.components.BackBar
import os.abuyahya.habit.ui.components.Banner
import os.abuyahya.habit.ui.components.DestructiveDialog
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.components.HayyaScreen
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.platform.rememberShareText
import os.abuyahya.habit.ui.preview.HayyaPreview

/** What happened when the screen closed, so the shell can show a message. */
enum class GroupDetailResult { Left, Gone }

@Composable
fun GroupDetailRoute(
    groupId: String,
    onBack: () -> Unit,
    onClose: (GroupDetailResult) -> Unit,
    onMessage: (offline: Boolean) -> Unit,
    viewModel: GroupDetailViewModel = koinViewModel(key = "group-$groupId") { parametersOf(groupId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val share = rememberShareText()
    val shareMessage = state.detail?.let { stringResource(Res.string.share_invite_message, it.name, it.inviteCode) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(GroupDetailIntent.Refresh) }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                GroupDetailEffect.Left -> onClose(GroupDetailResult.Left)
                GroupDetailEffect.Gone -> onClose(GroupDetailResult.Gone)
                GroupDetailEffect.ShowOffline -> onMessage(true)
                GroupDetailEffect.ShowGenericError -> onMessage(false)
            }
        }
    }
    GroupDetailScreen(state, viewModel::onIntent, onBack, onShare = { shareMessage?.let(share) })
}

@Composable
fun GroupDetailScreen(
    state: GroupDetailState,
    onIntent: (GroupDetailIntent) -> Unit,
    onBack: () -> Unit,
    onShare: () -> Unit,
) {
    val detail = state.detail
    HayyaScreen {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            BackBar(onBack, title = detail?.name) {
                if (detail != null) {
                    IconButton(onClick = onShare, modifier = Modifier.size(48.dp)) {
                        HayyaIconImage(HayyaIcon.PersonAdd, contentDescription = stringResource(Res.string.share_invite), tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 40.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when {
                    detail == null && state.isLoading -> TodaySkeleton()
                    detail == null -> Banner(
                        icon = HayyaIcon.CloudOff,
                        title = stringResource(Res.string.group_load_error),
                        body = stringResource(Res.string.offline_body),
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    )
                    else -> GroupContent(detail, state, onIntent, onShare)
                }
            }
        }
    }

    if (state.showLeaveDialog) {
        DestructiveDialog(
            title = stringResource(Res.string.leave_group_question),
            body = stringResource(Res.string.leave_group_body),
            confirmLabel = stringResource(Res.string.leave),
            cancelLabel = stringResource(Res.string.cancel),
            onConfirm = { onIntent(GroupDetailIntent.LeaveConfirmed) },
            onDismiss = { onIntent(GroupDetailIntent.LeaveDismissed) },
        )
    }
}

@Composable
private fun GroupContent(detail: GroupDetail, state: GroupDetailState, onIntent: (GroupDetailIntent) -> Unit, onShare: () -> Unit) {
    GroupStreakHero(detail.groupStreak, detail.myHabit)
    WeekStrip(detail.thisWeek)
    if (state.onlyMe) JustYouCard(detail.inviteCode, onShare)
    Row(Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 6.dp), verticalAlignment = Alignment.Bottom) {
        Text(stringResource(Res.string.today_in_group), style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp), modifier = Modifier.weight(1f))
        Text(
            stringResource(Res.string.checked_in_today, detail.doneTodayCount, detail.members.size),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    MembersCard(detail.members)
    LeaveGroupButton(onClick = { onIntent(GroupDetailIntent.LeaveClicked) }, enabled = !state.isLeaving)
}

// Previews

private val previewDetail = GroupDetail(
    id = "g1", name = "Morning Crew", inviteCode = "K7P-2QXM",
    members = listOf(
        GroupMember("u1", "Layla Hassan", true, true, 12, true),
        GroupMember("u2", "Omar Farouk", false, true, 9, true),
        GroupMember("u3", "Yousef Karim", false, false, 6, true),
    ),
    groupStreak = 5, myHabit = GroupHabit("🏃", "Morning run"),
    thisWeek = (22..28).map { GroupDay("2026-10-$it", if (it == 28) 2 else 3, 3) },
)

@Preview
@Composable
private fun GroupDetailPreview() = HayyaPreview(padded = false) {
    GroupDetailScreen(GroupDetailState(detail = previewDetail, isLoading = false), onIntent = {}, onBack = {}, onShare = {})
}

@Preview
@Composable
private fun GroupDetailOnlyMeArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    GroupDetailScreen(
        GroupDetailState(
            detail = previewDetail.copy(name = "رفاق النادي", members = listOf(previewDetail.members[0].copy(name = "ليلى حسن")), groupStreak = 0, thisWeek = previewDetail.thisWeek.map { it.copy(doneCount = 0, memberCount = 1) }),
            isLoading = false,
        ),
        onIntent = {}, onBack = {}, onShare = {},
    )
}

@Preview
@Composable
private fun GroupDetailLoadingPreview() = HayyaPreview(padded = false) {
    GroupDetailScreen(GroupDetailState(), onIntent = {}, onBack = {}, onShare = {})
}
