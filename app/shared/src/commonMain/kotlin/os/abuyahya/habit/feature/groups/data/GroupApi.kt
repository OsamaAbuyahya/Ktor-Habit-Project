package os.abuyahya.habit.feature.groups.data

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import os.abuyahya.habit.api.CreateGroupRequest
import os.abuyahya.habit.api.GroupDetailDto
import os.abuyahya.habit.api.GroupDto
import os.abuyahya.habit.api.GroupRoutes
import os.abuyahya.habit.api.JoinGroupRequest
import os.abuyahya.habit.data.network.ApiResult
import os.abuyahya.habit.data.network.apiCall

class GroupApi(private val client: HttpClient) {
    suspend fun list(): ApiResult<List<GroupDto>> = apiCall { client.get(GroupRoutes.LIST) }
    suspend fun detail(id: String): ApiResult<GroupDetailDto> = apiCall { client.get(GroupRoutes.group(id)) }
    suspend fun create(name: String): ApiResult<GroupDetailDto> =
        apiCall { client.post(GroupRoutes.LIST) { setBody(CreateGroupRequest(name)) } }
    suspend fun join(code: String): ApiResult<GroupDetailDto> =
        apiCall { client.post(GroupRoutes.JOIN) { setBody(JoinGroupRequest(code)) } }
    suspend fun leave(id: String): ApiResult<Unit> = apiCall { client.delete(GroupRoutes.myMembership(id)) }
}
