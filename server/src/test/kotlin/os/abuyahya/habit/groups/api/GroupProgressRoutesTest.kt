package os.abuyahya.habit.groups.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import os.abuyahya.habit.api.*
import os.abuyahya.habit.registerUser
import os.abuyahya.habit.testApp
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.test.*

class GroupProgressRoutesTest {

    private fun at(time: String): Clock = Clock.fixed(Instant.parse(time), ZoneOffset.UTC)

    private suspend fun HttpClient.newGroup(token: String) = post(GroupRoutes.LIST) {
        bearerAuth(token)
        contentType(ContentType.Application.Json)
        setBody(CreateGroupRequest("Morning Crew"))
    }.body<GroupDetailDto>()

    private suspend fun HttpClient.joinGroup(token: String, code: String) = post(GroupRoutes.JOIN) {
        bearerAuth(token)
        contentType(ContentType.Application.Json)
        setBody(JoinGroupRequest(code))
    }

    private suspend fun HttpClient.newHabit(token: String, groupId: String?, name: String = "Run", zone: String? = null) =
        post(ApiRoutes.HABITS) {
            bearerAuth(token)
            zone?.let { header(ApiHeaders.TIME_ZONE, it) }
            contentType(ContentType.Application.Json)
            setBody(HabitRequest(name, "🏃", 0, groupId = groupId))
        }

    private suspend fun HttpClient.checkIn(token: String, habitId: String, zone: String? = null) =
        post(ApiRoutes.habitCheckins(habitId)) {
            bearerAuth(token)
            zone?.let { header(ApiHeaders.TIME_ZONE, it) }
        }

    private suspend fun HttpClient.group(token: String, id: String, zone: String? = null) =
        get(GroupRoutes.group(id)) {
            bearerAuth(token)
            zone?.let { header(ApiHeaders.TIME_ZONE, it) }
        }.body<GroupDetailDto>()

    // Sharing a habit with a group

    @Test
    fun sharedHabitShowsInTheGroup() = testApp { client ->
        val sara = client.registerUser("Sara")
        val group = client.newGroup(sara)

        val habit = client.newHabit(sara, group.id).body<HabitDto>()

        assertEquals(group.id, habit.groupId)
        val detail = client.group(sara, group.id)
        assertEquals(GroupHabitDto("🏃", "Run"), detail.myHabit)
        assertTrue(detail.members.single().hasHabit)
    }

    @Test
    fun cannotShareWithAGroupYouAreNotIn() = testApp { client ->
        val group = client.newGroup(client.registerUser("Sara"))

        val response = client.newHabit(client.registerUser("Stranger"), group.id)

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals(listOf(FieldError("groupId", ErrorCodes.GROUP_NOT_FOUND)), response.body<ApiError>().fields)
    }

    @Test
    fun sharingASecondHabitMovesTheLink() = testApp { client ->
        val sara = client.registerUser("Sara")
        val group = client.newGroup(sara)
        val run = client.newHabit(sara, group.id, "Run").body<HabitDto>()

        client.newHabit(sara, group.id, "Read")

        // One habit per person per group: "Read" took the place of "Run".
        assertEquals(GroupHabitDto("🏃", "Read"), client.group(sara, group.id).myHabit)
        val runNow = client.get(ApiRoutes.habit(run.id)) { bearerAuth(sara) }.body<HabitDto>()
        assertNull(runNow.groupId)
    }

    @Test
    fun leavingAGroupUnsharesTheHabit() = testApp { client ->
        val sara = client.registerUser("Sara")
        val omar = client.registerUser("Omar")
        val group = client.newGroup(sara)
        client.joinGroup(omar, group.inviteCode)
        val omarsRun = client.newHabit(omar, group.id).body<HabitDto>()

        client.delete(GroupRoutes.myMembership(group.id)) { bearerAuth(omar) }

        val habit = client.get(ApiRoutes.habit(omarsRun.id)) { bearerAuth(omar) }.body<HabitDto>()
        assertNull(habit.groupId) // still his habit, just not shared
    }

    // Who checked in today: each member on THEIR today

