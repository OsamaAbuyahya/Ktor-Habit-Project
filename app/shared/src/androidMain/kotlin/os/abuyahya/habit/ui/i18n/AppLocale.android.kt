package os.abuyahya.habit.ui.i18n

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import java.util.Locale

actual object LocalAppLocale {
    private var default: Locale? = null

    actual val current: String
        @Composable get() = Locale.getDefault().toString()

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        val isPreview = LocalInspectionMode.current
        if (default == null) default = Locale.getDefault()
        val locale = value?.let { Locale.forLanguageTag(it) } ?: default!!
        
        if (!isPreview) {
            Locale.setDefault(locale)
        }

        // Compose resources read the language from the configuration, so give it one with our locale.
        val configuration = Configuration(LocalConfiguration.current).apply { setLocale(locale) }
        
        if (!isPreview) {
            val resources = LocalContext.current.resources
            @Suppress("DEPRECATION") // still the simplest way to update resources for this activity
            resources.updateConfiguration(configuration, resources.displayMetrics)
        }
        return LocalConfiguration.provides(configuration)
    }
}
