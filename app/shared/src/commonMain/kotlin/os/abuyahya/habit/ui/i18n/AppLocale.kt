package os.abuyahya.habit.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.key

/**
 * Lets the app use a different language than the phone, for `stringResource()`.
 * Compose resources normally follow the phone's language; each platform overrides that here.
 * Pattern from the Compose Multiplatform docs ("Localizing strings").
 */
expect object LocalAppLocale {
    val current: String @Composable get
    @Composable infix fun provides(value: String?): ProvidedValue<*>
}

/** Shows [content] with texts in [language]. Changing the language reloads every text on screen. */
@Composable
fun AppLocale(language: Language, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppLocale provides language.code) {
        // A new key rebuilds the content, so every stringResource() reads the new language.
        key(language) { content() }
    }
}
