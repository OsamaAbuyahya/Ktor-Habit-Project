package os.abuyahya.habit.feature.auth.domain.usecase

import os.abuyahya.habit.api.RegisterRequest
import os.abuyahya.habit.feature.auth.domain.AuthError
import os.abuyahya.habit.feature.auth.domain.AuthRepository
import os.abuyahya.habit.feature.auth.domain.AuthResult
import os.abuyahya.habit.validation.UserRules

/**
 * Creates an account. Checks the form with the shared `UserRules` first (the same rules the server uses),
 * so most mistakes are shown without a network call.
 */
class RegisterUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(name: String, email: String, password: String): AuthResult {
        val errors = UserRules.validateRegister(RegisterRequest(name, email, password))
        if (errors.isNotEmpty()) return AuthResult.Failure(AuthError.Validation(errors))
        return repository.register(name, email, password)
    }
}
