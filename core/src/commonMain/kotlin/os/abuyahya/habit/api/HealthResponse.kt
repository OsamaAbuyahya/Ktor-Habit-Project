package os.abuyahya.habit.api

import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(
    val status: String,
)
