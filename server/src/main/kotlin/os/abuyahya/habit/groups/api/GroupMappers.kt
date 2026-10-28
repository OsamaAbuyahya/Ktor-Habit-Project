package os.abuyahya.habit.groups.api

import os.abuyahya.habit.api.GroupDayDto
import os.abuyahya.habit.api.GroupDetailDto
import os.abuyahya.habit.api.GroupDto
import os.abuyahya.habit.api.GroupHabitDto
import os.abuyahya.habit.api.GroupHistoryDto
import os.abuyahya.habit.api.GroupMemberDto
import os.abuyahya.habit.groups.domain.GroupDay
import os.abuyahya.habit.groups.domain.GroupHistoryPage
import os.abuyahya.habit.groups.domain.GroupOverview
import os.abuyahya.habit.groups.domain.MemberView
import os.abuyahya.habit.groups.domain.SharedHabit
import os.abuyahya.habit.validation.GroupRules
import java.util.UUID

/** How many members the list card shows as avatars. */
private const val PREVIEW_MEMBERS = 5

fun GroupOverview.toListDto(viewerId: UUID) = GroupDto(
    id = group.id.toString(),
    name = group.name,
    inviteCode = GroupRules.formatCode(group.inviteCode),
    memberCount = members.size,
    doneTodayCount = doneTodayCount,
    groupStreak = groupStreak,
    myHabit = myHabit?.toDto(),
    membersPreview = members.take(PREVIEW_MEMBERS).map { it.toDto(viewerId) },
)

/** [viewerId] is who asked, so their own row can say "You". */
fun GroupOverview.toDetailDto(viewerId: UUID) = GroupDetailDto(
    id = group.id.toString(),
    name = group.name,
    inviteCode = GroupRules.formatCode(group.inviteCode),
    members = members.map { it.toDto(viewerId) },
    groupStreak = groupStreak,
    myHabit = myHabit?.toDto(),
    thisWeek = thisWeek.map { it.toDto() },
)

fun GroupHistoryPage.toDto() = GroupHistoryDto(days = days.map { it.toDto() }, nextBefore = nextBefore?.toString())

/** Only what other members may see: no email, no time zone. */
private fun MemberView.toDto(viewerId: UUID) = GroupMemberDto(
    userId = activity.userId.toString(),
    name = activity.name,
    isYou = activity.userId == viewerId,
    doneToday = status.doneToday,
    currentStreak = status.currentStreak,
    hasHabit = activity.habit != null,
)

private fun SharedHabit.toDto() = GroupHabitDto(emoji = emoji, name = name)

private fun GroupDay.toDto() = GroupDayDto(date = date.toString(), doneCount = doneCount, memberCount = memberCount)
