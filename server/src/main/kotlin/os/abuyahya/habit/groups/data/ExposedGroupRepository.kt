package os.abuyahya.habit.groups.data

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import os.abuyahya.habit.database.query
import os.abuyahya.habit.groups.domain.Group
import os.abuyahya.habit.groups.domain.GroupRepository
import os.abuyahya.habit.groups.domain.JoinOutcome
import os.abuyahya.habit.habits.data.HabitsTable
import java.time.Instant
import java.util.UUID

class ExposedGroupRepository(private val database: Database) : GroupRepository {

    override suspend fun create(name: String, inviteCode: String, creatorId: UUID, now: Instant): Group? = try {
        // One transaction: either the group AND its first member are saved, or nothing is.
        database.query {
            val group = GroupsTable.insert {
                it[id] = UUID.randomUUID()
                it[GroupsTable.name] = name
                it[GroupsTable.inviteCode] = inviteCode
                it[createdAt] = now
            }.resultedValues!!.single().toGroup()
            GroupMembersTable.insert {
                it[groupId] = group.id
                it[userId] = creatorId
                it[joinedAt] = now
            }
            group
        }
    } catch (e: ExposedSQLException) {
        // The UNIQUE invite_code was taken: the service tries another code.
        if (e.sqlState == UNIQUE_VIOLATION) null else throw e
    }

    override suspend fun findByCode(inviteCode: String): Group? = database.query {
        GroupsTable.selectAll().where { GroupsTable.inviteCode eq inviteCode }.singleOrNull()?.toGroup()
    }

    override suspend fun findForMember(groupId: UUID, userId: UUID): Group? = database.query {
        // One query: the group, only if this user is in it (a JOIN on the membership).
        (GroupsTable innerJoin GroupMembersTable)
            .selectAll()
            .where { (GroupsTable.id eq groupId) and (GroupMembersTable.userId eq userId) }
            .singleOrNull()
            ?.toGroup()
    }

    override suspend fun listForUser(userId: UUID): List<Group> = database.query {
        (GroupMembersTable innerJoin GroupsTable)
            .selectAll()
            .where { GroupMembersTable.userId eq userId }
            .orderBy(GroupMembersTable.joinedAt to SortOrder.ASC)
            .map { it.toGroup() }
    }

    override suspend fun addMember(groupId: UUID, userId: UUID, maxMembers: Int, now: Instant): JoinOutcome = database.query {
        // SELECT ... FOR UPDATE locks this group's row until the transaction ends.
        // A second join for the same group waits here, so "count, then insert" can't run twice at once
        // and the group can never get past maxMembers.
        GroupsTable.selectAll().where { GroupsTable.id eq groupId }.forUpdate().single()

        if (isMemberNow(groupId, userId)) return@query JoinOutcome.AlreadyMember
        val count = GroupMembersTable.selectAll().where { GroupMembersTable.groupId eq groupId }.count()
        if (count >= maxMembers) return@query JoinOutcome.Full

        GroupMembersTable.insert {
            it[GroupMembersTable.groupId] = groupId
            it[GroupMembersTable.userId] = userId
            it[GroupMembersTable.joinedAt] = now
        }
        JoinOutcome.Joined
    }

    override suspend fun removeMember(groupId: UUID, userId: UUID): Boolean = database.query {
        // Same lock: two last members leaving at once can't both miss deleting the empty group.
        val group = GroupsTable.selectAll().where { GroupsTable.id eq groupId }.forUpdate().singleOrNull()
            ?: return@query false
        val removed = GroupMembersTable.deleteWhere {
            (GroupMembersTable.groupId eq groupId) and (GroupMembersTable.userId eq userId)
        } > 0
        if (removed) {
            // Their habit stays theirs, just not shared with this group anymore.
            HabitsTable.update({ (HabitsTable.userId eq userId) and (HabitsTable.groupId eq groupId) }) {
                it[HabitsTable.groupId] = null
            }
        }
        if (removed && GroupMembersTable.selectAll().where { GroupMembersTable.groupId eq groupId }.empty()) {
            GroupsTable.deleteWhere { GroupsTable.id eq group[GroupsTable.id] }
        }
        removed
    }

    override suspend fun isMember(groupId: UUID, userId: UUID): Boolean = database.query { isMemberNow(groupId, userId) }

    /** Inside an open transaction. */
    private fun isMemberNow(groupId: UUID, userId: UUID): Boolean =
        !GroupMembersTable.selectAll()
            .where { (GroupMembersTable.groupId eq groupId) and (GroupMembersTable.userId eq userId) }
            .empty()

    private fun ResultRow.toGroup() = Group(
        id = this[GroupsTable.id],
        name = this[GroupsTable.name],
        inviteCode = this[GroupsTable.inviteCode],
        createdAt = this[GroupsTable.createdAt],
    )

    private companion object {
        const val UNIQUE_VIOLATION = "23505" // PostgreSQL error code
    }
}
