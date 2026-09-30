package os.abuyahya.habit.auth.api

import io.ktor.http.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.auth.domain.EmailTakenException
import os.abuyahya.habit.auth.domain.InvalidCredentialsException

/** How auth's domain errors look over HTTP. Registered in `plugins/ErrorHandling.kt`. */
fun StatusPagesConfig.authErrorResponses() {
    exception<EmailTakenException> { call, e ->
        call.respond(HttpStatusCode.Conflict, ApiError(ErrorCodes.EMAIL_TAKEN, e.message!!))
    }
    exception<InvalidCredentialsException> { call, e ->
        call.respond(HttpStatusCode.Unauthorized, ApiError(ErrorCodes.INVALID_CREDENTIALS, e.message!!))
    }
}
