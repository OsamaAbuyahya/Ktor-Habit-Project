package os.abuyahya.habit.api

import kotlinx.serialization.Serializable

/**
 * A habit as the app sees it.
 *
 * @param color index into the design's habit colors (0 = Tangerine … 5 = Amber), see `HabitRules.COLOR_COUNT`
 * @param reminderTime the user's local time of day, "HH:mm" (24h), or null for no reminder
 * @param createdAt UTC, ISO-8601
 * @param doneToday checked in on the user's "today" (see `ApiHeaders.TIME_ZONE`)
 * @param currentStreak days in a row up to today, or up to yesterday if today isn't done yet
 * @param bestStreak the longest run ever
 *
 * The three progress fields have defaults, so an app can still read a response from an older server.
 */
@Serializable
data class HabitDto(
    val id: String,
    val name: String,
    val emoji: String,
    val color: Int,
    val reminderTime: String?,
    val createdAt: String,
    val doneToday: Boolean = false,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    /** The group this habit is shared with, or null. */
    val groupId: String? = null,
)

/** Body of `POST /habits` (create) and `PUT /habits/{id}` (replace every field). */
@Serializable
data class HabitRequest(
    val name: String,
    val emoji: String,
    val color: Int,
    val reminderTime: String? = null,
    /**
     * Share this habit with a group you're in, or null for "Just me".
     * Each person shares one habit per group: linking a second one moves the link to it.
     */
    val groupId: String? = null,
)
