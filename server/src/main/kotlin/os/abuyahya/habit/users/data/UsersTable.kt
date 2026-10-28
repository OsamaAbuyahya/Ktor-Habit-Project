package os.abuyahya.habit.users.data

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.java.javaUUID
import org.jetbrains.exposed.v1.javatime.CurrentTimestamp
import org.jetbrains.exposed.v1.javatime.timestamp

/** Mirrors the `users` table created in `V1__create_users.sql`. Flyway owns the schema, not Exposed. */
object UsersTable : Table("users") {
    val id = javaUUID("id")
    val name = varchar("name", 50)
    val email = varchar("email", 254)
    val passwordHash = text("password_hash")
    /** IANA id like "Asia/Amman", from the app's X-Time-Zone header. */
    val timeZone = varchar("time_zone", 64)
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)

    override val primaryKey = PrimaryKey(id)
}
