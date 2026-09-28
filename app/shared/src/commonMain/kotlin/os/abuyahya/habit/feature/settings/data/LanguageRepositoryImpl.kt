package os.abuyahya.habit.feature.settings.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import os.abuyahya.habit.data.storage.KeyValueStore
import os.abuyahya.habit.feature.settings.domain.LanguageRepository
import os.abuyahya.habit.ui.i18n.Language

/** Starts from the phone's language, and remembers the user's choice. */
class LanguageRepositoryImpl(
    private val store: KeyValueStore,
    deviceLanguageCode: String,
) : LanguageRepository {
    private val _language = MutableStateFlow(
        Language.fromCode(store.get(KEY)) ?: Language.fromCode(deviceLanguageCode) ?: Language.EN
    )
    override val language: StateFlow<Language> = _language.asStateFlow()

    override fun set(language: Language) {
        store.put(KEY, language.code)
        _language.value = language
    }

    private companion object {
        const val KEY = "language"
    }
}
