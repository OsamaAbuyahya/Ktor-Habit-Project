package os.abuyahya.habit.feature.groups.presentation.invite

import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.error_code_invalid
import habit_app.app.shared.generated.resources.error_group_full
import habit_app.app.shared.generated.resources.error_group_name_empty
import habit_app.app.shared.generated.resources.error_group_name_too_long
import org.jetbrains.compose.resources.StringResource
import os.abuyahya.habit.feature.groups.domain.GroupDetail
import os.abuyahya.habit.ui.components.HayyaIcon

enum class InviteTab { Create, Join }

enum class GroupNameProblem(val resource: StringResource) {
    Required(Res.string.error_group_name_empty),
    TooLong(Res.string.error_group_name_too_long),
}

enum class JoinProblem(val resource: StringResource, val icon: HayyaIcon) {
    InvalidCode(Res.string.error_code_invalid, HayyaIcon.Error),
    GroupFull(Res.string.error_group_full, HayyaIcon.GroupOff),
}

data class InviteState(
    val tab: InviteTab = InviteTab.Create,
    // Create
    val groupName: String = "",
    val nameProblem: GroupNameProblem? = null,
    val isCreating: Boolean = false,
    /** Set after creating: the screen then shows the code to share. */
    val created: GroupDetail? = null,
    val copied: Boolean = false,
    // Join
    val code: String = "",
    val joinProblem: JoinProblem? = null,
    val isJoining: Boolean = false,
    // Both
    val isOffline: Boolean = false,
)

sealed interface InviteIntent {
    data class TabSelected(val tab: InviteTab) : InviteIntent
    data class NameChanged(val value: String) : InviteIntent
    data object Create : InviteIntent
    data object CodeCopied : InviteIntent
    data class CodeChanged(val value: String) : InviteIntent
    data object Join : InviteIntent
}

sealed interface InviteEffect {
    /** Joined: open the group and say "You joined …". */
    data class Joined(val groupId: String, val groupName: String) : InviteEffect
    data object ShowGenericError : InviteEffect
}
