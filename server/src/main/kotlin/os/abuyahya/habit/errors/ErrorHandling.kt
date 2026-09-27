package os.abuyahya.habit.errors

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ErrorCodes

/** Every error leaves the server in the same [ApiError] format. */
fun Application.configureErrorHandling() {
    install(StatusPages) {
        exception<AppException> { call, e ->
            call.respond(e.status, ApiError(e.code, e.message, e.fields))
        }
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
