package os.abuyahya.habit.auth.domain

import java.util.UUID

/*
 * What AuthService needs from the outside world. The domain defines these interfaces;
 * `security/` implements them (argon2, JWT). Tests use simple fakes.
 */

interface PasswordHasher {
    suspend fun hash(password: String): String

    /** Checks [password] against [hash]. With a null hash it must still do the same work, then return false. */
    suspend fun verify(password: String, hash: String?): Boolean
}

interface TokenIssuer {
    fun issue(userId: UUID): String
}
