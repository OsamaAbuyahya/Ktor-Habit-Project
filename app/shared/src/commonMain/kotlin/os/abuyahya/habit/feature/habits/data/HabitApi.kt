package os.abuyahya.habit.feature.habits.data

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.api.HabitDto
import os.abuyahya.habit.api.HabitRequest
import os.abuyahya.habit.data.network.ApiResult
import os.abuyahya.habit.data.network.apiCall

/** The habit endpoints. The login token is added by the HTTP client for every request. */
class HabitApi(private val client: HttpClient) {
    suspend fun list(): ApiResult<List<HabitDto>> = apiCall { client.get(ApiRoutes.HABITS) }
    suspend fun get(id: String): ApiResult<HabitDto> = apiCall { client.get(ApiRoutes.habit(id)) }
    suspend fun create(request: HabitRequest): ApiResult<HabitDto> =
        apiCall { client.post(ApiRoutes.HABITS) { setBody(request) } }
    suspend fun update(id: String, request: HabitRequest): ApiResult<HabitDto> =
        apiCall { client.put(ApiRoutes.habit(id)) { setBody(request) } }
    suspend fun delete(id: String): ApiResult<Unit> = apiCall { client.delete(ApiRoutes.habit(id)) }
    suspend fun checkIn(id: String): ApiResult<HabitDto> = apiCall { client.post(ApiRoutes.habitCheckins(id)) }
    suspend fun undoCheckIn(id: String): ApiResult<HabitDto> = apiCall { client.delete(ApiRoutes.habitCheckinToday(id)) }
}
