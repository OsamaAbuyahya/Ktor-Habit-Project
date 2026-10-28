package os.abuyahya.habit.feature.groups.presentation.list

import os.abuyahya.habit.feature.groups.domain.GroupSummary

data class GroupsState(
    val groups: List<GroupSummary>? = null,
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
) {
    val showSkeleton: Boolean get() = groups == null && isLoading
    val showError: Boolean get() = groups == null && !isLoading && loadFailed
    val showEmpty: Boolean get() = groups?.isEmpty() == true
}

sealed interface GroupsIntent {
    /** The tab came into view: reload, friends may have checked in. */
    data object Refresh : GroupsIntent
}
