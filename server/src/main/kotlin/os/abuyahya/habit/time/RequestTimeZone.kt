package os.abuyahya.habit.time

import io.ktor.server.application.*
import os.abuyahya.habit.api.ApiHeaders
import java.time.DateTimeException
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * The caller's time zone, from the `X-Time-Zone` header ("Asia/Amman").
 * Missing or unknown values fall back to UTC instead of failing the request.
 *
 * Trusting the phone is fine here: changing your time zone moves "today" by a day at most,
 * and the worst case is cheating on your own habit.
 */
fun ApplicationCall.timeZone(): ZoneId {
    val header = request.headers[ApiHeaders.TIME_ZONE] ?: return ZoneOffset.UTC
    return try {
        ZoneId.of(header)
    } catch (e: DateTimeException) {
        ZoneOffset.UTC
    }
}