    @Test
    fun membersAreJudgedOnTheirOwnToday() = testApp(at("2026-10-07T21:30:00Z")) { client ->
        // 21:30 UTC: already Oct 8 in Amman, still Oct 7 in New York.
        val sara = client.registerUser("Sara")
        val omar = client.registerUser("Omar")
        val group = client.newGroup(sara)
        client.joinGroup(omar, group.inviteCode)
        val sarasRun = client.newHabit(sara, group.id, zone = "Asia/Amman").body<HabitDto>()
        client.newHabit(omar, group.id, zone = "America/New_York")

        client.checkIn(sara, sarasRun.id, zone = "Asia/Amman") // saved as Oct 8, her today

        // Omar looks at the group from New York (his today: Oct 7). Sara's row still uses HER today: done.
        val view = client.group(omar, group.id, zone = "America/New_York")
        val byName = view.members.associateBy { it.name }
        assertTrue(byName.getValue("Sara").doneToday)
        assertFalse(byName.getValue("Omar").doneToday)
        assertTrue(byName.getValue("Omar").isYou)
    }

    @Test
    fun groupStreakAndWeekFollowEveryonesCheckIns() {
        var sara = ""
        var omar = ""
        var groupId = ""
        val habits = mutableMapOf<String, String>()
        testApp(at("2026-10-05T10:00:00Z")) { client ->
            sara = client.registerUser("Sara")
            omar = client.registerUser("Omar")
            val group = client.newGroup(sara)
            groupId = group.id
            client.joinGroup(omar, group.inviteCode)
            habits["sara"] = client.newHabit(sara, groupId).body<HabitDto>().id
            habits["omar"] = client.newHabit(omar, groupId).body<HabitDto>().id
            client.checkIn(sara, habits.getValue("sara"))
            client.checkIn(omar, habits.getValue("omar"))
        }
        testApp(at("2026-10-06T10:00:00Z")) { client ->
            client.checkIn(sara, habits.getValue("sara"))
            client.checkIn(omar, habits.getValue("omar"))
        }
        testApp(at("2026-10-07T10:00:00Z")) { client ->
            client.checkIn(sara, habits.getValue("sara")) // Omar not yet today

            val view = client.group(sara, groupId)

            assertEquals(2, view.groupStreak) // Oct 5 and 6 complete; today not over yet
            assertEquals(7, view.thisWeek.size)
            assertEquals("2026-10-07", view.thisWeek.last().date)
            assertEquals(1 to 2, view.thisWeek.last().let { it.doneCount to it.memberCount })
            assertEquals(listOf(true, true), view.thisWeek.takeLast(3).take(2).map { it.everyoneDone })

            val list = client.get(GroupRoutes.LIST) { bearerAuth(sara) }.body<List<GroupDto>>().single()
            assertEquals(1, list.doneTodayCount)
            assertEquals(2, list.groupStreak)
            assertEquals(2, list.membersPreview.size)
        }
    }

    // History with cursor pagination

    @Test
    fun historyIsPagedWithACursor() {
        var sara = ""
        var groupId = ""
        testApp(at("2026-10-01T10:00:00Z")) { client ->
            sara = client.registerUser("Sara")
            groupId = client.newGroup(sara).id // the group starts on Oct 1
        }
        testApp(at("2026-10-07T10:00:00Z")) { client ->
            suspend fun page(before: String?) = client.get(GroupRoutes.history(groupId)) {
                bearerAuth(sara)
                parameter("limit", 3)
                before?.let { parameter("before", it) }
            }.body<GroupHistoryDto>()

            val first = page(null)
            assertEquals(listOf("2026-10-07", "2026-10-06", "2026-10-05"), first.days.map { it.date })
            val second = page(first.nextBefore)
            assertEquals(listOf("2026-10-04", "2026-10-03", "2026-10-02"), second.days.map { it.date })
            val last = page(second.nextBefore)
            assertEquals(listOf("2026-10-01"), last.days.map { it.date })
            assertNull(last.nextBefore)
        }
    }

    @Test
    fun badHistoryParametersAreRejected() = testApp { client ->
        val sara = client.registerUser()
        val group = client.newGroup(sara)

        val response = client.get(GroupRoutes.history(group.id)) {
            bearerAuth(sara)
            parameter("before", "yesterday")
            parameter("limit", 1000)
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals(setOf("before", "limit"), response.body<ApiError>().fields.map { it.field }.toSet())
    }

    @Test
    fun historyIsForMembersOnly() = testApp { client ->
        val group = client.newGroup(client.registerUser())
        val response = client.get(GroupRoutes.history(group.id)) { bearerAuth(client.registerUser()) }
        assertEquals(HttpStatusCode.NotFound, response.status)
    }
}
