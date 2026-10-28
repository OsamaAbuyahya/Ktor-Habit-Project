package os.abuyahya.habit.feature.groups

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.ListSerializer
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.GroupDetailDto
import os.abuyahya.habit.api.GroupDto
import os.abuyahya.habit.api.GroupMemberDto
import os.abuyahya.habit.api.GroupRoutes
import os.abuyahya.habit.data.network.apiJson
import os.abuyahya.habit.data.network.createHttpClient
import os.abuyahya.habit.feature.groups.data.GroupApi
import os.abuyahya.habit.feature.groups.data.GroupRepositoryImpl
import os.abuyahya.habit.feature.groups.domain.GroupError
import os.abuyahya.habit.feature.groups.domain.GroupResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class GroupRepositoryImplTest {

    private val json = headersOf(HttpHeaders.ContentType, "application/json")
    private val crew = GroupDto("g1", "Morning Crew", "K7P-2QXM", memberCount = 2, doneTodayCount = 1, groupStreak = 5)
    private val crewDetail = GroupDetailDto("g1", "Morning Crew", "K7P-2QXM", listOf(GroupMemberDto("u1", "Layla", isYou = true, doneToday = true)))

    private fun repository(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        GroupRepositoryImpl(GroupApi(createHttpClient(MockEngine(handler), "http://test", tokenProvider = { "t" })))

    private fun MockRequestHandleScope.ok(body: String, status: HttpStatusCode = HttpStatusCode.OK) = respond(body, status, json)
    private fun MockRequestHandleScope.error(status: HttpStatusCode, code: String) =
        respond(apiJson.encodeToString(ApiError.serializer(), ApiError(code, "x")), status, json)
    private fun list(vararg groups: GroupDto) = apiJson.encodeToString(ListSerializer(GroupDto.serializer()), groups.toList())
    private val detailJson = apiJson.encodeToString(GroupDetailDto.serializer(), crewDetail)

    @Test
    fun refreshLoadsGroupsWithProgress() = runTest {
        val repo = repository { ok(list(crew)) }
        repo.refresh()
        val group = repo.groups.value!!.single()
        assertEquals(5, group.groupStreak)
        assertEquals(1, group.doneTodayCount)
    }

    @Test
    fun joiningReloadsTheList() = runTest {
        val paths = mutableListOf<String>()
        val repo = repository { request ->
            paths += "${request.method.value} ${request.url.encodedPath}"
            if (request.method == HttpMethod.Post) ok(detailJson) else ok(list(crew))
        }

        val joined = repo.join("K7P-2QXM")

        assertIs<GroupResult.Success<*>>(joined)
        assertEquals(listOf("POST ${GroupRoutes.JOIN}", "GET ${GroupRoutes.LIST}"), paths)
        assertEquals(1, repo.groups.value?.size)
    }

    @Test
    fun leavingRemovesFromTheList() = runTest {
        val repo = repository { request -> if (request.method == HttpMethod.Delete) respond("", HttpStatusCode.NoContent) else ok(list(crew)) }
        repo.refresh()

        repo.leave("g1")

        assertTrue(repo.groups.value!!.isEmpty())
    }

    @Test
    fun errorsAreMapped() = runTest {
        suspend fun joinError(status: HttpStatusCode, code: String) =
            (repository { error(status, code) }.join("K7P-2QXM") as GroupResult.Failure).error

        assertEquals(GroupError.InvalidCode, joinError(HttpStatusCode.NotFound, ErrorCodes.INVITE_CODE_INVALID))
        assertEquals(GroupError.Full, joinError(HttpStatusCode.Conflict, ErrorCodes.GROUP_FULL))
        assertEquals(GroupError.NotFound, joinError(HttpStatusCode.NotFound, ErrorCodes.GROUP_NOT_FOUND))
        assertEquals(GroupError.Unauthorized, joinError(HttpStatusCode.Unauthorized, ErrorCodes.UNAUTHORIZED))
    }
}
