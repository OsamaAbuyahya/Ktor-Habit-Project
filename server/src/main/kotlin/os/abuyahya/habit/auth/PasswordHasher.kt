package os.abuyahya.habit.auth

import com.password4j.Argon2Function
import com.password4j.Password
import com.password4j.types.Argon2
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Hashes passwords with Argon2id. We never store or log the password itself.
 * Hashing is slow on purpose (it makes guessing expensive), so it runs on [Dispatchers.Default].
 */
class PasswordHasher {
    // OWASP recommended minimum: 19 MiB memory, 2 iterations, 1 thread.
    private val argon2 = Argon2Function.getInstance(19_456, 2, 1, 32, Argon2.ID)

    // Used when the email doesn't exist, so a login takes the same time either way.
    // Otherwise an attacker could tell which emails have accounts by measuring response time.
    private val dummyHash = Password.hash(UUID.randomUUID().toString()).addRandomSalt(16).with(argon2).result

    suspend fun hash(password: String): String = withContext(Dispatchers.Default) {
        Password.hash(password).addRandomSalt(16).with(argon2).result
    }

    /** Checks [password] against [hash]. With a null hash, it does the same work and returns false. */
    suspend fun verify(password: String, hash: String?): Boolean = withContext(Dispatchers.Default) {
        val matches = Password.check(password, hash ?: dummyHash).with(argon2)
        hash != null && matches
    }
}
