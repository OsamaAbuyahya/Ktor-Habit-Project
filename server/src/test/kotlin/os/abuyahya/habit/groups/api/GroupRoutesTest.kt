package os.abuyahya.habit.groups.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import os.abuyahya.habit.api.*
import os.abuyahya.habit.registerUser
import os.abuyahya.habit.testApp
import kotlin.test.*

class GroupRoutesTest {

    private suspend fun HttpClient.createGroup(token: String, name: String = "Morning Crew") = post(GroupRoutes.LIST) {
        bearerAuth(token)
        contentType(ContentType.Application.Json)
        setBody(CreateGroupRequest(name))
    }

    private suspend fun HttpClient.join(token: String, code: String) = post(GroupRoutes.JOIN) {
        bearerAuth(token)
        contentType(ContentType.Application.Json)
        setBody(JoinGroupRequest(code))
    }

    private suspend fun HttpClient.detail(token: String, id: String) = get(GroupRoutes.group(id)) { bearerAuth(token) }

    private suspend fun HttpClient.myGroups(token: String) = get(GroupRoutes.LIST) { bearerAuth(token) }.body<List<GroupDto>>()

    // Create and read

    @Test
    fun creatorIsTheFirstMember() = testApp { client ->
        val sara = client.registerUser("Sara")

        val response = client.createGroup(sara, "  Morning Crew  ")

        assertEquals(HttpStatusCode.Created, response.status)
        val group = response.body<GroupDetailDto>()
        assertEquals("Morning Crew", group.name)
        assertEquals(listOf(GroupMemberDto(group.members[0].userId, "Sara", isYou = true)), group.members)
        assertTrue(Regex("^[A-Z2-9]{3}-[A-Z2-9]{4}$").matches(group.inviteCode), group.inviteCode)
    }

    @Test
    fun invalidNameIsRejected() = testApp { client ->
        val response = client.createGroup(client.registerUser(), "   ")
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals(ErrorCodes.VALIDATION_FAILED, response.body<ApiError>().code)
    }

    @Test
    fun everyGroupGetsItsOwnCode() = testApp { client ->
        val token = client.registerUser()
        val codes = (1..5).map { client.createGroup(token, "Group $it").body<GroupDetailDto>().inviteCode }
        assertEquals(5, codes.toSet().size)
    }

    @Test
    fun listShowsOnlyMyGroupsWithMemberCounts() = testApp { client ->
        val sara = client.registerUser("Sara")
        val omar = client.registerUser("Omar")
        val crew = client.createGroup(sara, "Morning Crew").body<GroupDetailDto>()
        client.createGroup(omar, "Omar's own")
        client.join(omar, crew.inviteCode)

        val sarasGroups = client.myGroups(sara)

        assertEquals(listOf("Morning Crew"), sarasGroups.map { it.name })
        assertEquals(2, sarasGroups.single().memberCount)
        assertEquals(2, client.myGroups(omar).size)
    }

    // Join

    @Test
    fun joinWorksHoweverTheCodeIsTyped() = testApp { client ->
        val owner = client.registerUser("Sara")
        val code = client.createGroup(owner).body<GroupDetailDto>().inviteCode // "K7P-2QXM"

        val typedVariants = listOf(code, code.lowercase(), code.replace("-", ""), " ${code.replace("-", " ")} ")
        typedVariants.forEach { typed ->
            val response = client.join(client.registerUser(), typed)
            assertEquals(HttpStatusCode.OK, response.status, typed)
        }
    }

    @Test
    fun joiningShowsTheGroupWithMyName() = testApp { client ->
        val owner = client.registerUser("Sara")
        val code = client.createGroup(owner).body<GroupDetailDto>().inviteCode

        val group = client.join(client.registerUser("Omar"), code).body<GroupDetailDto>()

        assertEquals(listOf("Sara" to false, "Omar" to true), group.members.map { it.name to it.isYou })
    }

    @Test
    fun wrongCodeIsRejected() = testApp { client ->
        val token = client.registerUser()
        listOf("AAA-AAAA", "short", "").forEach { code ->
            val response = client.join(token, code)
            assertEquals(HttpStatusCode.NotFound, response.status, code)
            assertEquals(ErrorCodes.INVITE_CODE_INVALID, response.body<ApiError>().code)
        }
    }

