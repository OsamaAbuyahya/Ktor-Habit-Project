package os.abuyahya.habit.feature.groups.presentation.invite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.feature.groups.domain.GroupError
import os.abuyahya.habit.feature.groups.domain.GroupResult
import os.abuyahya.habit.feature.groups.domain.usecase.CreateGroupUseCase
import os.abuyahya.habit.feature.groups.domain.usecase.JoinGroupUseCase
import os.abuyahya.habit.validation.GroupRules

class InviteViewModel(
    initialTab: InviteTab,
    private val createGroup: CreateGroupUseCase,
    private val joinGroup: JoinGroupUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(InviteState(tab = initialTab))
    val state: StateFlow<InviteState> = _state.asStateFlow()

    private val _effects = Channel<InviteEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onIntent(intent: InviteIntent) {
        when (intent) {
            is InviteIntent.TabSelected -> _state.update { it.copy(tab = intent.tab, isOffline = false) }
            is InviteIntent.NameChanged -> _state.update { it.copy(groupName = intent.value, nameProblem = null) }
            InviteIntent.Create -> create()
            InviteIntent.CodeCopied -> _state.update { it.copy(copied = true) }
            // Keep only code letters, upper case, and at most "ABC-DEFG" (8 characters with the dash).
            is InviteIntent.CodeChanged -> _state.update {
                it.copy(code = intent.value.uppercase().filter { c -> c in GroupRules.CODE_ALPHABET || c == '-' }.take(8), joinProblem = null)
            }
            InviteIntent.Join -> join()
        }
    }

    private fun create() {
        val current = _state.value
        if (current.isCreating) return
        _state.update { it.copy(isCreating = true, isOffline = false) }
        viewModelScope.launch {
            val result = createGroup(current.groupName)
            _state.update { it.copy(isCreating = false) }
            when (result) {
                is GroupResult.Success -> _state.update { it.copy(created = result.value) }
                is GroupResult.Failure -> when (val error = result.error) {
                    is GroupError.Validation -> _state.update {
                        it.copy(nameProblem = when (error.fields.firstOrNull { f -> f.field == "name" }?.code) {
                            ErrorCodes.NAME_TOO_LONG -> GroupNameProblem.TooLong
                            else -> GroupNameProblem.Required
                        })
                    }
                    GroupError.Network -> _state.update { it.copy(isOffline = true) }
                    GroupError.Unauthorized -> Unit
                    else -> _effects.send(InviteEffect.ShowGenericError)
                }
            }
        }
    }

    private fun join() {
        val current = _state.value
        if (current.isJoining) return
        _state.update { it.copy(isJoining = true, isOffline = false) }
        viewModelScope.launch {
            val result = joinGroup(current.code)
            _state.update { it.copy(isJoining = false) }
            when (result) {
                is GroupResult.Success -> _effects.send(InviteEffect.Joined(result.value.id, result.value.name))
                is GroupResult.Failure -> when (result.error) {
                    GroupError.InvalidCode -> _state.update { it.copy(joinProblem = JoinProblem.InvalidCode) }
                    GroupError.Full -> _state.update { it.copy(joinProblem = JoinProblem.GroupFull) }
                    GroupError.Network -> _state.update { it.copy(isOffline = true) }
                    GroupError.Unauthorized -> Unit
                    else -> _effects.send(InviteEffect.ShowGenericError)
                }
            }
        }
    }
}
