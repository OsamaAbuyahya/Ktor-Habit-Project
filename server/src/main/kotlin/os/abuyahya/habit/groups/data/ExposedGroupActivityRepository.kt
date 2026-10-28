package os.abuyahya.habit.groups.data

import org.jetbrains.exposed.v1.core.JoinType
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.select
import os.abuyahya.habit.database.query
import os.abuyahya.habit.groups.domain.GroupActivityRepository
import os.abuyahya.habit.groups.domain.MemberActivity
import os.abuyahya.habit.groups.domain.SharedHabit
import os.abuyahya.habit.habits.data.CheckinsTable
import os.abuyahya.habit.habits.data.HabitsTable
import os.abuyahya.habit.users.data.UsersTable
import java.time.DateTimeException
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID

/**
 * One query for everything, instead of the "N+1" pattern:
 *
 *   N+1 (slow):  1 query for the members, then 1 query PER member for their habit and check-ins.
 *                A group of 8 → 9 queries; a list of 5 groups → 41 queries.
 *   JOIN (here): 1 query, whatever the number of groups or members.
 *
 * LEFT JOINs keep members who haven't shared a habit (or never checked in): their habit columns are NULL.
 */
class ExposedGroupActivityRepository(private val database: Database) : GroupActivityRepository {

    override suspend fun activity(groupIds: Collection<UUID>): Map<UUID, List<MemberActivity>> {
        if (groupIds.isEmpty()) return emptyMap()
        val rows = database.query {
            GroupMembersTable
                .join(UsersTable, JoinType.INNER, GroupMembersTable.userId, UsersTable.id)
                .join(HabitsTable, JoinType.LEFT, additionalConstraint = {
                    (HabitsTable.userId eq GroupMembersTable.userId) and (HabitsTable.groupId eq GroupMembersTable.groupId)
                })
                .join(CheckinsTable, JoinType.LEFT, HabitsTable.id, CheckinsTable.habitId)
                .select(
                    GroupMembersTable.groupId, GroupMembersTable.userId, GroupMembersTable.joinedAt,
                    UsersTable.name, UsersTable.timeZone,
                    HabitsTable.id, HabitsTable.emoji, HabitsTable.name,
                    CheckinsTable.date,
                )
                .where { GroupMembersTable.groupId inList groupIds }
                .toList()
        }

        // One row per (member, check-in date): fold them back into one MemberActivity per member.
        return rows
            .groupBy { it[GroupMembersTable.groupId] to it[GroupMembersTable.userId] }
            .map { (key, memberRows) ->
                val first = memberRows.first()
                val habitId = first.getOrNull(HabitsTable.id)
                key.first to MemberActivity(
                    userId = key.second,
                    name = first[UsersTable.name],
                    timeZone = zoneOf(first[UsersTable.timeZone]),
                    joinedAt = first[GroupMembersTable.joinedAt],
                    habit = habitId?.let { SharedHabit(it, first[HabitsTable.emoji], first[HabitsTable.name]) },
                    checkInDates = memberRows.mapNotNull { it.getOrNull(CheckinsTable.date) }.toSet(),
                )
            }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, members) -> members.sortedBy { it.joinedAt } }
    }

    private fun zoneOf(id: String): ZoneId = try {
        ZoneId.of(id)
    } catch (e: DateTimeException) {
        ZoneOffset.UTC
    }
}
