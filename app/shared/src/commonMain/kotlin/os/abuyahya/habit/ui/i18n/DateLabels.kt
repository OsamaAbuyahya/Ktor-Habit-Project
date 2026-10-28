package os.abuyahya.habit.ui.i18n

/** Today's date as the Today screen header shows it: "Tuesday 30 September" / "الثلاثاء 30 سبتمبر" (Latin digits). */
expect fun todayLabel(language: Language): String

/** A short weekday for the group's week strip: "M", "T"… in English; "الإثنين" → "إثنين" style short names in Arabic. */
expect fun weekdayLabel(isoDate: String, language: Language): String
