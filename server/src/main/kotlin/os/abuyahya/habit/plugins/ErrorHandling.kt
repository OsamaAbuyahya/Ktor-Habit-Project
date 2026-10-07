package os.abuyahya.habit.plugins

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.auth.api.authErrorResponses
import os.abuyahya.habit.errors.ValidationException
import os.abuyahya.habit.groups.api.groupErrorResponses
import os.abuyahya.habit.habits.api.habitErrorResponses
import os.abuyahya.habit.security.UnauthorizedException

/** Every error leaves the server in the same [ApiError] format. */
fun Application.configureErrorHandling() {
    install(StatusPages) {
        // Shared errors
        exception<ValidationException> { call, e ->
            call.respond(HttpStatusCode.BadRequest, ApiError(ErrorCodes.VALIDATION_FAILED, e.message!!, e.fields))
        }
        exception<UnauthorizedException> { call, e ->
            call.respond(HttpStatusCode.Unauthorized, ApiError(ErrorCodes.UNAUTHORIZED, e.message!!))
        }

        // Each feature maps its own domain errors
        authErrorResponses()
        habitErrorResponses()
        groupErrorResponses()

        // Malformed JSON, missing fields, wrong types.
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ApiError(ErrorCodes.INVALID_BODY, "The request body is not valid"))
        }
        // Anything unexpected: log the details, but don't send them to the client.
        exception<Throwable> { call, e ->
            call.application.log.error("Unhandled error on ${call.request.local.uri}", e)
            call.respond(HttpStatusCode.InternalServerError, ApiError(ErrorCodes.INTERNAL, "Something went wrong"))
        }
        status(HttpStatusCode.NotFound) { call, status ->
            call.respond(status, ApiError(ErrorCodes.NOT_FOUND, "Not found"))
        }
    }
}
