package os.abuyahya.habit.feature.auth.domain.usecase

import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.feature.auth.domain.AuthError
import os.abuyahya.habit.feature.auth.domain.AuthRepository
import os.abuyahya.habit.feature.auth.domain.AuthResult
import os.abuyahya.habit.validation.UserRules

/** Logs in. Only checks that the email looks right and a password was typed; the server checks the rest. */
class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): AuthResult {
        val errors = buildList {
            if (!UserRules.isValidEmail(email)) add(FieldError("email", ErrorCodes.EMAIL_INVALID))
            if (password.isEmpty()) add(FieldError("password", ErrorCodes.PASSWORD_EMPTY))
        }
        if (errors.isNotEmpty()) return AuthResult.Failure(AuthError.Validation(errors))
        return repository.login(email, password)
    }
}
