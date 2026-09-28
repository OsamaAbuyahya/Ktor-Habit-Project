package os.abuyahya.habit.feature.settings.domain

import kotlinx.coroutines.flow.StateFlow
import os.abuyahya.habit.ui.i18n.Language

interface LanguageRepository {
    val language: StateFlow<Language>
    fun set(language: Language)
}
