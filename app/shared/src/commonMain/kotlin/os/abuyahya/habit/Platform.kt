package os.abuyahya.habit

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform