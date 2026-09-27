package os.abuyahya.habit.auth

import os.abuyahya.habit.api.AuthResponse
import os.abuyahya.habit.api.LoginRequest
import os.abuyahya.habit.api.RegisterRequest
import os.abuyahya.habit.errors.EmailTakenException
import os.abuyahya.habit.errors.InvalidCredentialsException
import os.abuyahya.habit.errors.ValidationException
import os.abuyahya.habit.users.UserRepository
import os.abuyahya.habit.users.toDto
import os.abuyahya.habit.validation.UserRules

class AuthService(
    private val users: UserRepository,
    private val passwordHasher: PasswordHasher,
    private val jwtService: JwtService,
) {
    suspend fun register(request: RegisterRequest): AuthResponse {
        val errors = UserRules.validateRegister(request)
        if (errors.isNotEmpty()) throw ValidationException(errors)

        val user = users.create(
            name = request.name.trim(),
            email = UserRules.normalizeEmail(request.email),
            passwordHash = passwordHasher.hash(request.password),
        ) ?: throw EmailTakenException()

        return AuthResponse(token = jwtService.createToken(user.id), user = user.toDto())
    }

    suspend fun login(request: LoginRequest): AuthResponse {
        // Don't hash huge inputs; no real password can be this long anyway.
        if (request.password.length > UserRules.PASSWORD_MAX_LENGTH) throw InvalidCredentialsException()

        val user = users.findByEmail(UserRules.normalizeEmail(request.email))
        val passwordMatches = passwordHasher.verify(request.password, user?.passwordHash)

        // Same error for "no such email" and "wrong password", so nobody can check which emails are registered.
        if (user == null || !passwordMatches) throw InvalidCredentialsException()

        return AuthResponse(token = jwtService.createToken(user.id), user = user.toDto())
    }
}
