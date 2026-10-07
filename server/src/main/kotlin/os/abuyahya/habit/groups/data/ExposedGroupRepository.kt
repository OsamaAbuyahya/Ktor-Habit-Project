package os.abuyahya.habit.groups.data

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import os.abuyahya.habit.database.query
import os.abuyahya.habit.groups.domain.Group
import os.abuyahya.habit.groups.domain.GroupDetail
import os.abuyahya.habit.groups.domain.GroupMember
import os.abuyahya.habit.groups.domain.GroupRepository
import os.abuyahya.habit.groups.domain.GroupSummary
import os.abuyahya.habit.groups.domain.JoinOutcome
import os.abuyahya.habit.users.data.UsersTable
import java.util.UUID

class ExposedGroupRepository(private val database: Database) : GroupRepository {

    override suspend fun create(name: String, inviteCode: String, creatorId: UUID): Group? = try {
        // One transaction: either the group AND its first member are saved, or nothing is.
        database.query {
            val group = GroupsTable.insert {
                it[id] = UUID.randomUUID()
                it[GroupsTable.name] = name
                it[GroupsTable.inviteCode] = inviteCode
            }.resultedValues!!.single().toGroup()
            GroupMembersTable.insert {
                it[groupId] = group.id
                it[userId] = creatorId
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

    override suspend fun findForMember(groupId: UUID, userId: UUID): GroupDetail? = database.query {
        if (!isMember(groupId, userId)) return@query null
        val group = GroupsTable.selectAll().where { GroupsTable.id eq groupId }.single().toGroup()
        // One query with a JOIN gets every member's name, not one query per member.
        val members = (GroupMembersTable innerJoin UsersTable)
            .select(GroupMembersTable.userId, UsersTable.name, GroupMembersTable.joinedAt)
            .where { GroupMembersTable.groupId eq groupId }
            .orderBy(GroupMembersTable.joinedAt to SortOrder.ASC)
            .map { GroupMember(it[GroupMembersTable.userId], it[UsersTable.name], it[GroupMembersTable.joinedAt]) }
        GroupDetail(group, members)
    }

    override suspend fun listForUser(userId: UUID): List<GroupSummary> = database.query {
        val groups = (GroupMembersTable innerJoin GroupsTable)
            .selectAll()
            .where { GroupMembersTable.userId eq userId }
            .orderBy(GroupMembersTable.joinedAt to SortOrder.ASC)
            .map { it.toGroup() }
        if (groups.isEmpty()) return@query emptyList()

        // Member counts for ALL these groups in one query (GROUP BY), instead of one count per group.
        val memberCount = GroupMembersTable.groupId.count()
        val counts = GroupMembersTable
            .select(GroupMembersTable.groupId, memberCount)
            .where { GroupMembersTable.groupId inList groups.map { it.id } }
            .groupBy(GroupMembersTable.groupId)
            .associate { it[GroupMembersTable.groupId] to it[memberCount].toInt() }

        groups.map { GroupSummary(it, counts[it.id] ?: 0) }
    }

    override suspend fun addMember(groupId: UUID, userId: UUID, maxMembers: Int): JoinOutcome = database.query {
        // SELECT ... FOR UPDATE locks this group's row until the transaction ends.
        // A second join for the same group waits here, so "count, then insert" can't run twice at once
        // and the group can never get past maxMembers.
        GroupsTable.selectAll().where { GroupsTable.id eq groupId }.forUpdate().single()

        if (isMember(groupId, userId)) return@query JoinOutcome.AlreadyMember
        val count = GroupMembersTable.selectAll().where { GroupMembersTable.groupId eq groupId }.count()
        if (count >= maxMembers) return@query JoinOutcome.Full

        GroupMembersTable.insert {
            it[GroupMembersTable.groupId] = groupId
            it[GroupMembersTable.userId] = userId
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
        if (removed && GroupMembersTable.selectAll().where { GroupMembersTable.groupId eq groupId }.empty()) {
            GroupsTable.deleteWhere { GroupsTable.id eq group[GroupsTable.id] }
        }
        removed
    }

    private fun isMember(groupId: UUID, userId: UUID): Boolean =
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
