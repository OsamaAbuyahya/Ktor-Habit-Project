package os.abuyahya.habit.data.network

// The URL from -Phayya.apiUrl if set (e.g. Railway); otherwise local development.
// The iOS simulator shares your Mac's network, so localhost works. A real iPhone needs your Mac's Wi-Fi IP, or the deployed server.
actual val defaultBaseUrl: String = CONFIGURED_API_URL.ifEmpty { "http://localhost:8080" }
