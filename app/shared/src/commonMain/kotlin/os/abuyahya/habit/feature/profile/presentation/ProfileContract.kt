package os.abuyahya.habit.feature.profile.presentation

import os.abuyahya.habit.ui.i18n.Language

data class ProfileState(
    val name: String = "",
    val email: String = "",
    val language: Language = Language.EN,
)

sealed interface ProfileIntent {
    data class LanguagePicked(val language: Language) : ProfileIntent
    data object Logout : ProfileIntent
}
