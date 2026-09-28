package os.abuyahya.habit.data.session

import os.abuyahya.habit.api.UserDto
import kotlin.concurrent.Volatile
import os.abuyahya.habit.data.network.apiJson
import os.abuyahya.habit.data.storage.KeyValueStore

/** Saves the login token and the user in secure storage, so the user stays logged in after a restart. */
class SessionStore(private val secureStore: KeyValueStore) {

    /** Kept in memory too: the HTTP client reads it for every request. */
    @Volatile
    var token: String? = secureStore.get(KEY_TOKEN)
        private set

    fun savedUser(): UserDto? = secureStore.get(KEY_USER)?.let {
        runCatching { apiJson.decodeFromString(UserDto.serializer(), it) }.getOrNull()
    }

    fun save(token: String, user: UserDto) {
        secureStore.put(KEY_TOKEN, token)
        secureStore.put(KEY_USER, apiJson.encodeToString(UserDto.serializer(), user))
        this.token = token
    }

    fun updateUser(user: UserDto) {
        secureStore.put(KEY_USER, apiJson.encodeToString(UserDto.serializer(), user))
    }

    fun clear() {
        secureStore.remove(KEY_TOKEN)
        secureStore.remove(KEY_USER)
        token = null
    }

    private companion object {
        const val KEY_TOKEN = "session_token"
        const val KEY_USER = "session_user"
    }
}
