package os.abuyahya.habit.groups.domain

import os.abuyahya.habit.errors.ValidationException
import os.abuyahya.habit.validation.GroupRules
import java.util.UUID

class GroupService(
    private val groups: GroupRepository,
    private val codes: InviteCodeGenerator,
) {
    /** Creates a group; the creator becomes its first member. */
    suspend fun create(userId: UUID, name: String): GroupDetail {
        val errors = GroupRules.validateName(name)
        if (errors.isNotEmpty()) throw ValidationException(errors)

        // With 27 billion codes a collision is very rare, but possible: try a few new codes before giving up.
        repeat(MAX_CODE_ATTEMPTS) {
            val group = groups.create(name.trim(), codes.next(), userId)
            if (group != null) return detail(userId, group.id)
        }
        error("Could not find a free invite code after $MAX_CODE_ATTEMPTS attempts")
    }

    suspend fun list(userId: UUID): List<GroupSummary> = groups.listForUser(userId)

    suspend fun detail(userId: UUID, groupId: UUID): GroupDetail =
        groups.findForMember(groupId, userId) ?: throw GroupNotFoundException()

    /** Joins by code. Joining a group you're already in is fine: you just get the group back. */
    suspend fun join(userId: UUID, typedCode: String): GroupDetail {
        val code = GroupRules.normalizeCode(typedCode)
        if (!GroupRules.isValidCode(code)) throw InvalidInviteCodeException()
        val group = groups.findByCode(code) ?: throw InvalidInviteCodeException()

        when (groups.addMember(group.id, userId, GroupRules.MAX_MEMBERS)) {
            JoinOutcome.Joined, JoinOutcome.AlreadyMember -> Unit
            JoinOutcome.Full -> throw GroupFullException(GroupRules.MAX_MEMBERS)
        }
        return detail(userId, group.id)
    }

    suspend fun leave(userId: UUID, groupId: UUID) {
        if (!groups.removeMember(groupId, userId)) throw GroupNotFoundException()
    }

    private companion object {
        const val MAX_CODE_ATTEMPTS = 5
    }
}
