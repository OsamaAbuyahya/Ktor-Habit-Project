package os.abuyahya.habit.users

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import os.abuyahya.habit.database.query
import java.util.UUID

class UserRepository(private val database: Database) {

    /** Returns the new user, or null if the email is already used. */
    suspend fun create(name: String, email: String, passwordHash: String): User? = try {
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

    suspend fun findByEmail(email: String): User? = database.query {
        UsersTable.selectAll().where { UsersTable.email eq email }.singleOrNull()?.toUser()
    }

    suspend fun findById(id: UUID): User? = database.query {
        UsersTable.selectAll().where { UsersTable.id eq id }.singleOrNull()?.toUser()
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
