package os.abuyahya.habit.api

import kotlinx.serialization.Serializable

@Serializable
data class CreateGroupRequest(val name: String)

/** [code] as the user typed it: "k7p-2qxm" and "K7P2QXM" both work (see `GroupRules.normalizeCode`). */
@Serializable
data class JoinGroupRequest(val code: String)

/**
 * A group in the list. [inviteCode] is formatted for people: "K7P-2QXM".
 * The progress fields have defaults, so an app can read a response from an older server.
 */
@Serializable
data class GroupDto(
    val id: String,
    val name: String,
    val inviteCode: String,
    val memberCount: Int,
    /** How many members checked in on their own today. */
    val doneTodayCount: Int = 0,
    /** Days in a row when every member checked in. */
    val groupStreak: Int = 0,
    /** The habit YOU share with this group, if any. */
    val myHabit: GroupHabitDto? = null,
    /** The first few members, for the avatar row. */
    val membersPreview: List<GroupMemberDto> = emptyList(),
)

/** One group with its members and progress. Only members can see it. */
@Serializable
data class GroupDetailDto(
    val id: String,
    val name: String,
    val inviteCode: String,
    val members: List<GroupMemberDto>,
    val groupStreak: Int = 0,
    val myHabit: GroupHabitDto? = null,
    /** The last 7 days, oldest first, ending on your today. */
    val thisWeek: List<GroupDayDto> = emptyList(),
)

/** The emoji and name of a shared habit. */
@Serializable
data class GroupHabitDto(val emoji: String, val name: String)

/** One day in the group's history. [date] is "YYYY-MM-DD". */
@Serializable
data class GroupDayDto(
    val date: String,
    /** Members who checked in that day. */
    val doneCount: Int,
    /** Members who were in the group that day. */
    val memberCount: Int,
) {
    val everyoneDone: Boolean get() = memberCount > 0 && doneCount == memberCount
}

/**
 * One page of history, newest day first.
 * [nextBefore] is the cursor for the next (older) page: pass it as `before`. Null means there's nothing older.
 */
@Serializable
data class GroupHistoryDto(
    val days: List<GroupDayDto>,
    val nextBefore: String?,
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
    /** Checked in on THEIR today (their time zone), not yours. */
    val doneToday: Boolean = false,
    val currentStreak: Int = 0,
    /** False if they haven't shared a habit with this group yet. */
    val hasHabit: Boolean = false,
)
