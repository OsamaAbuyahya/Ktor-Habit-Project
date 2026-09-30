package os.abuyahya.habit

import io.ktor.server.application.*
import io.ktor.server.netty.*
import os.abuyahya.habit.auth.domain.AuthService
import os.abuyahya.habit.database.configureDatabase
import os.abuyahya.habit.habits.data.ExposedHabitRepository
import os.abuyahya.habit.habits.domain.HabitService
import os.abuyahya.habit.plugins.configureErrorHandling
import os.abuyahya.habit.plugins.configureRouting
import os.abuyahya.habit.plugins.configureSecurity
import os.abuyahya.habit.plugins.configureSerialization
import os.abuyahya.habit.security.Argon2PasswordHasher
import os.abuyahya.habit.security.JwtConfig
import os.abuyahya.habit.security.JwtService
import os.abuyahya.habit.users.data.ExposedUserRepository
import os.abuyahya.habit.users.domain.UserService

fun main(args: Array<String>) {
    EngineMain.main(args)
}

fun Application.module() {
    val database = configureDatabase()

    // Dependencies are created by hand for now. When there are many more, Koin can do this for us.
    // data
    val userRepository = ExposedUserRepository(database)
    val habitRepository = ExposedHabitRepository(database)
    // security
    val jwtService = JwtService(JwtConfig.from(environment.config))
    // domain
    val userService = UserService(userRepository)
    val authService = AuthService(userRepository, Argon2PasswordHasher(), jwtService)
    val habitService = HabitService(habitRepository)

    configureSerialization()
    configureErrorHandling()
    configureSecurity(jwtService)
    configureRouting(database, authService, userService, habitService)
}
