package os.abuyahya.habit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import os.abuyahya.habit.feature.auth.domain.SessionState
import os.abuyahya.habit.feature.auth.domain.usecase.LogoutUseCase
import os.abuyahya.habit.feature.auth.domain.usecase.ObserveSessionUseCase
import os.abuyahya.habit.feature.auth.domain.usecase.RestoreSessionUseCase
import os.abuyahya.habit.feature.settings.domain.usecase.ObserveLanguageUseCase
import os.abuyahya.habit.feature.settings.domain.usecase.ToggleLanguageUseCase
import os.abuyahya.habit.ui.i18n.Language

data class AppState(
    val language: Language,
    val session: SessionState,
)

sealed interface AppIntent {
    data object ToggleLanguage : AppIntent
    data object Logout : AppIntent
}

/** The app root: which language, and whether to show the logged-out flow or the home screen. */
class AppViewModel(
    observeSession: ObserveSessionUseCase,
    observeLanguage: ObserveLanguageUseCase,
    restoreSession: RestoreSessionUseCase,
    private val toggleLanguage: ToggleLanguageUseCase,
    private val logout: LogoutUseCase,
) : ViewModel() {

    val state: StateFlow<AppState> = combine(observeLanguage(), observeSession(), ::AppState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AppState(observeLanguage().value, observeSession().value),
        )

    init {
        viewModelScope.launch { restoreSession() }
    }

    fun onIntent(intent: AppIntent) {
        when (intent) {
            AppIntent.ToggleLanguage -> toggleLanguage()
            AppIntent.Logout -> logout()
        }
    }
}
