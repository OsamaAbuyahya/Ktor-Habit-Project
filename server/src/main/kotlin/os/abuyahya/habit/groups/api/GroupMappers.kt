package os.abuyahya.habit.groups.api

import os.abuyahya.habit.api.GroupDetailDto
import os.abuyahya.habit.api.GroupDto
import os.abuyahya.habit.api.GroupMemberDto
import os.abuyahya.habit.groups.domain.GroupDetail
import os.abuyahya.habit.groups.domain.GroupSummary
import os.abuyahya.habit.validation.GroupRules
import java.util.UUID

fun GroupSummary.toDto() = GroupDto(
    id = group.id.toString(),
    name = group.name,
    inviteCode = GroupRules.formatCode(group.inviteCode),
    memberCount = memberCount,
)

/** [viewerId] is who asked, so their own row can say "You". */
fun GroupDetail.toDto(viewerId: UUID) = GroupDetailDto(
    id = group.id.toString(),
    name = group.name,
    inviteCode = GroupRules.formatCode(group.inviteCode),
    members = members.map { GroupMemberDto(userId = it.userId.toString(), name = it.name, isYou = it.userId == viewerId) },
)
