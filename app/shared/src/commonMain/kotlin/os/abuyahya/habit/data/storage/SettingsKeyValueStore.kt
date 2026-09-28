package os.abuyahya.habit.data.storage

import com.russhwolf.settings.Settings

/** Plain storage on top of multiplatform-settings: SharedPreferences on Android, NSUserDefaults on iOS. */
class SettingsKeyValueStore(private val settings: Settings) : KeyValueStore {
    override fun get(key: String): String? = settings.getStringOrNull(key)
    override fun put(key: String, value: String) = settings.putString(key, value)
    override fun remove(key: String) = settings.remove(key)
}
