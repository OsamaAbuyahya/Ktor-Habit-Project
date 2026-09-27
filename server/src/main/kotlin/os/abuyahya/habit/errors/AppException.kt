package os.abuyahya.habit.errors

import io.ktor.http.*
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError

/**
 * An expected error that becomes an [os.abuyahya.habit.api.ApiError] response.
 * Throw one of these from a service; `configureErrorHandling` turns it into JSON.
 */
sealed class AppException(
    val status: HttpStatusCode,
    val code: String,
    override val message: String,
    val fields: List<FieldError> = emptyList(),
) : RuntimeException(message)

class ValidationException(fields: List<FieldError>) :
    AppException(HttpStatusCode.BadRequest, ErrorCodes.VALIDATION_FAILED, "Some fields are invalid", fields)

class EmailTakenException :
    AppException(HttpStatusCode.Conflict, ErrorCodes.EMAIL_TAKEN, "An account with this email already exists")

class InvalidCredentialsException :
    AppException(HttpStatusCode.Unauthorized, ErrorCodes.INVALID_CREDENTIALS, "Email or password is wrong")

class UnauthorizedException :
    AppException(HttpStatusCode.Unauthorized, ErrorCodes.UNAUTHORIZED, "Missing or invalid token")
