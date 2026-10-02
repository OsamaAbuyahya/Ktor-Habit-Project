package os.abuyahya.habit.feature.settings.domain.usecase

import kotlinx.coroutines.flow.StateFlow
import os.abuyahya.habit.feature.settings.domain.LanguageRepository
import os.abuyahya.habit.ui.i18n.Language

class ObserveLanguageUseCase(private val repository: LanguageRepository) {
    operator fun invoke(): StateFlow<Language> = repository.language
}

/** The Welcome screen's button: English ⇄ Arabic. */
class ToggleLanguageUseCase(private val repository: LanguageRepository) {
    operator fun invoke() {
        repository.set(if (repository.language.value == Language.AR) Language.EN else Language.AR)
    }
}

/** The Profile screen's language choice. */
class SetLanguageUseCase(private val repository: LanguageRepository) {
    operator fun invoke(language: Language) = repository.set(language)
}
