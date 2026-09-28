package os.abuyahya.habit.di

import io.ktor.client.engine.HttpClientEngine
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import os.abuyahya.habit.data.network.createHttpClient
import os.abuyahya.habit.data.network.defaultBaseUrl
import os.abuyahya.habit.data.session.SessionStore
import os.abuyahya.habit.data.storage.KeyValueStore
import os.abuyahya.habit.feature.auth.data.AuthApi
import os.abuyahya.habit.feature.auth.data.AuthRepositoryImpl
import os.abuyahya.habit.AppViewModel
import os.abuyahya.habit.feature.auth.domain.AuthRepository
import os.abuyahya.habit.feature.auth.domain.usecase.LoginUseCase
import os.abuyahya.habit.feature.auth.domain.usecase.LogoutUseCase
import os.abuyahya.habit.feature.auth.domain.usecase.ObserveSessionUseCase
import os.abuyahya.habit.feature.auth.domain.usecase.RegisterUseCase
import os.abuyahya.habit.feature.auth.domain.usecase.RestoreSessionUseCase
import os.abuyahya.habit.feature.settings.data.LanguageRepositoryImpl
import os.abuyahya.habit.feature.settings.domain.LanguageRepository
import os.abuyahya.habit.feature.settings.domain.usecase.ObserveLanguageUseCase
import os.abuyahya.habit.feature.settings.domain.usecase.ToggleLanguageUseCase
import os.abuyahya.habit.feature.auth.presentation.login.LoginViewModel
import os.abuyahya.habit.feature.auth.presentation.signup.SignUpViewModel

/** Names for the two [KeyValueStore]s each platform provides. */
object Stores {
    val Secure = named("secure")
    val Plain = named("plain")
}

/**
 * What each platform must provide:
 * - `KeyValueStore` named [Stores.Secure] (Keystore / Keychain) and [Stores.Plain] (preferences)
 * - an `HttpClientEngine` (OkHttp / Darwin)
 * - the device language code, as a `String` named "deviceLanguage"
 */
expect val platformModule: Module

val appModule = module {
    single { SessionStore(get(Stores.Secure)) }
    single {
        val sessionStore = get<SessionStore>()
        createHttpClient(get<HttpClientEngine>(), defaultBaseUrl, tokenProvider = { sessionStore.token })
    }
    single { AuthApi(get()) }

    // Repositories
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<LanguageRepository> { LanguageRepositoryImpl(get(Stores.Plain), get(named("deviceLanguage"))) }

    // Use cases: the only thing ViewModels talk to
    factoryOf(::RegisterUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::ObserveSessionUseCase)
    factoryOf(::RestoreSessionUseCase)
    factoryOf(::ObserveLanguageUseCase)
    factoryOf(::ToggleLanguageUseCase)

    // ViewModels
    viewModelOf(::AppViewModel)
    viewModelOf(::SignUpViewModel)
    viewModelOf(::LoginViewModel)
}

fun initKoin(config: KoinAppDeclaration = {}): KoinApplication = startKoin {
    config()
    modules(platformModule, appModule)
}
