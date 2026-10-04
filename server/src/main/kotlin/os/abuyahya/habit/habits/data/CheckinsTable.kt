package os.abuyahya.habit.habits.data

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.java.javaUUID
import org.jetbrains.exposed.v1.javatime.CurrentTimestamp
import org.jetbrains.exposed.v1.javatime.date
import org.jetbrains.exposed.v1.javatime.timestamp

/** Mirrors `V3__create_checkins.sql`. */
object CheckinsTable : Table("checkins") {
    val habitId = javaUUID("habit_id").references(HabitsTable.id, onDelete = ReferenceOption.CASCADE)
    val date = date("date")
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)

    override val primaryKey = PrimaryKey(habitId, date)
}
