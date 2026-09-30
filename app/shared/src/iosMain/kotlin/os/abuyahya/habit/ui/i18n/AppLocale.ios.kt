package os.abuyahya.habit.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

actual object LocalAppLocale {
    private const val LANGUAGES_KEY = "AppleLanguages"
    private val default = NSLocale.preferredLanguages.first() as String
    private val locale = staticCompositionLocalOf { default }

    actual val current: String
        @Composable get() = locale.current

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        val language = value ?: default
        // Compose resources on iOS follow the app's preferred languages.
        if (value == null) {
            NSUserDefaults.standardUserDefaults.removeObjectForKey(LANGUAGES_KEY)
        } else {
            NSUserDefaults.standardUserDefaults.setObject(listOf(language), LANGUAGES_KEY)
        }
        return locale.provides(language)
    }
}
