package os.abuyahya.habit.feature.auth.data

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.api.AuthResponse
import os.abuyahya.habit.api.LoginRequest
import os.abuyahya.habit.api.RegisterRequest
import os.abuyahya.habit.api.UserDto
import os.abuyahya.habit.data.network.ApiResult
import os.abuyahya.habit.data.network.apiCall

/** The auth endpoints. Paths and models come from `core`, the same code the server uses. */
class AuthApi(private val client: HttpClient) {
    suspend fun register(request: RegisterRequest): ApiResult<AuthResponse> =
        apiCall { client.post(ApiRoutes.REGISTER) { setBody(request) } }

    suspend fun login(request: LoginRequest): ApiResult<AuthResponse> =
        apiCall { client.post(ApiRoutes.LOGIN) { setBody(request) } }

    suspend fun me(): ApiResult<UserDto> =
        apiCall { client.get(ApiRoutes.ME) }
}
