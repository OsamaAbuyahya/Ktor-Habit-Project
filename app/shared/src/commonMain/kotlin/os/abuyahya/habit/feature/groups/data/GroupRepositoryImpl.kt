package os.abuyahya.habit.feature.groups.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.GroupDayDto
import os.abuyahya.habit.api.GroupDetailDto
import os.abuyahya.habit.api.GroupDto
import os.abuyahya.habit.api.GroupHabitDto
import os.abuyahya.habit.api.GroupMemberDto
import os.abuyahya.habit.data.network.ApiResult
import os.abuyahya.habit.feature.groups.domain.GroupDay
import os.abuyahya.habit.feature.groups.domain.GroupDetail
import os.abuyahya.habit.feature.groups.domain.GroupError
import os.abuyahya.habit.feature.groups.domain.GroupHabit
import os.abuyahya.habit.feature.groups.domain.GroupMember
import os.abuyahya.habit.feature.groups.domain.GroupRepository
import os.abuyahya.habit.feature.groups.domain.GroupResult
import os.abuyahya.habit.feature.groups.domain.GroupSummary

class GroupRepositoryImpl(private val api: GroupApi) : GroupRepository {

    private val _groups = MutableStateFlow<List<GroupSummary>?>(null)
    override val groups: StateFlow<List<GroupSummary>?> = _groups.asStateFlow()

    override suspend fun refresh(): GroupResult<Unit> = api.list().map { list -> _groups.value = list.map { it.toDomain() } }

    override suspend fun detail(id: String): GroupResult<GroupDetail> = api.detail(id).map { it.toDomain() }

    /** A new or joined group changes the list, so reload it (members, progress). */
    override suspend fun create(name: String): GroupResult<GroupDetail> = api.create(name).map { it.toDomain() }.alsoRefresh()

    override suspend fun join(code: String): GroupResult<GroupDetail> = api.join(code).map { it.toDomain() }.alsoRefresh()

    override suspend fun leave(id: String): GroupResult<Unit> {
        val result = api.leave(id).map { }
        if (result is GroupResult.Success || (result as GroupResult.Failure).error == GroupError.NotFound) {
            _groups.update { list -> list?.filterNot { it.id == id } }
        }
        return result
    }

    override fun clear() {
        _groups.value = null
    }

    private suspend fun <T> GroupResult<T>.alsoRefresh(): GroupResult<T> = also { if (it is GroupResult.Success) refresh() }

    private inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): GroupResult<R> = when (this) {
        is ApiResult.Success -> GroupResult.Success(transform(value))
        is ApiResult.NetworkError -> GroupResult.Failure(GroupError.Network)
        is ApiResult.HttpError -> GroupResult.Failure(
            when {
                status == 401 -> GroupError.Unauthorized
                error?.code == ErrorCodes.GROUP_NOT_FOUND -> GroupError.NotFound
                error?.code == ErrorCodes.INVITE_CODE_INVALID -> GroupError.InvalidCode
                error?.code == ErrorCodes.GROUP_FULL -> GroupError.Full
                error?.code == ErrorCodes.VALIDATION_FAILED -> GroupError.Validation(error.fields)
                else -> GroupError.Unknown
            }
        )
    }
}

private fun GroupHabitDto.toDomain() = GroupHabit(emoji = emoji, name = name)

private fun GroupMemberDto.toDomain() = GroupMember(
    userId = userId,
    name = name,
    isYou = isYou,
    doneToday = doneToday,
    currentStreak = currentStreak,
    hasHabit = hasHabit,
)

private fun GroupDayDto.toDomain() = GroupDay(date = date, doneCount = doneCount, memberCount = memberCount)

private fun GroupDto.toDomain() = GroupSummary(
    id = id,
    name = name,
    inviteCode = inviteCode,
    memberCount = memberCount,
    doneTodayCount = doneTodayCount,
    groupStreak = groupStreak,
    myHabit = myHabit?.toDomain(),
    membersPreview = membersPreview.map { it.toDomain() },
)

private fun GroupDetailDto.toDomain() = GroupDetail(
    id = id,
    name = name,
    inviteCode = inviteCode,
    members = members.map { it.toDomain() },
    groupStreak = groupStreak,
    myHabit = myHabit?.toDomain(),
    thisWeek = thisWeek.map { it.toDomain() },
)
