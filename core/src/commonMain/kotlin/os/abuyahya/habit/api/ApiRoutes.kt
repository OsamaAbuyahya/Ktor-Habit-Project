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
}
