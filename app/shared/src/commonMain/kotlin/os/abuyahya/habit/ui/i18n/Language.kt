package os.abuyahya.habit.ui.i18n

enum class Language(val code: String) {
    EN("en"),
    AR("ar");

    companion object {
        fun fromCode(code: String?): Language? = entries.firstOrNull { it.code == code }
    }
}
