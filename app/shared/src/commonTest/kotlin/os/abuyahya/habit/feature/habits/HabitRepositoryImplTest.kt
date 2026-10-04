package os.abuyahya.habit.feature.habits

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
import kotlinx.io.IOException
import kotlinx.serialization.builtins.ListSerializer
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ApiHeaders
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.HabitDto
import os.abuyahya.habit.data.network.apiJson
import os.abuyahya.habit.data.network.createHttpClient
import os.abuyahya.habit.feature.habits.data.HabitApi
import os.abuyahya.habit.feature.habits.data.HabitRepositoryImpl
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.feature.habits.domain.HabitError
import os.abuyahya.habit.feature.habits.domain.HabitInput
import os.abuyahya.habit.feature.habits.domain.HabitResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HabitRepositoryImplTest {

    private val json = headersOf(HttpHeaders.ContentType, "application/json")
    private val read = HabitDto("h1", "Read", "📖", 2, "21:00", "2026-09-30T10:00:00Z")
    private val run = HabitDto("h2", "Run", "🏃", 0, null, "2026-09-30T11:00:00Z")

    private fun repository(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        HabitRepositoryImpl(HabitApi(createHttpClient(MockEngine(handler), "http://test", tokenProvider = { "token" })))

    private fun MockRequestHandleScope.ok(body: String, status: HttpStatusCode = HttpStatusCode.OK) = respond(body, status, json)
    private fun MockRequestHandleScope.error(status: HttpStatusCode, code: String) =
        respond(apiJson.encodeToString(ApiError.serializer(), ApiError(code, "x")), status, json)
    private fun list(vararg habits: HabitDto) = apiJson.encodeToString(ListSerializer(HabitDto.serializer()), habits.toList())
    private fun one(habit: HabitDto) = apiJson.encodeToString(HabitDto.serializer(), habit)

    @Test
    fun startsEmptyAndRefreshLoadsTheList() = runTest {
        val repo = repository { ok(list(read, run)) }
        assertNull(repo.habits.value)

        assertEquals(HabitResult.Success(Unit), repo.refresh())

        assertEquals(listOf("Read", "Run"), repo.habits.value?.map { it.name })
    }

    @Test
    fun createAddsToTheSharedList() = runTest {
        val repo = repository { request ->
            if (request.method == HttpMethod.Post) ok(one(run), HttpStatusCode.Created) else ok(list(read))
        }
        repo.refresh()

        repo.create(HabitInput("Run", "🏃", 0, null))

        assertEquals(listOf("h1", "h2"), repo.habits.value?.map { it.id })
    }

    @Test
    fun updateReplacesInTheSharedList() = runTest {
        val renamed = read.copy(name = "Read 20 pages")
        val repo = repository { request -> if (request.method == HttpMethod.Put) ok(one(renamed)) else ok(list(read, run)) }
        repo.refresh()

        repo.update("h1", HabitInput("Read 20 pages", "📖", 2, "21:00"))

        assertEquals(listOf("Read 20 pages", "Run"), repo.habits.value?.map { it.name })
    }

    @Test
    fun deleteRemovesFromTheSharedList() = runTest {
        val repo = repository { request ->
            when {
                request.method == HttpMethod.Delete -> respond("", HttpStatusCode.NoContent)
                else -> ok(list(read, run))
            }
        }
        repo.refresh()

        assertEquals(HabitResult.Success(Unit), repo.delete("h1"))

        assertEquals(listOf("h2"), repo.habits.value?.map { it.id })
    }

    @Test
    fun deletingAnAlreadyDeletedHabitStillRemovesIt() = runTest {
        val repo = repository { request ->
            if (request.method == HttpMethod.Delete) error(HttpStatusCode.NotFound, ErrorCodes.HABIT_NOT_FOUND) else ok(list(read))
        }
        repo.refresh()

        assertEquals(HabitResult.Failure(HabitError.NotFound), repo.delete("h1"))
        assertEquals(emptyList<Habit>(), repo.habits.value)
    }

    @Test
    fun errorsAreMapped() = runTest {
        suspend fun errorFor(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
            (repository(handler).get("h1") as HabitResult.Failure).error

        assertEquals(HabitError.NotFound, errorFor { error(HttpStatusCode.NotFound, ErrorCodes.HABIT_NOT_FOUND) })
        assertEquals(HabitError.Unauthorized, errorFor { error(HttpStatusCode.Unauthorized, ErrorCodes.UNAUTHORIZED) })
        assertEquals(HabitError.Network, errorFor { throw IOException("offline") })
        assertEquals(HabitError.Unknown, errorFor { error(HttpStatusCode.InternalServerError, ErrorCodes.INTERNAL) })
    }

    @Test
    fun requestsGoToTheHabitRoutes() = runTest {
        val paths = mutableListOf<String>()
        val repo = repository { request -> paths += "${request.method.value} ${request.url.encodedPath}"; ok(one(read)) }

        repo.get("h1")
        repo.update("h1", HabitInput("Read", "📖", 2, null))

        assertEquals(listOf("GET ${ApiRoutes.habit("h1")}", "PUT ${ApiRoutes.habit("h1")}"), paths)
    }

    @Test
    fun checkInUpdatesStreakInTheSharedList() = runTest {
        val checkedIn = read.copy(doneToday = true, currentStreak = 4, bestStreak = 4)
        val repo = repository { request ->
            when {
                request.url.encodedPath == ApiRoutes.habitCheckins("h1") -> ok(one(checkedIn), HttpStatusCode.Created)
                else -> ok(list(read, run))
            }
        }
        repo.refresh()

        repo.checkIn("h1")

        val habit = repo.habits.value!!.first { it.id == "h1" }
        assertEquals(true, habit.doneToday)
        assertEquals(4, habit.currentStreak)
    }

    @Test
    fun undoCallsTodaysCheckInRoute() = runTest {
        val paths = mutableListOf<String>()
        val repo = repository { request -> paths += "${request.method.value} ${request.url.encodedPath}"; ok(one(read)) }

        repo.undoCheckIn("h1")

        assertEquals(listOf("DELETE ${ApiRoutes.habitCheckinToday("h1")}"), paths)
    }

    @Test
    fun everyRequestSendsThePhonesTimeZone() = runTest {
        val zones = mutableListOf<String?>()
        val engine = MockEngine { request -> zones += request.headers[ApiHeaders.TIME_ZONE]; ok(list(read)) }
        val client = createHttpClient(engine, "http://test", tokenProvider = { "token" }, timeZoneProvider = { "Asia/Amman" })

        HabitRepositoryImpl(HabitApi(client)).refresh()

        assertEquals(listOf<String?>("Asia/Amman"), zones)
    }

    @Test
    fun clearForgetsTheList() = runTest {
        val repo = repository { ok(list(read)) }
        repo.refresh()
        repo.clear()
        assertNull(repo.habits.value)
    }
}
