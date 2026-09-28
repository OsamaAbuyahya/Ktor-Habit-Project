package os.abuyahya.habit.data.storage

/** Simple string storage. The app gets two: one secure (for the login token), one plain (for preferences). */
interface KeyValueStore {
    fun get(key: String): String?
    fun put(key: String, value: String)
    fun remove(key: String)
}

/** Used in tests, and as a safe fallback. Forgets everything when the app closes. */
class InMemoryKeyValueStore : KeyValueStore {
    private val values = mutableMapOf<String, String>()
    override fun get(key: String) = values[key]
    override fun put(key: String, value: String) { values[key] = value }
    override fun remove(key: String) { values.remove(key) }
}
