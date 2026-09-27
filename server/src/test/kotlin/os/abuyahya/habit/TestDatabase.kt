package os.abuyahya.habit

import io.ktor.server.config.*
import org.testcontainers.postgresql.PostgreSQLContainer

/** One PostgreSQL container shared by all tests, started on first use. */
object TestDatabase {
    private val container by lazy {
        PostgreSQLContainer("postgres:18-alpine").apply { start() }
    }

    fun config() = MapApplicationConfig(
        "database.url" to container.jdbcUrl,
        "database.user" to container.username,
        "database.password" to container.password,
        "database.maxPoolSize" to "2",
    )
}
