package os.abuyahya.habit.feature.groups.domain.usecase

import kotlinx.coroutines.flow.StateFlow
import os.abuyahya.habit.feature.auth.domain.usecase.LogoutUseCase
import os.abuyahya.habit.feature.groups.domain.GroupDetail
import os.abuyahya.habit.feature.groups.domain.GroupError
import os.abuyahya.habit.feature.groups.domain.GroupRepository
import os.abuyahya.habit.feature.groups.domain.GroupResult
import os.abuyahya.habit.feature.groups.domain.GroupSummary
import os.abuyahya.habit.feature.habits.domain.HabitRepository
import os.abuyahya.habit.validation.GroupRules

class ObserveGroupsUseCase(private val repository: GroupRepository) {
    operator fun invoke(): StateFlow<List<GroupSummary>?> = repository.groups
}

class RefreshGroupsUseCase(private val repository: GroupRepository, private val logout: LogoutUseCase) {
    suspend operator fun invoke(): GroupResult<Unit> = repository.refresh().logoutIfUnauthorized(logout)
}

class GetGroupDetailUseCase(private val repository: GroupRepository, private val logout: LogoutUseCase) {
    suspend operator fun invoke(id: String): GroupResult<GroupDetail> = repository.detail(id).logoutIfUnauthorized(logout)
}

/** Checks the name with the shared `GroupRules` first, like the server does. */
class CreateGroupUseCase(private val repository: GroupRepository, private val logout: LogoutUseCase) {
    suspend operator fun invoke(name: String): GroupResult<GroupDetail> {
        val errors = GroupRules.validateName(name)
        if (errors.isNotEmpty()) return GroupResult.Failure(GroupError.Validation(errors))
        return repository.create(name.trim()).logoutIfUnauthorized(logout)
    }
}

/** A code that can't be valid ("AB") is rejected here, without a network call. */
class JoinGroupUseCase(private val repository: GroupRepository, private val logout: LogoutUseCase) {
    suspend operator fun invoke(typedCode: String): GroupResult<GroupDetail> {
        if (!GroupRules.isValidCode(GroupRules.normalizeCode(typedCode))) return GroupResult.Failure(GroupError.InvalidCode)
        return repository.join(typedCode).logoutIfUnauthorized(logout)
    }
}

/** Leaving also unshares my habit on the server, so the habit list is reloaded too. */
class LeaveGroupUseCase(
    private val repository: GroupRepository,
    private val habits: HabitRepository,
    private val logout: LogoutUseCase,
) {
    suspend operator fun invoke(id: String): GroupResult<Unit> {
        val result = repository.leave(id).logoutIfUnauthorized(logout)
        if (result is GroupResult.Success) habits.refresh()
        return result
    }
}

private fun <T> GroupResult<T>.logoutIfUnauthorized(logout: LogoutUseCase): GroupResult<T> = also {
    if (it is GroupResult.Failure && it.error == GroupError.Unauthorized) logout()
}
