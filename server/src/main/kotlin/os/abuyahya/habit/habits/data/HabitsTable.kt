package os.abuyahya.habit.habits.data

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.java.javaUUID
import org.jetbrains.exposed.v1.javatime.CurrentTimestamp
import org.jetbrains.exposed.v1.javatime.time
import org.jetbrains.exposed.v1.javatime.timestamp
import os.abuyahya.habit.groups.data.GroupsTable
import os.abuyahya.habit.users.data.UsersTable

/** Mirrors `V2__create_habits.sql` and `V5__...sql` (group_id). Flyway owns the schema, not Exposed. */
object HabitsTable : Table("habits") {
    val id = javaUUID("id")
    val userId = javaUUID("user_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    val name = varchar("name", 50)
    val emoji = varchar("emoji", 16)
    val color = short("color")
    val reminderTime = time("reminder_time").nullable()
    val groupId = javaUUID("group_id").references(GroupsTable.id, onDelete = ReferenceOption.SET_NULL).nullable()
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)
    val updatedAt = timestamp("updated_at").defaultExpression(CurrentTimestamp)

    override val primaryKey = PrimaryKey(id)
}
