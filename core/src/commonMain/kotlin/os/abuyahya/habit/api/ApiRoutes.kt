package os.abuyahya.habit.api

/** Paths shared by the server (routing) and the app (Ktor client). */
object ApiRoutes {
    private const val V1 = "/api/v1"

    const val HEALTH = "/health"

    const val REGISTER = "$V1/auth/register"
    const val LOGIN = "$V1/auth/login"
    const val ME = "$V1/me"

    const val HABITS = "$V1/habits"
    /** Server route pattern; the app uses [habit]. */
    const val HABIT = "$V1/habits/{id}"
    fun habit(id: String) = "$HABITS/$id"

    /** POST: check in for today. */
    const val HABIT_CHECKINS = "$V1/habits/{id}/checkins"
    fun habitCheckins(id: String) = "$HABITS/$id/checkins"

    /** DELETE: undo today's check-in. */
    const val HABIT_CHECKIN_TODAY = "$V1/habits/{id}/checkins/today"
    fun habitCheckinToday(id: String) = "$HABITS/$id/checkins/today"
}

object GroupRoutes {
    private const val GROUPS = "/api/v1/groups"
    const val LIST = GROUPS
    const val JOIN = "$GROUPS/join"
    /** Server route patterns; the app uses the functions below. */
    const val GROUP = "$GROUPS/{id}"
    const val MY_MEMBERSHIP = "$GROUPS/{id}/members/me"
    /** GET, paginated: `?before=YYYY-MM-DD&limit=14`. */
    const val HISTORY = "$GROUPS/{id}/history"
    fun group(id: String) = "$GROUPS/$id"
    /** DELETE: leave the group. */
    fun myMembership(id: String) = "$GROUPS/$id/members/me"
    fun history(id: String) = "$GROUPS/$id/history"

    const val HISTORY_DEFAULT_LIMIT = 14
    const val HISTORY_MAX_LIMIT = 60
}

object ApiHeaders {
    /**
     * The phone's time zone, as an IANA id like "Asia/Amman". The server uses it to know the user's "today".
     * Missing or unknown values count as UTC.
     */
    const val TIME_ZONE = "X-Time-Zone"
}
