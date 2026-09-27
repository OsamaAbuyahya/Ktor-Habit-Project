package os.abuyahya.habit.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.*
import io.ktor.server.config.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

data class DatabaseConfig(
    val url: String,
    val user: String,
    val password: String,
    val maxPoolSize: Int,
) {
    companion object {
        fun from(config: ApplicationConfig) = DatabaseConfig(
            url = config.property("database.url").getString(),
            user = config.property("database.user").getString(),
            password = config.property("database.password").getString(),
            maxPoolSize = config.property("database.maxPoolSize").getString().toInt(),
        )
    }
}

/**
 * Creates the connection pool, runs Flyway migrations, and connects Exposed.
 * The pool is closed when the application stops.
 */
fun Application.configureDatabase(): Database {
    val config = DatabaseConfig.from(environment.config)

    val dataSource = HikariDataSource(
        HikariConfig().apply {
            jdbcUrl = config.url
            username = config.user
            password = config.password
            maximumPoolSize = config.maxPoolSize
            connectionTimeout = 5_000 // fail fast instead of waiting 30s (the default)
        }
    )

    Flyway.configure()
        .dataSource(dataSource)
        .locations("classpath:db/migration")
        .load()
        .migrate()

    monitor.subscribe(ApplicationStopped) { dataSource.close() }

    return Database.connect(dataSource)
}

/** Returns true if the database answers a simple query. */
suspend fun Database.isHealthy(): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        transaction(this@isHealthy) {
            maxAttempts = 1 // no retries: a health check must answer quickly
            exec("SELECT 1") { }
        }
    }.isSuccess
}
