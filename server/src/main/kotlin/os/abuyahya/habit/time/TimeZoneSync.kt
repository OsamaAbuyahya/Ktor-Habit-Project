package os.abuyahya.habit.time

import io.ktor.server.application.*
import io.ktor.server.auth.*
import os.abuyahya.habit.api.ApiHeaders
import os.abuyahya.habit.security.UserPrincipal
import java.time.ZoneId
import java.util.UUID

class TimeZoneSyncConfig {
    var save: suspend (userId: UUID, zone: ZoneId) -> Unit = { _, _ -> }
}

/**
 * Remembers each user's time zone from the `X-Time-Zone` header, so other people's requests can use it
 * (a group shows whether Sara checked in on HER today). Runs right after the login check, on protected routes.
 *
 * Trade-off: this is one small database statement per request. It only writes when the zone changed;
 * with many users, a cache in memory could skip the statement entirely.
 */
val TimeZoneSync = createRouteScopedPlugin("TimeZoneSync", ::TimeZoneSyncConfig) {
    val save = pluginConfig.save
    on(AuthenticationChecked) { call ->
        val userId = call.principal<UserPrincipal>()?.userId ?: return@on
        if (call.request.headers[ApiHeaders.TIME_ZONE] == null) return@on
        save(userId, call.timeZone())
    }
}
