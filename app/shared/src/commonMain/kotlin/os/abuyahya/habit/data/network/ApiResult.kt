package os.abuyahya.habit.data.network

import co.touchlab.kermit.Logger
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import os.abuyahya.habit.api.ApiError

/** The outcome of one API call. Screens never see exceptions from the network layer. */
sealed interface ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>

    /** The server answered with an error status. [error] is null if the body wasn't an [ApiError]. */
    data class HttpError(val status: Int, val error: ApiError?) : ApiResult<Nothing>

    /** No answer: offline, timeout, server down. */
    data class NetworkError(val cause: Throwable) : ApiResult<Nothing>
}

/** Runs [request] and turns every outcome into an [ApiResult]. */
suspend inline fun <reified T> apiCall(request: () -> HttpResponse): ApiResult<T> {
    val response = try {
        request()
    } catch (e: CancellationException) {
        throw e // never swallow coroutine cancellation
    } catch (e: Exception) {
        // The user only sees "offline", so keep the real reason in the log.
        Logger.withTag("Api").w(e) { "Request failed before a response: ${e::class.simpleName}: ${e.message}" }
        return ApiResult.NetworkError(e)
    }
    return if (response.status.isSuccess()) {
        try {
            ApiResult.Success(response.body<T>())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiResult.HttpError(response.status.value, error = null)
        }
    } else {
        val error = try {
            response.body<ApiError>()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        ApiResult.HttpError(response.status.value, error)
    }
}
