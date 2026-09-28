package os.abuyahya.habit.feature.settings

import os.abuyahya.habit.data.storage.InMemoryKeyValueStore
import os.abuyahya.habit.feature.settings.data.LanguageRepositoryImpl
import os.abuyahya.habit.feature.settings.domain.usecase.ToggleLanguageUseCase
import os.abuyahya.habit.ui.i18n.Language
import kotlin.test.Test
import kotlin.test.assertEquals

class LanguageTest {

    @Test
    fun startsWithDeviceLanguageWhenSupported() {
        assertEquals(Language.AR, LanguageRepositoryImpl(InMemoryKeyValueStore(), "ar").language.value)
    }

    @Test
    fun fallsBackToEnglishForOtherLanguages() {
        assertEquals(Language.EN, LanguageRepositoryImpl(InMemoryKeyValueStore(), "fr").language.value)
    }

    @Test
    fun toggleSwitchesAndIsRemembered() {
        val store = InMemoryKeyValueStore()
        val repository = LanguageRepositoryImpl(store, "en")

        ToggleLanguageUseCase(repository)()

        assertEquals(Language.AR, repository.language.value)
        // A new start (same storage, English phone) keeps the user's choice.
        assertEquals(Language.AR, LanguageRepositoryImpl(store, "en").language.value)
    }
}
