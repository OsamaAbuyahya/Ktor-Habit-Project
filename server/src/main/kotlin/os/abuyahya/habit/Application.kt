package os.abuyahya.habit

import io.ktor.server.application.*
import io.ktor.server.netty.*
import os.abuyahya.habit.database.configureDatabase

fun main(args: Array<String>) {
    EngineMain.main(args)
}

fun Application.module() {
    val database = configureDatabase()
    configureSerialization()
    configureRouting(database)
}
