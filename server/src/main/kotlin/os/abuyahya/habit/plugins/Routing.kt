package os.abuyahya.habit.plugins

import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.v1.jdbc.Database
import os.abuyahya.habit.auth.api.authRoutes
import os.abuyahya.habit.auth.domain.AuthService
import os.abuyahya.habit.groups.api.groupRoutes
import os.abuyahya.habit.groups.domain.GroupService
import os.abuyahya.habit.habits.api.habitRoutes
import os.abuyahya.habit.habits.domain.HabitService
import os.abuyahya.habit.health.healthRoutes
import os.abuyahya.habit.security.JWT_AUTH
import os.abuyahya.habit.time.TimeZoneSync
import os.abuyahya.habit.users.api.userRoutes
import os.abuyahya.habit.users.domain.UserService

/** Connects every feature's routes. Public routes first, then the ones that need a login. */
fun Application.configureRouting(
    database: Database,
    authService: AuthService,
    userService: UserService,
    habitService: HabitService,
    groupService: GroupService,
) {
    routing {
        healthRoutes(database)
        authRoutes(authService)

        authenticate(JWT_AUTH) {
            install(TimeZoneSync) { save = userService::updateTimeZone }
            userRoutes(userService)
            habitRoutes(habitService)
            groupRoutes(groupService)
        }
    }
}
