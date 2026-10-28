package os.abuyahya.habit.feature.groups.presentation.invite

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.create_group
import habit_app.app.shared.generated.resources.create_group_sub
import habit_app.app.shared.generated.resources.group_name
import habit_app.app.shared.generated.resources.group_name_placeholder
import habit_app.app.shared.generated.resources.join
import habit_app.app.shared.generated.resources.join_sub
import habit_app.app.shared.generated.resources.join_title
import habit_app.app.shared.generated.resources.share_invite_message
import habit_app.app.shared.generated.resources.start_group
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import os.abuyahya.habit.feature.groups.domain.GroupDetail
import os.abuyahya.habit.feature.groups.presentation.invite.components.GroupCreatedCard
import os.abuyahya.habit.feature.groups.presentation.invite.components.InviteTabs
import os.abuyahya.habit.feature.groups.presentation.invite.components.JoinCodeField
import os.abuyahya.habit.ui.components.BackBar
import os.abuyahya.habit.ui.components.HayyaScreen
import os.abuyahya.habit.ui.components.HayyaTextField
import os.abuyahya.habit.ui.components.OfflineBanner
import os.abuyahya.habit.ui.components.PrimaryButton
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.platform.rememberShareText
import os.abuyahya.habit.ui.preview.HayyaPreview

/**
 * @param onOpenGroup after "Go to group" or a successful join; [joinedName] is set for a join (to say "You joined …").
 */
@Composable
fun InviteRoute(
    initialTab: InviteTab,
    onBack: () -> Unit,
    onOpenGroup: (groupId: String, joinedName: String?) -> Unit,
    onError: () -> Unit,
    viewModel: InviteViewModel = koinViewModel(key = "invite-$initialTab") { parametersOf(initialTab) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val share = rememberShareText()
    @Suppress("DEPRECATION") // still the simplest way to copy plain text in Compose Multiplatform
    val clipboard = LocalClipboardManager.current
    val shareMessage = state.created?.let { stringResource(Res.string.share_invite_message, it.name, it.inviteCode) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is InviteEffect.Joined -> onOpenGroup(effect.groupId, effect.groupName)
                InviteEffect.ShowGenericError -> onError()
            }
        }
    }
    InviteScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        onCopy = { code ->
            clipboard.setText(AnnotatedString(code))
            viewModel.onIntent(InviteIntent.CodeCopied)
        },
        onShare = { shareMessage?.let(share) },
        onGoToGroup = { id -> onOpenGroup(id, null) },
    )
}

@Composable
fun InviteScreen(
    state: InviteState,
    onIntent: (InviteIntent) -> Unit,
    onBack: () -> Unit,
    onCopy: (code: String) -> Unit,
    onShare: () -> Unit,
    onGoToGroup: (groupId: String) -> Unit,
) {
    HayyaScreen {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            BackBar(onBack)
            Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                val created = state.created
                if (created != null) {
                    GroupCreatedCard(
                        groupName = created.name,
                        inviteCode = created.inviteCode,
                        copied = state.copied,
                        onCopy = { onCopy(created.inviteCode) },
                        onShare = onShare,
                        onGoToGroup = { onGoToGroup(created.id) },
                    )
                    return@Column
                }
                InviteTabs(state.tab, onSelect = { onIntent(InviteIntent.TabSelected(it)) })
                if (state.isOffline) OfflineBanner()
                when (state.tab) {
                    InviteTab.Create -> {
                        Title(stringResource(Res.string.start_group), stringResource(Res.string.create_group_sub))
                        HayyaTextField(
                            label = stringResource(Res.string.group_name),
                            value = state.groupName,
                            onValueChange = { onIntent(InviteIntent.NameChanged(it)) },
                            placeholder = stringResource(Res.string.group_name_placeholder),
                            error = state.nameProblem?.let { stringResource(it.resource) },
                            imeAction = ImeAction.Done,
                            onImeAction = { onIntent(InviteIntent.Create) },
                        )
                        PrimaryButton(stringResource(Res.string.create_group), loading = state.isCreating, onClick = { onIntent(InviteIntent.Create) })
                    }
                    InviteTab.Join -> {
                        Title(stringResource(Res.string.join_title), stringResource(Res.string.join_sub))
                        JoinCodeField(
                            code = state.code,
                            problem = state.joinProblem,
                            onChange = { onIntent(InviteIntent.CodeChanged(it)) },
                            onDone = { onIntent(InviteIntent.Join) },
                        )
                        PrimaryButton(stringResource(Res.string.join), loading = state.isJoining, onClick = { onIntent(InviteIntent.Join) })
                    }
                }
            }
        }
    }
}

@Composable
private fun Title(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// Previews

@Preview
@Composable
private fun InviteCreatePreview() = HayyaPreview(padded = false) {
    InviteScreen(InviteState(groupName = "Gym Buddies"), onIntent = {}, onBack = {}, onCopy = {}, onShare = {}, onGoToGroup = {})
}

@Preview
@Composable
private fun InviteJoinErrorArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    InviteScreen(
        InviteState(tab = InviteTab.Join, code = "HAY-00XZ", joinProblem = JoinProblem.InvalidCode),
        onIntent = {}, onBack = {}, onCopy = {}, onShare = {}, onGoToGroup = {},
    )
}

@Preview
@Composable
private fun InviteCreatedPreview() = HayyaPreview(padded = false) {
    InviteScreen(
        InviteState(created = GroupDetail("g3", "Gym Buddies", "K7P-2QXM", emptyList(), 0, null, emptyList())),
        onIntent = {}, onBack = {}, onCopy = {}, onShare = {}, onGoToGroup = {},
    )
}
