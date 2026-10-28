package os.abuyahya.habit.users.data

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import os.abuyahya.habit.database.query
import os.abuyahya.habit.users.domain.User
import os.abuyahya.habit.users.domain.UserRepository
import java.util.UUID

class ExposedUserRepository(private val database: Database) : UserRepository {

    override suspend fun create(name: String, email: String, passwordHash: String): User? = try {
        database.query {
            UsersTable.insert {
                it[id] = UUID.randomUUID()
                it[UsersTable.name] = name
                it[UsersTable.email] = email
                it[UsersTable.passwordHash] = passwordHash
            }.resultedValues!!.single().toUser()
        }
    } catch (e: ExposedSQLException) {
        // The UNIQUE constraint is the real guard: it also works when two sign-ups race.
        if (e.sqlState == UNIQUE_VIOLATION) null else throw e
    }

    override suspend fun findByEmail(email: String): User? = database.query {
        UsersTable.selectAll().where { UsersTable.email eq email }.singleOrNull()?.toUser()
    }

    override suspend fun findById(id: UUID): User? = database.query {
        UsersTable.selectAll().where { UsersTable.id eq id }.singleOrNull()?.toUser()
    }

    override suspend fun updateTimeZone(id: UUID, timeZone: String) {
        database.query {
            // "AND time_zone <> ?" makes the usual case (same zone as last time) a read, not a write.
            UsersTable.update({ (UsersTable.id eq id) and (UsersTable.timeZone neq timeZone) }) {
                it[UsersTable.timeZone] = timeZone
            }
        }
    }

    private fun ResultRow.toUser() = User(
        id = this[UsersTable.id],
        name = this[UsersTable.name],
        email = this[UsersTable.email],
        passwordHash = this[UsersTable.passwordHash],
        createdAt = this[UsersTable.createdAt],
    )

    private companion object {
        const val UNIQUE_VIOLATION = "23505" // PostgreSQL error code
    }
}
