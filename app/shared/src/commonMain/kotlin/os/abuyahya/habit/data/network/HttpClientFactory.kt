package os.abuyahya.habit.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.Json
import os.abuyahya.habit.api.ApiHeaders

/** Where the server runs. Android emulator and iOS simulator reach your Mac differently, so each platform sets it. */
expect val defaultBaseUrl: String

val apiJson = Json {
    // A newer server may add fields; an older app must still read the response.
    ignoreUnknownKeys = true
}

/**
 * @param tokenProvider returns the saved login token, if any. Read for every request, so a new login
 * or a logout takes effect right away.
 * @param timeZoneProvider the phone's time zone ("Asia/Amman"), also read for every request: if the user
 * travels, the next request already uses the new zone, and the server's "today" follows.
 */
fun createHttpClient(
    engine: HttpClientEngine,
    baseUrl: String,
    tokenProvider: () -> String?,
    timeZoneProvider: () -> String = { TimeZone.currentSystemDefault().id },
): HttpClient = HttpClient(engine) {
    expectSuccess = false // we turn error responses into ApiResult ourselves
    install(ContentNegotiation) { json(apiJson) }
    install(HttpTimeout) {
        connectTimeoutMillis = 10_000
        requestTimeoutMillis = 20_000
    }
    defaultRequest {
        url(baseUrl)
        contentType(ContentType.Application.Json)
        tokenProvider()?.let { bearerAuth(it) }
        header(ApiHeaders.TIME_ZONE, timeZoneProvider())
    }
}
