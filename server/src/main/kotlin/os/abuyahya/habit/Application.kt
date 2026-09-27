package os.abuyahya.habit

import io.ktor.server.application.*
import io.ktor.server.netty.*
import os.abuyahya.habit.auth.AuthService
import os.abuyahya.habit.auth.JwtConfig
import os.abuyahya.habit.auth.JwtService
import os.abuyahya.habit.auth.PasswordHasher
import os.abuyahya.habit.auth.configureAuthentication
import os.abuyahya.habit.database.configureDatabase
import os.abuyahya.habit.errors.configureErrorHandling
import os.abuyahya.habit.users.UserRepository

fun main(args: Array<String>) {
    EngineMain.main(args)
}

fun Application.module() {
    val database = configureDatabase()

    // Dependencies are created by hand for now. When there are many more, Koin can do this for us.
    val jwtService = JwtService(JwtConfig.from(environment.config))
    val userRepository = UserRepository(database)
    val authService = AuthService(userRepository, PasswordHasher(), jwtService)

    configureSerialization()
    configureErrorHandling()
    configureAuthentication(jwtService)
    configureRouting(database, authService, userRepository)
}
