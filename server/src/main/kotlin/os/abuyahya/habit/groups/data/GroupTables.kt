package os.abuyahya.habit.groups.data

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.java.javaUUID
import org.jetbrains.exposed.v1.javatime.CurrentTimestamp
import org.jetbrains.exposed.v1.javatime.timestamp
import os.abuyahya.habit.users.data.UsersTable

/** Mirrors `V4__create_groups.sql`. */
object GroupsTable : Table("groups") {
    val id = javaUUID("id")
    val name = varchar("name", 40)
    val inviteCode = varchar("invite_code", 7)
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)

    override val primaryKey = PrimaryKey(id)
}

object GroupMembersTable : Table("group_members") {
    val groupId = javaUUID("group_id").references(GroupsTable.id, onDelete = ReferenceOption.CASCADE)
    val userId = javaUUID("user_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    val joinedAt = timestamp("joined_at").defaultExpression(CurrentTimestamp)

    override val primaryKey = PrimaryKey(groupId, userId)
}
