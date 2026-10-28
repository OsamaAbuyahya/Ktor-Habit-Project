package os.abuyahya.habit

import io.ktor.server.application.*
import io.ktor.server.netty.*
import os.abuyahya.habit.auth.domain.AuthService
import os.abuyahya.habit.database.configureDatabase
import os.abuyahya.habit.groups.data.ExposedGroupActivityRepository
import os.abuyahya.habit.groups.data.ExposedGroupRepository
import os.abuyahya.habit.groups.domain.GroupService
import os.abuyahya.habit.groups.domain.SecureInviteCodeGenerator
import os.abuyahya.habit.habits.data.ExposedCheckinRepository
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
import java.time.Clock

fun main(args: Array<String>) {
    EngineMain.main(args)
}

/** @param clock the current time; tests pass a fixed one. */
fun Application.module(clock: Clock = Clock.systemUTC()) {
    val database = configureDatabase()

    // Dependencies are created by hand for now. When there are many more, Koin can do this for us.
    // data
    val userRepository = ExposedUserRepository(database)
    val habitRepository = ExposedHabitRepository(database)
    val checkinRepository = ExposedCheckinRepository(database)
    val groupRepository = ExposedGroupRepository(database)
    val groupActivityRepository = ExposedGroupActivityRepository(database)
    // security
    val jwtService = JwtService(JwtConfig.from(environment.config))
    // domain
    val userService = UserService(userRepository)
    val authService = AuthService(userRepository, Argon2PasswordHasher(), jwtService)
    val habitService = HabitService(habitRepository, checkinRepository, groupRepository, clock)
    val groupService = GroupService(groupRepository, groupActivityRepository, SecureInviteCodeGenerator(), clock)

    configureSerialization()
    configureErrorHandling()
    configureSecurity(jwtService)
    configureRouting(database, authService, userService, habitService, groupService)
}
