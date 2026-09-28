package os.abuyahya.habit.data.network

// The iOS simulator shares your Mac's network, so localhost works. A real iPhone needs your Mac's Wi-Fi IP, or the deployed server.
actual val defaultBaseUrl: String = "http://localhost:8080"
