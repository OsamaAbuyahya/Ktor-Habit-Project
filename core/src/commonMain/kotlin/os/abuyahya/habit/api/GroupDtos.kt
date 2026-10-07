package os.abuyahya.habit.api

import kotlinx.serialization.Serializable

@Serializable
data class CreateGroupRequest(val name: String)

/** [code] as the user typed it: "k7p-2qxm" and "K7P2QXM" both work (see `GroupRules.normalizeCode`). */
@Serializable
data class JoinGroupRequest(val code: String)

/** A group in the list. [inviteCode] is formatted for people: "K7P-2QXM". */
@Serializable
data class GroupDto(
    val id: String,
    val name: String,
    val inviteCode: String,
    val memberCount: Int,
)

/** One group with its members. Only members can see it. */
@Serializable
data class GroupDetailDto(
    val id: String,
    val name: String,
    val inviteCode: String,
    val members: List<GroupMemberDto>,
)

/**
 * What a member may see about another member: a name and whether it's you. Never an email:
 * a DTO carries only what the screen needs, so nothing private leaks to other people.
 */
@Serializable
data class GroupMemberDto(
    val userId: String,
    val name: String,
    val isYou: Boolean,
)
