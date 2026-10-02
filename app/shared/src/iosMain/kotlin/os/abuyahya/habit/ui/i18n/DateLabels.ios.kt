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
