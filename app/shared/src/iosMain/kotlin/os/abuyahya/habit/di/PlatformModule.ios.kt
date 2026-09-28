package os.abuyahya.habit.di

import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings
import com.russhwolf.settings.NSUserDefaultsSettings
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import os.abuyahya.habit.data.storage.KeyValueStore
import os.abuyahya.habit.data.storage.SettingsKeyValueStore
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

@OptIn(ExperimentalSettingsImplementation::class)
actual val platformModule: Module = module {
    // The Keychain is iOS's encrypted storage for secrets.
    single<KeyValueStore>(Stores.Secure) { SettingsKeyValueStore(KeychainSettings(service = "os.abuyahya.habit.session")) }
    single<KeyValueStore>(Stores.Plain) { SettingsKeyValueStore(NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)) }
    single<HttpClientEngine> { Darwin.create() }
    single(named("deviceLanguage")) {
        // "ar-JO" -> "ar"
        (NSLocale.preferredLanguages.firstOrNull() as? String)?.substringBefore('-') ?: "en"
    }
}
