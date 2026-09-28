package os.abuyahya.habit.di

import android.content.Context
import com.russhwolf.settings.SharedPreferencesSettings
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import os.abuyahya.habit.data.AndroidSecureStore
import os.abuyahya.habit.data.storage.KeyValueStore
import os.abuyahya.habit.data.storage.SettingsKeyValueStore
import java.util.Locale

actual val platformModule: Module = module {
    single<KeyValueStore>(Stores.Secure) { AndroidSecureStore(androidContext()) }
    single<KeyValueStore>(Stores.Plain) {
        SettingsKeyValueStore(SharedPreferencesSettings(androidContext().getSharedPreferences("hayya_prefs", Context.MODE_PRIVATE)))
    }
    single<HttpClientEngine> { OkHttp.create() }
    single(named("deviceLanguage")) { Locale.getDefault().language }
}

/** Call once from the Android `Application`. */
fun initKoinAndroid(context: Context) {
    initKoin { androidContext(context) }
}
