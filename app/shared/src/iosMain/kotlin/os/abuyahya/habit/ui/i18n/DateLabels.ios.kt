package os.abuyahya.habit.ui.i18n

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale

actual fun todayLabel(language: Language): String {
    val formatter = NSDateFormatter()
    // "@numbers=latn" keeps digits as 0-9 in Arabic too, as the design asks.
    formatter.locale = NSLocale(localeIdentifier = if (language == Language.AR) "ar@numbers=latn" else "en_GB")
    formatter.dateFormat = "EEEE d MMMM"
    return formatter.stringFromDate(NSDate())
}

actual fun weekdayLabel(isoDate: String, language: Language): String {
    val parser = NSDateFormatter().apply {
        dateFormat = "yyyy-MM-dd"
        locale = NSLocale(localeIdentifier = "en_US_POSIX")
    }
    val date = parser.dateFromString(isoDate) ?: return ""
    val formatter = NSDateFormatter().apply {
        locale = NSLocale(localeIdentifier = if (language == Language.AR) "ar" else "en_GB")
        dateFormat = if (language == Language.AR) "EEEE" else "EEEEE"
    }
    // "الإثنين" → "إثنين": shorter, fits a 38dp circle, like the design.
    return formatter.stringFromDate(date).removePrefix("ال")
}
