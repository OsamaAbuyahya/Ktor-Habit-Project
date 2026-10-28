package os.abuyahya.habit.feature.groups.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import os.abuyahya.habit.feature.groups.domain.GroupResult
import os.abuyahya.habit.feature.groups.domain.usecase.ObserveGroupsUseCase
import os.abuyahya.habit.feature.groups.domain.usecase.RefreshGroupsUseCase

class GroupsViewModel(
    observeGroups: ObserveGroupsUseCase,
    private val refreshGroups: RefreshGroupsUseCase,
) : ViewModel() {

    private val loading = MutableStateFlow(true to false) // (isLoading, failed)

    val state: StateFlow<GroupsState> = combine(observeGroups(), loading) { groups, (isLoading, failed) ->
        GroupsState(groups = groups, isLoading = isLoading, loadFailed = failed)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, GroupsState(groups = observeGroups().value))

    private var refreshing = false

    init {
        refresh()
    }

    fun onIntent(intent: GroupsIntent) {
        when (intent) {
            GroupsIntent.Refresh -> refresh()
        }
    }

    private fun refresh() {
        if (refreshing) return
        refreshing = true
        loading.value = true to false
        viewModelScope.launch {
            val result = refreshGroups()
            loading.value = false to (result is GroupResult.Failure)
            refreshing = false
        }
    }
}
