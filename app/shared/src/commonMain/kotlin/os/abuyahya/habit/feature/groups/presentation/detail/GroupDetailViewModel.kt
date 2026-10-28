package os.abuyahya.habit.feature.groups.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import os.abuyahya.habit.feature.groups.domain.GroupError
import os.abuyahya.habit.feature.groups.domain.GroupResult
import os.abuyahya.habit.feature.groups.domain.usecase.GetGroupDetailUseCase
import os.abuyahya.habit.feature.groups.domain.usecase.LeaveGroupUseCase

class GroupDetailViewModel(
    private val groupId: String,
    private val getDetail: GetGroupDetailUseCase,
    private val leaveGroup: LeaveGroupUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(GroupDetailState())
    val state: StateFlow<GroupDetailState> = _state.asStateFlow()

    private val _effects = Channel<GroupDetailEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var loading = false

    init {
        load()
    }

    fun onIntent(intent: GroupDetailIntent) {
        when (intent) {
            GroupDetailIntent.Refresh -> load()
            GroupDetailIntent.LeaveClicked -> _state.update { it.copy(showLeaveDialog = true) }
            GroupDetailIntent.LeaveDismissed -> _state.update { it.copy(showLeaveDialog = false) }
            GroupDetailIntent.LeaveConfirmed -> leave()
        }
    }

    private fun load() {
        if (loading) return
        loading = true
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val result = getDetail(groupId)
            loading = false
            when (result) {
                is GroupResult.Success -> _state.update { it.copy(detail = result.value, isLoading = false, loadFailed = false) }
                is GroupResult.Failure -> {
                    _state.update { it.copy(isLoading = false, loadFailed = true) }
                    if (result.error == GroupError.NotFound) _effects.send(GroupDetailEffect.Gone)
                }
            }
        }
    }

    private fun leave() {
        _state.update { it.copy(showLeaveDialog = false, isLeaving = true) }
        viewModelScope.launch {
            val result = leaveGroup(groupId)
            _state.update { it.copy(isLeaving = false) }
            when {
                result is GroupResult.Success -> _effects.send(GroupDetailEffect.Left)
                // Already gone: the result the user wanted.
                (result as GroupResult.Failure).error == GroupError.NotFound -> _effects.send(GroupDetailEffect.Left)
                result.error == GroupError.Network -> _effects.send(GroupDetailEffect.ShowOffline)
                result.error == GroupError.Unauthorized -> Unit
                else -> _effects.send(GroupDetailEffect.ShowGenericError)
            }
        }
    }
}
