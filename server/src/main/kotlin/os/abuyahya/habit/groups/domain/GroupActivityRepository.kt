package os.abuyahya.habit.groups.domain

import java.util.UUID

fun interface GroupActivityRepository {
    /**
     * Every member of these groups, with their time zone, shared habit and its check-in dates.
     * For many groups at once, so the group list needs one query, not one per group.
     */
    suspend fun activity(groupIds: Collection<UUID>): Map<UUID, List<MemberActivity>>
}
