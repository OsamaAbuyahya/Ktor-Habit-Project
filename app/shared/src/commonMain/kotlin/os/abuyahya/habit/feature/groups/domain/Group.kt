package os.abuyahya.habit.feature.groups.domain

import os.abuyahya.habit.api.FieldError

data class GroupHabit(val emoji: String, val name: String)

data class GroupMember(
    val userId: String,
    val name: String,
    val isYou: Boolean,
    /** On THEIR today. */
    val doneToday: Boolean,
    val currentStreak: Int,
    val hasHabit: Boolean,
)

/** One calendar day: [date] is "YYYY-MM-DD". */
data class GroupDay(val date: String, val doneCount: Int, val memberCount: Int) {
    val everyoneDone: Boolean get() = memberCount > 0 && doneCount == memberCount
}

/** A group in the list. */
data class GroupSummary(
    val id: String,
    val name: String,
    val inviteCode: String,
    val memberCount: Int,
    val doneTodayCount: Int,
    val groupStreak: Int,
    val myHabit: GroupHabit?,
    val membersPreview: List<GroupMember>,
)

/** One group with everything the group screen shows. */
data class GroupDetail(
    val id: String,
    val name: String,
    val inviteCode: String,
    val members: List<GroupMember>,
    val groupStreak: Int,
    val myHabit: GroupHabit?,
    val thisWeek: List<GroupDay>,
) {
    val doneTodayCount: Int get() = members.count { it.doneToday }
}

sealed interface GroupResult<out T> {
    data class Success<T>(val value: T) : GroupResult<T>
    data class Failure(val error: GroupError) : GroupResult<Nothing>
}

sealed interface GroupError {
    data class Validation(val fields: List<FieldError>) : GroupError
    /** Not a member (or the group was deleted). */
    data object NotFound : GroupError
    data object InvalidCode : GroupError
    data object Full : GroupError
    data object Unauthorized : GroupError
    data object Network : GroupError
    data object Unknown : GroupError
}
