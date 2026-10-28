package os.abuyahya.habit.feature.groups.presentation.detail

import os.abuyahya.habit.feature.groups.domain.GroupDetail

data class GroupDetailState(
    val detail: GroupDetail? = null,
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val showLeaveDialog: Boolean = false,
    val isLeaving: Boolean = false,
) {
    val onlyMe: Boolean get() = detail?.members?.size == 1
}

sealed interface GroupDetailIntent {
    data object Refresh : GroupDetailIntent
    data object LeaveClicked : GroupDetailIntent
    data object LeaveConfirmed : GroupDetailIntent
    data object LeaveDismissed : GroupDetailIntent
}

sealed interface GroupDetailEffect {
    /** Close the screen and say "You left the group". */
    data object Left : GroupDetailEffect
    /** Not a member anymore (or the group is gone): close the screen. */
    data object Gone : GroupDetailEffect
    data object ShowOffline : GroupDetailEffect
    data object ShowGenericError : GroupDetailEffect
}