    @Test
    fun joiningTwiceIsSafe() = testApp { client ->
        val owner = client.registerUser()
        val code = client.createGroup(owner).body<GroupDetailDto>().inviteCode
        val omar = client.registerUser()

        client.join(omar, code)
        val again = client.join(omar, code)

        assertEquals(HttpStatusCode.OK, again.status)
        assertEquals(2, again.body<GroupDetailDto>().members.size)
    }

    @Test
    fun ninthMemberIsRejected() = testApp { client ->
        val owner = client.registerUser()
        val group = client.createGroup(owner).body<GroupDetailDto>()
        repeat(7) { client.join(client.registerUser(), group.inviteCode) } // now 8 members

        val response = client.join(client.registerUser(), group.inviteCode)

        assertEquals(HttpStatusCode.Conflict, response.status)
        assertEquals(ErrorCodes.GROUP_FULL, response.body<ApiError>().code)
    }

    /**
     * The race condition test. Ten people press "Join" at the same moment, with 7 seats left.
     * Without the row lock (SELECT ... FOR UPDATE), several of them see "7 members" at the same time
     * and all get in. With it, they go one by one: exactly 7 succeed and 3 get "group full".
     */
    @Test
    fun tenPeopleJoiningAtOnceFillExactlyTheFreeSeats() = testApp { client ->
        val owner = client.registerUser("Owner")
        val group = client.createGroup(owner).body<GroupDetailDto>()
        val joiners = (1..10).map { client.registerUser("Person $it") }

        val responses: List<HttpResponse> = coroutineScope {
            joiners.map { token -> async { client.join(token, group.inviteCode) } }.awaitAll()
        }

        assertEquals(7, responses.count { it.status == HttpStatusCode.OK })
        assertEquals(3, responses.count { it.status == HttpStatusCode.Conflict })
        assertEquals(8, client.detail(owner, group.id).body<GroupDetailDto>().members.size)
    }

    // Permissions and privacy

    @Test
    fun nonMembersCannotSeeAGroup() = testApp { client ->
        val sara = client.registerUser("Sara")
        val group = client.createGroup(sara).body<GroupDetailDto>()

        val response = client.detail(client.registerUser("Stranger"), group.id)

        assertEquals(HttpStatusCode.NotFound, response.status)
        assertEquals(ErrorCodes.GROUP_NOT_FOUND, response.body<ApiError>().code)
    }

    @Test
    fun membersNeverSeeEachOthersEmails() = testApp { client ->
        val owner = client.registerUser()
        val group = client.createGroup(owner).body<GroupDetailDto>()
        client.join(client.registerUser(), group.inviteCode)

        val raw = client.detail(owner, group.id).bodyAsText()

        assertFalse(raw.contains("@example.com"), raw)
    }

    @Test
    fun groupsNeedALogin() = testApp { client ->
        assertEquals(HttpStatusCode.Unauthorized, client.get(GroupRoutes.LIST).status)
    }

    // Leave

    @Test
    fun leavingRemovesMeButKeepsTheGroup() = testApp { client ->
        val sara = client.registerUser("Sara")
        val omar = client.registerUser("Omar")
        val group = client.createGroup(sara).body<GroupDetailDto>()
        client.join(omar, group.inviteCode)

        val response = client.delete(GroupRoutes.myMembership(group.id)) { bearerAuth(omar) }

        assertEquals(HttpStatusCode.NoContent, response.status)
        assertEquals(emptyList(), client.myGroups(omar))
        assertEquals(listOf("Sara"), client.detail(sara, group.id).body<GroupDetailDto>().members.map { it.name })
    }

    @Test
    fun lastMemberLeavingDeletesTheGroup() = testApp { client ->
        val sara = client.registerUser()
        val group = client.createGroup(sara).body<GroupDetailDto>()

        client.delete(GroupRoutes.myMembership(group.id)) { bearerAuth(sara) }

        // The code no longer works: the group is gone.
        assertEquals(HttpStatusCode.NotFound, client.join(client.registerUser(), group.inviteCode).status)
    }

    @Test
    fun cannotLeaveAGroupYouAreNotIn() = testApp { client ->
        val group = client.createGroup(client.registerUser()).body<GroupDetailDto>()
        val response = client.delete(GroupRoutes.myMembership(group.id)) { bearerAuth(client.registerUser()) }
        assertEquals(HttpStatusCode.NotFound, response.status)
    }
}
