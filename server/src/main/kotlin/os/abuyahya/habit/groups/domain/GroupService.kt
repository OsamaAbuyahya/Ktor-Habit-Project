package os.abuyahya.habit.groups.domain

import os.abuyahya.habit.errors.ValidationException
import os.abuyahya.habit.validation.GroupRules
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/** A member and how they're doing on their own today. */
data class MemberView(val activity: MemberActivity, val status: MemberStatus)

/** A group with its progress, as seen by one member (the viewer). */
data class GroupOverview(
    val group: Group,
    val members: List<MemberView>,
    val groupStreak: Int,
    /** The habit the viewer shares with this group. */
    val myHabit: SharedHabit?,
    /** The last 7 days, oldest first, ending on the viewer's today. */
    val thisWeek: List<GroupDay>,
) {
    val doneTodayCount: Int get() = members.count { it.status.doneToday }
}

/**
 * Two kinds of "today" meet here:
 * - each MEMBER's status uses their own time zone (did Sara check in on her today?),
 * - the GROUP's days (streak, week, history) are calendar dates, counted from the VIEWER's today.
 */
class GroupService(
    private val groups: GroupRepository,
    private val activity: GroupActivityRepository,
    private val codes: InviteCodeGenerator,
    private val clock: Clock,
) {
    /** Creates a group; the creator becomes its first member. */
    suspend fun create(userId: UUID, name: String, zone: ZoneId): GroupOverview {
        val errors = GroupRules.validateName(name)
        if (errors.isNotEmpty()) throw ValidationException(errors)

        // With 27 billion codes a collision is very rare, but possible: try a few new codes before giving up.
        repeat(MAX_CODE_ATTEMPTS) {
            val group = groups.create(name.trim(), codes.next(), userId, clock.instant())
            if (group != null) return detail(userId, group.id, zone)
        }
        error("Could not find a free invite code after $MAX_CODE_ATTEMPTS attempts")
    }

    /** My groups with their progress. Two queries in total, however many groups. */
    suspend fun list(userId: UUID, zone: ZoneId): List<GroupOverview> {
        val myGroups = groups.listForUser(userId)
        val members = activity.activity(myGroups.map { it.id })
        return myGroups.map { overview(it, members[it.id].orEmpty(), userId, zone) }
    }

    suspend fun detail(userId: UUID, groupId: UUID, zone: ZoneId): GroupOverview {
        val group = groups.findForMember(groupId, userId) ?: throw GroupNotFoundException()
        return overview(group, activity.activity(listOf(groupId))[groupId].orEmpty(), userId, zone)
    }

    /**
     * One page of the group's days, newest first.
     * @param before the cursor: only days before this date. Null means "start from today".
     */
    suspend fun history(userId: UUID, groupId: UUID, zone: ZoneId, before: LocalDate?, limit: Int): GroupHistoryPage {
        val group = groups.findForMember(groupId, userId) ?: throw GroupNotFoundException()
        val members = activity.activity(listOf(groupId))[groupId].orEmpty()
        val today = LocalDate.now(clock.withZone(zone))
        val firstDay = group.createdAt.atZone(zone).toLocalDate()
        return GroupProgress.history(members, before ?: today.plusDays(1), limit, firstDay)
    }

    /** Joins by code. Joining a group you're already in is fine: you just get the group back. */
    suspend fun join(userId: UUID, typedCode: String, zone: ZoneId): GroupOverview {
        val code = GroupRules.normalizeCode(typedCode)
        if (!GroupRules.isValidCode(code)) throw InvalidInviteCodeException()
        val group = groups.findByCode(code) ?: throw InvalidInviteCodeException()

        when (groups.addMember(group.id, userId, GroupRules.MAX_MEMBERS, clock.instant())) {
            JoinOutcome.Joined, JoinOutcome.AlreadyMember -> Unit
            JoinOutcome.Full -> throw GroupFullException(GroupRules.MAX_MEMBERS)
        }
        return detail(userId, group.id, zone)
    }

    suspend fun leave(userId: UUID, groupId: UUID) {
        if (!groups.removeMember(groupId, userId)) throw GroupNotFoundException()
    }

    private fun overview(group: Group, members: List<MemberActivity>, viewerId: UUID, zone: ZoneId): GroupOverview {
        val now = clock.instant()
        val viewerToday = now.atZone(zone).toLocalDate()
        return GroupOverview(
            group = group,
            members = members.map { MemberView(it, GroupProgress.memberStatus(it, now)) },
            groupStreak = GroupProgress.streak(members, viewerToday),
            myHabit = members.firstOrNull { it.userId == viewerId }?.habit,
            thisWeek = GroupProgress.week(members, viewerToday),
        )
    }

    private companion object {
        const val MAX_CODE_ATTEMPTS = 5
    }
}
