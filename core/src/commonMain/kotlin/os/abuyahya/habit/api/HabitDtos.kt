package os.abuyahya.habit.api

import kotlinx.serialization.Serializable

/**
 * A habit as the app sees it.
 *
 * @param color index into the design's habit colors (0 = Tangerine … 5 = Amber), see `HabitRules.COLOR_COUNT`
 * @param reminderTime the user's local time of day, "HH:mm" (24h), or null for no reminder
 * @param createdAt UTC, ISO-8601
 */
@Serializable
data class HabitDto(
    val id: String,
    val name: String,
    val emoji: String,
    val color: Int,
    val reminderTime: String?,
    val createdAt: String,
)

/** Body of `POST /habits` (create) and `PUT /habits/{id}` (replace every field). */
@Serializable
data class HabitRequest(
    val name: String,
    val emoji: String,
    val color: Int,
    val reminderTime: String? = null,
)
