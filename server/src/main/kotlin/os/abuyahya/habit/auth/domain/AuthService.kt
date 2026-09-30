package os.abuyahya.habit.auth.domain

import os.abuyahya.habit.api.RegisterRequest
import os.abuyahya.habit.errors.ValidationException
import os.abuyahya.habit.users.domain.User
import os.abuyahya.habit.users.domain.UserRepository
import os.abuyahya.habit.validation.UserRules

/** A logged-in user and their token. */
data class AuthSession(val user: User, val token: String)

class AuthService(
    private val users: UserRepository,
    private val passwordHasher: PasswordHasher,
    private val tokenIssuer: TokenIssuer,
) {
    suspend fun register(name: String, email: String, password: String): AuthSession {
        val errors = UserRules.validateRegister(RegisterRequest(name, email, password))
        if (errors.isNotEmpty()) throw ValidationException(errors)

        val user = users.create(
            name = name.trim(),
            email = UserRules.normalizeEmail(email),
            passwordHash = passwordHasher.hash(password),
        ) ?: throw EmailTakenException()

        return AuthSession(user, tokenIssuer.issue(user.id))
    }

    suspend fun login(email: String, password: String): AuthSession {
        // Don't hash huge inputs; no real password can be this long anyway.
        if (password.length > UserRules.PASSWORD_MAX_LENGTH) throw InvalidCredentialsException()

        val user = users.findByEmail(UserRules.normalizeEmail(email))
        // Always verify, even without a user, so both cases take the same time.
        val passwordMatches = passwordHasher.verify(password, user?.passwordHash)
        if (user == null || !passwordMatches) throw InvalidCredentialsException()

        return AuthSession(user, tokenIssuer.issue(user.id))
    }
}
