package os.abuyahya.habit.groups.domain

import java.util.UUID

interface GroupRepository {
    /**
     * Creates the group with its creator as the first member, in one transaction.
     * Returns null if [inviteCode] is already used (rare), so the caller can try another code.
     */
    suspend fun create(name: String, inviteCode: String, creatorId: UUID): Group?

    suspend fun findByCode(inviteCode: String): Group?

    /** The group, only if [userId] is a member. The authorization rule, like habits. */
    suspend fun findForMember(groupId: UUID, userId: UUID): GroupDetail?

    suspend fun listForUser(userId: UUID): List<GroupSummary>

    /**
     * Adds the member only if the group has fewer than [maxMembers], atomically:
     * two people joining at the same moment can never make the group bigger than [maxMembers].
     */
    suspend fun addMember(groupId: UUID, userId: UUID, maxMembers: Int): JoinOutcome

    /** Removes the member; deletes the group if nobody is left. Returns false if they weren't a member. */
    suspend fun removeMember(groupId: UUID, userId: UUID): Boolean
}
