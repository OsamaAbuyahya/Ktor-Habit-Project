package os.abuyahya.habit.data.network

// The URL from -Phayya.apiUrl if set (e.g. Railway); otherwise local development.
// 10.0.2.2 is the Android emulator's address for your Mac. A real phone needs your Mac's Wi-Fi IP, or the deployed server.
actual val defaultBaseUrl: String = CONFIGURED_API_URL.ifEmpty { "http://10.0.2.2:8080" }
