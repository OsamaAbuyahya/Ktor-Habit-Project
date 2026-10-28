package os.abuyahya.habit.auth.domain

import kotlinx.coroutines.runBlocking
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.errors.ValidationException
import os.abuyahya.habit.users.domain.User
import os.abuyahya.habit.users.domain.UserRepository
import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Unit tests: no HTTP, no database, no argon2. Fast, and they test only the rules. */
class AuthServiceTest {

    private class FakeUserRepository : UserRepository {
        val users = mutableListOf<User>()
        override suspend fun create(name: String, email: String, passwordHash: String): User? {
            if (users.any { it.email == email }) return null
            return User(UUID.randomUUID(), name, email, passwordHash, Instant.EPOCH).also { users += it }
        }
        override suspend fun findByEmail(email: String) = users.firstOrNull { it.email == email }
        override suspend fun findById(id: UUID) = users.firstOrNull { it.id == id }
        override suspend fun updateTimeZone(id: UUID, timeZone: String) = Unit
    }

    /** "Hashes" by adding a prefix, and records every check so tests can see it happened. */
    private class FakePasswordHasher : PasswordHasher {
        val verifyCalls = mutableListOf<String?>()
        override suspend fun hash(password: String) = "hashed:$password"
        override suspend fun verify(password: String, hash: String?): Boolean {
            verifyCalls += hash
            return hash == "hashed:$password"
        }
    }

    private class FakeTokenIssuer : TokenIssuer {
        override fun issue(userId: UUID) = "token-for-$userId"
    }

    private val users = FakeUserRepository()
    private val hasher = FakePasswordHasher()
    private val service = AuthService(users, hasher, FakeTokenIssuer())

    @Test
    fun registerSavesTrimmedNameNormalizedEmailAndHash() = runBlocking {
        val session = service.register("  Sara  ", " Sara@Example.com ", "password123")

        assertEquals("Sara", session.user.name)
        assertEquals("sara@example.com", session.user.email)
        assertEquals("hashed:password123", session.user.passwordHash)
        assertEquals("token-for-${session.user.id}", session.token)
    }

    @Test
    fun registerRejectsInvalidFieldsBeforeSaving() = runBlocking {
        val error = assertFailsWith<ValidationException> { service.register("", "x", "short") }

        assertEquals(
            setOf(
                FieldError("name", ErrorCodes.NAME_EMPTY),
                FieldError("email", ErrorCodes.EMAIL_INVALID),
                FieldError("password", ErrorCodes.PASSWORD_TOO_SHORT),
            ),
            error.fields.toSet(),
        )
        assertTrue(users.users.isEmpty())
    }

    @Test
    fun registerWithUsedEmailFails() = runBlocking {
        service.register("Sara", "sara@example.com", "password123")
        assertFailsWith<EmailTakenException> { service.register("Other", "SARA@example.com", "password456") }
        Unit
    }

    @Test
    fun loginWithCorrectPasswordReturnsSession() = runBlocking {
        val registered = service.register("Sara", "sara@example.com", "password123")
        val session = service.login("Sara@Example.com", "password123")
        assertEquals(registered.user, session.user)
    }

    @Test
    fun loginWithWrongPasswordFails() = runBlocking {
        service.register("Sara", "sara@example.com", "password123")
        assertFailsWith<InvalidCredentialsException> { service.login("sara@example.com", "wrong-password1") }
        Unit
    }

    @Test
    fun loginWithUnknownEmailStillChecksAPassword() = runBlocking {
        assertFailsWith<InvalidCredentialsException> { service.login("nobody@example.com", "password123") }
        // A check still ran (with no hash), so this takes as long as a wrong password.
        assertEquals(listOf<String?>(null), hasher.verifyCalls)
    }

    @Test
    fun loginWithHugePasswordFailsWithoutHashing() = runBlocking {
        assertFailsWith<InvalidCredentialsException> { service.login("sara@example.com", "x".repeat(10_000)) }
        assertTrue(hasher.verifyCalls.isEmpty())
    }
}
