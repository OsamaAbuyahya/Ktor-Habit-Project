package os.abuyahya.habit.habits.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import os.abuyahya.habit.api.*
import os.abuyahya.habit.registerUser
import os.abuyahya.habit.testApp
import java.util.UUID
import kotlin.test.*

class HabitRoutesTest {

    private val read = HabitRequest(name = "Read 10 pages", emoji = "📖", color = 2, reminderTime = "21:00")
    private val run = HabitRequest(name = "Morning run", emoji = "🏃", color = 0, reminderTime = null)

    private suspend fun HttpClient.create(token: String, request: HabitRequest) = post(ApiRoutes.HABITS) {
        bearerAuth(token)
        contentType(ContentType.Application.Json)
        setBody(request)
    }

    private suspend fun HttpClient.list(token: String) =
        get(ApiRoutes.HABITS) { bearerAuth(token) }.body<List<HabitDto>>()

    // Create and read

    @Test
    fun createReturnsTheHabit() = testApp { client ->
        val token = client.registerUser()

        val response = client.create(token, read.copy(name = "  Read 10 pages  "))

        assertEquals(HttpStatusCode.Created, response.status)
        val habit = response.body<HabitDto>()
        assertEquals("Read 10 pages", habit.name) // trimmed
        assertEquals("📖", habit.emoji)
        assertEquals(2, habit.color)
        assertEquals("21:00", habit.reminderTime)
        assertTrue(habit.createdAt.endsWith("Z"), "createdAt should be UTC ISO-8601: ${habit.createdAt}")
    }

    @Test
    fun listReturnsOwnHabitsInCreationOrder() = testApp { client ->
        val token = client.registerUser()
        client.create(token, read)
        client.create(token, run)

        assertEquals(listOf("Read 10 pages", "Morning run"), client.list(token).map { it.name })
    }

    @Test
    fun newUserHasNoHabits() = testApp { client ->
        assertEquals(emptyList(), client.list(client.registerUser()))
    }

    @Test
    fun getReturnsOneHabit() = testApp { client ->
        val token = client.registerUser()
        val created = client.create(token, read).body<HabitDto>()

        val response = client.get(ApiRoutes.habit(created.id)) { bearerAuth(token) }

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(created, response.body<HabitDto>())
    }

    @Test
    fun invalidFieldsAreRejected() = testApp { client ->
        val response = client.create(client.registerUser(), HabitRequest(name = "", emoji = "x", color = 9, reminderTime = "25:00"))

        assertEquals(HttpStatusCode.BadRequest, response.status)
        val error = response.body<ApiError>()
        assertEquals(ErrorCodes.VALIDATION_FAILED, error.code)
        assertEquals(setOf("name", "emoji", "color", "reminderTime"), error.fields.map { it.field }.toSet())
    }

    // Update and delete

    @Test
    fun updateReplacesTheFields() = testApp { client ->
        val token = client.registerUser()
        val created = client.create(token, read).body<HabitDto>()

        val response = client.put(ApiRoutes.habit(created.id)) {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(HabitRequest(name = "Read 20 pages", emoji = "📚", color = 3, reminderTime = null))
        }

        assertEquals(HttpStatusCode.OK, response.status)
        val updated = response.body<HabitDto>()
        assertEquals(created.id, updated.id)
        assertEquals("Read 20 pages", updated.name)
        assertEquals("📚", updated.emoji)
        assertEquals(3, updated.color)
        assertNull(updated.reminderTime) // reminder turned off
        assertEquals(created.createdAt, updated.createdAt)
    }

    @Test
    fun deleteRemovesTheHabit() = testApp { client ->
        val token = client.registerUser()
        val created = client.create(token, read).body<HabitDto>()

        val response = client.delete(ApiRoutes.habit(created.id)) { bearerAuth(token) }

        assertEquals(HttpStatusCode.NoContent, response.status)
        assertEquals(HttpStatusCode.NotFound, client.get(ApiRoutes.habit(created.id)) { bearerAuth(token) }.status)
        assertEquals(emptyList(), client.list(token))
    }

    // Authorization: the most important tests in this file

    @Test
    fun usersOnlySeeTheirOwnHabits() = testApp { client ->
        val sara = client.registerUser("Sara")
        val omar = client.registerUser("Omar")
        client.create(sara, read)

        assertEquals(emptyList(), client.list(omar))
    }

    @Test
    fun anotherUsersHabitLooksLikeItDoesNotExist() = testApp { client ->
        val sara = client.registerUser("Sara")
        val omar = client.registerUser("Omar")
        val sarasHabit = client.create(sara, read).body<HabitDto>()
        val path = ApiRoutes.habit(sarasHabit.id)

        // Omar can't read, change or delete it, and gets "not found", not "forbidden".
        val get = client.get(path) { bearerAuth(omar) }
        val put = client.put(path) {
            bearerAuth(omar)
            contentType(ContentType.Application.Json)
            setBody(run)
        }
        val delete = client.delete(path) { bearerAuth(omar) }

        listOf(get, put, delete).forEach { response ->
            assertEquals(HttpStatusCode.NotFound, response.status)
            assertEquals(ErrorCodes.HABIT_NOT_FOUND, response.body<ApiError>().code)
        }
        // And Sara's habit is untouched.
        assertEquals(listOf(sarasHabit), client.list(sara))
    }

    @Test
    fun unknownOrInvalidIdIsNotFound() = testApp { client ->
        val token = client.registerUser()
        listOf(UUID.randomUUID().toString(), "not-a-uuid").forEach { id ->
            val response = client.get(ApiRoutes.habit(id)) { bearerAuth(token) }
            assertEquals(HttpStatusCode.NotFound, response.status, id)
            assertEquals(ErrorCodes.HABIT_NOT_FOUND, response.body<ApiError>().code)
        }
    }

    @Test
    fun habitsNeedALogin() = testApp { client ->
        assertEquals(HttpStatusCode.Unauthorized, client.get(ApiRoutes.HABITS).status)
        assertEquals(HttpStatusCode.Unauthorized, client.post(ApiRoutes.HABITS) {
            contentType(ContentType.Application.Json)
            setBody(read)
        }.status)
    }
}
