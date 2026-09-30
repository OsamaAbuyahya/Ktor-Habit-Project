package os.abuyahya.habit.plugins

import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(
            Json {
                // A newer app version may send fields this server doesn't know yet. Ignore them instead of failing.
                ignoreUnknownKeys = true
            }
        )
    }
}
