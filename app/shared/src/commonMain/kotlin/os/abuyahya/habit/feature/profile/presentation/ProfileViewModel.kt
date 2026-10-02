package os.abuyahya.habit.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import os.abuyahya.habit.feature.auth.domain.SessionState
import os.abuyahya.habit.feature.auth.domain.usecase.LogoutUseCase
import os.abuyahya.habit.feature.auth.domain.usecase.ObserveSessionUseCase
import os.abuyahya.habit.feature.settings.domain.usecase.ObserveLanguageUseCase
import os.abuyahya.habit.feature.settings.domain.usecase.SetLanguageUseCase

class ProfileViewModel(
    observeSession: ObserveSessionUseCase,
    observeLanguage: ObserveLanguageUseCase,
    private val setLanguage: SetLanguageUseCase,
    private val logout: LogoutUseCase,
) : ViewModel() {

    val state: StateFlow<ProfileState> = combine(observeSession(), observeLanguage()) { session, language ->
        val user = (session as? SessionState.LoggedIn)?.user
        ProfileState(name = user?.name.orEmpty(), email = user?.email.orEmpty(), language = language)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ProfileState())

    fun onIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.LanguagePicked -> setLanguage(intent.language)
            // The session changes, and the app goes back to Welcome by itself.
            ProfileIntent.Logout -> logout()
        }
    }
}
