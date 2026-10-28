package os.abuyahya.habit.feature.habits.presentation.form

import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.error_habit_name_empty
import habit_app.app.shared.generated.resources.error_name_too_long
import org.jetbrains.compose.resources.StringResource
import os.abuyahya.habit.validation.HabitRules

/** The icons offered in the form, from the design. */
val HabitEmojis = listOf("🏃", "📖", "💧", "🕌", "🧘", "🥗", "✍️", "😴")

/** A group the habit can be shared with. */
data class GroupOption(val id: String, val name: String)

data class HabitFormState(
    /** Null when creating a new habit. */
    val habitId: String? = null,
    val name: String = "",
    val emoji: String = "📖",
    val color: Int = 2,
    val reminderOn: Boolean = true,
    /** "HH:mm", kept even while the reminder is off, so turning it back on restores it. */
    val reminderTime: String = "08:00",
    /** The group to share with, or null for "Just me". */
    val groupId: String? = null,
    val groups: List<GroupOption> = emptyList(),
    val nameProblem: HabitNameProblem? = null,
    /** Loading an existing habit to edit. */
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isOffline: Boolean = false,
    val showDeleteDialog: Boolean = false,
) {
    val isEdit: Boolean get() = habitId != null
    val nameLength: Int get() = name.length
    val nameTooLong: Boolean get() = name.length > HabitRules.NAME_MAX_LENGTH
}

enum class HabitNameProblem(val resource: StringResource) {
    Required(Res.string.error_habit_name_empty),
    TooLong(Res.string.error_name_too_long),
}

sealed interface HabitFormIntent {
    data class NameChanged(val value: String) : HabitFormIntent
    data class EmojiPicked(val emoji: String) : HabitFormIntent
    data class ColorPicked(val color: Int) : HabitFormIntent
    data object ReminderToggled : HabitFormIntent
    data class ReminderTimePicked(val time: String) : HabitFormIntent
    data class GroupPicked(val groupId: String?) : HabitFormIntent
    data object Save : HabitFormIntent
    data object DeleteClicked : HabitFormIntent
    data object DeleteConfirmed : HabitFormIntent
    data object DeleteDismissed : HabitFormIntent
}

sealed interface HabitFormEffect {
    /** Close the form and say "Habit saved". */
    data object Saved : HabitFormEffect
    /** Close the form and say "Habit deleted". */
    data object Deleted : HabitFormEffect
    /** The habit is gone (deleted on another phone): just close the form. */
    data object Gone : HabitFormEffect
    data object ShowGenericError : HabitFormEffect
}
