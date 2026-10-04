package os.abuyahya.habit.habits.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import os.abuyahya.habit.api.*
import os.abuyahya.habit.registerUser
import os.abuyahya.habit.testApp
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CheckinRoutesTest {

    private val read = HabitRequest(name = "Read", emoji = "📖", color = 2)

    /** A clock stuck at [time] (UTC), like a server that never moves on. */
    private fun at(time: String): Clock = Clock.fixed(Instant.parse(time), ZoneOffset.UTC)

    private suspend fun HttpClient.newHabit(token: String) = post(ApiRoutes.HABITS) {
        bearerAuth(token)
        contentType(ContentType.Application.Json)
        setBody(read)
    }.body<HabitDto>()

    private suspend fun HttpClient.checkIn(token: String, id: String, zone: String? = null) =
        post(ApiRoutes.habitCheckins(id)) {
            bearerAuth(token)
            zone?.let { header(ApiHeaders.TIME_ZONE, it) }
        }

    private suspend fun HttpClient.habit(token: String, id: String, zone: String? = null) =
        get(ApiRoutes.habit(id)) {
            bearerAuth(token)
            zone?.let { header(ApiHeaders.TIME_ZONE, it) }
        }.body<HabitDto>()

    @Test
    fun checkInMarksTodayDone() = testApp(at("2026-10-03T09:00:00Z")) { client ->
        val token = client.registerUser()
        val habit = client.newHabit(token)
        assertFalse(habit.doneToday)

        val response = client.checkIn(token, habit.id)

        assertEquals(HttpStatusCode.Created, response.status)
        val updated = response.body<HabitDto>()
        assertTrue(updated.doneToday)
        assertEquals(1, updated.currentStreak)
    }

    @Test
    fun checkingInTwiceIsSafe() = testApp(at("2026-10-03T09:00:00Z")) { client ->
        val token = client.registerUser()
        val habit = client.newHabit(token)
        client.checkIn(token, habit.id)

        val again = client.checkIn(token, habit.id)

        assertEquals(HttpStatusCode.OK, again.status) // nothing new was created
        assertEquals(1, again.body<HabitDto>().currentStreak)
    }

    @Test
    fun undoRemovesTodaysCheckIn() = testApp(at("2026-10-03T09:00:00Z")) { client ->
        val token = client.registerUser()
        val habit = client.newHabit(token)
        client.checkIn(token, habit.id)

        val response = client.delete(ApiRoutes.habitCheckinToday(habit.id)) { bearerAuth(token) }

        assertEquals(HttpStatusCode.OK, response.status)
        assertFalse(response.body<HabitDto>().doneToday)
        assertFalse(client.habit(token, habit.id).doneToday)
    }

    // Time zones: the heart of M3.

    @Test
    fun lateNightInAmmanIsAlreadyTomorrowThereButNotInNewYork() = testApp(at("2026-10-03T21:30:00Z")) { client ->
        // 21:30 UTC = 00:30 on Oct 4 in Amman (UTC+3), 17:30 on Oct 3 in New York (UTC-4).
        val token = client.registerUser()
        val habit = client.newHabit(token)

        client.checkIn(token, habit.id, zone = "Asia/Amman")

        // Same moment, same check-in: "done today" in Amman (Oct 4), but in New York "today" is still Oct 3.
        assertTrue(client.habit(token, habit.id, zone = "Asia/Amman").doneToday)
        assertFalse(client.habit(token, habit.id, zone = "America/New_York").doneToday)
    }

    @Test
    fun missingOrUnknownTimeZoneMeansUtc() = testApp(at("2026-10-03T23:30:00Z")) { client ->
        val token = client.registerUser()
        val habit = client.newHabit(token)

        client.checkIn(token, habit.id, zone = "Not/AZone") // treated as UTC: Oct 3

        assertTrue(client.habit(token, habit.id).doneToday) // no header: UTC, also Oct 3
        assertFalse(client.habit(token, habit.id, zone = "Asia/Amman").doneToday) // Amman: already Oct 4
    }

    @Test
    fun streakContinuesAcrossDays() {
        var token = ""
        var habitId = ""
        testApp(at("2026-10-01T10:00:00Z")) { client ->
            token = client.registerUser()
            habitId = client.newHabit(token).id
            client.checkIn(token, habitId)
        }
        testApp(at("2026-10-02T10:00:00Z")) { client ->
            assertEquals(1, client.habit(token, habitId).currentStreak) // yesterday counts until today ends
            assertEquals(2, client.checkIn(token, habitId).body<HabitDto>().currentStreak)
        }
        testApp(at("2026-10-04T10:00:00Z")) { client ->
            // Oct 3 was missed: the streak is broken, but the best streak is remembered.
            val habit = client.habit(token, habitId)
            assertEquals(0, habit.currentStreak)
            assertEquals(2, habit.bestStreak)
        }
    }

    // Authorization

    @Test
    fun cannotCheckInOnSomeoneElsesHabit() = testApp { client ->
        val sara = client.registerUser("Sara")
        val omar = client.registerUser("Omar")
        val sarasHabit = client.newHabit(sara)

        val checkIn = client.checkIn(omar, sarasHabit.id)
        val undo = client.delete(ApiRoutes.habitCheckinToday(sarasHabit.id)) { bearerAuth(omar) }

        assertEquals(HttpStatusCode.NotFound, checkIn.status)
        assertEquals(HttpStatusCode.NotFound, undo.status)
        assertFalse(client.habit(sara, sarasHabit.id).doneToday)
    }

    @Test
    fun deletingAHabitDeletesItsCheckIns() = testApp { client ->
        val token = client.registerUser()
        val habit = client.newHabit(token)
        client.checkIn(token, habit.id)

        val response = client.delete(ApiRoutes.habit(habit.id)) { bearerAuth(token) }

        // The foreign key's ON DELETE CASCADE removed the check-ins; otherwise this delete would fail.
        assertEquals(HttpStatusCode.NoContent, response.status)
    }
}
