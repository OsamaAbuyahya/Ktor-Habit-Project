package os.abuyahya.habit.groups.domain

import java.time.Instant
import java.util.UUID

interface GroupRepository {
    /**
     * Creates the group with its creator as the first member, in one transaction.
     * Returns null if [inviteCode] is already used (rare), so the caller can try another code.
     * @param now when it happens, from the service's clock (not the database's `now()`, so both always agree).
     */
    suspend fun create(name: String, inviteCode: String, creatorId: UUID, now: Instant): Group?

    suspend fun findByCode(inviteCode: String): Group?

    /** The group, only if [userId] is a member. The authorization rule, like habits. */
    suspend fun findForMember(groupId: UUID, userId: UUID): Group?

    /** The user's groups, in the order they joined them. Members and progress come from [GroupActivityRepository]. */
    suspend fun listForUser(userId: UUID): List<Group>

    suspend fun isMember(groupId: UUID, userId: UUID): Boolean

    /**
     * Adds the member only if the group has fewer than [maxMembers], atomically:
     * two people joining at the same moment can never make the group bigger than [maxMembers].
     */
    suspend fun addMember(groupId: UUID, userId: UUID, maxMembers: Int, now: Instant): JoinOutcome

    /**
     * Removes the member and unshares their habit from this group; deletes the group if nobody is left.
     * Returns false if they weren't a member.
     */
    suspend fun removeMember(groupId: UUID, userId: UUID): Boolean
}
