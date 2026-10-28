package os.abuyahya.habit.ui.i18n

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

actual fun todayLabel(language: Language): String {
    // "-u-nu-latn" keeps digits as 0-9 in Arabic too, as the design asks.
    val locale = Locale.forLanguageTag(if (language == Language.AR) "ar-u-nu-latn" else "en-GB")
    return LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM", locale))
}

actual fun weekdayLabel(isoDate: String, language: Language): String {
    val day = LocalDate.parse(isoDate).dayOfWeek
    return if (language == Language.AR) {
        // "الإثنين" → "إثنين": shorter, fits a 38dp circle, like the design.
        day.getDisplayName(java.time.format.TextStyle.FULL, Locale.forLanguageTag("ar")).removePrefix("ال")
    } else {
        day.getDisplayName(java.time.format.TextStyle.NARROW, Locale.ENGLISH)
    }
}
