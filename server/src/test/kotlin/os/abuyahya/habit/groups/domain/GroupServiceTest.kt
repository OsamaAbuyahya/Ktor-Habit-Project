package os.abuyahya.habit.groups.domain

import kotlinx.coroutines.runBlocking
import os.abuyahya.habit.validation.GroupRules
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GroupServiceTest {

    /** Remembers codes, and says "taken" for ones already used, like the UNIQUE constraint. */
    private class FakeGroupRepository : GroupRepository {
        val groups = mutableListOf<Group>()
        val members = mutableMapOf<UUID, MutableList<UUID>>()
        override suspend fun create(name: String, inviteCode: String, creatorId: UUID, now: Instant): Group? {
            if (groups.any { it.inviteCode == inviteCode }) return null
            return Group(UUID.randomUUID(), name, inviteCode, Instant.EPOCH).also {
                groups += it
                members[it.id] = mutableListOf(creatorId)
            }
        }
        override suspend fun findByCode(inviteCode: String) = groups.firstOrNull { it.inviteCode == inviteCode }
        override suspend fun findForMember(groupId: UUID, userId: UUID): Group? =
            groups.firstOrNull { it.id == groupId && userId in members[groupId].orEmpty() }
        override suspend fun listForUser(userId: UUID) = groups.filter { userId in members[it.id].orEmpty() }
        override suspend fun isMember(groupId: UUID, userId: UUID) = userId in members[groupId].orEmpty()
        override suspend fun addMember(groupId: UUID, userId: UUID, maxMembers: Int, now: Instant): JoinOutcome {
            val list = members.getValue(groupId)
            return when {
                userId in list -> JoinOutcome.AlreadyMember
                list.size >= maxMembers -> JoinOutcome.Full
                else -> JoinOutcome.Joined.also { list += userId }
            }
        }
        override suspend fun removeMember(groupId: UUID, userId: UUID) = members[groupId]?.remove(userId) ?: false
    }

    private val repository = FakeGroupRepository()
    private val noActivity = GroupActivityRepository { emptyMap() }
    private val clock = Clock.fixed(Instant.parse("2026-10-07T10:00:00Z"), ZoneOffset.UTC)
    private val sara = UUID.randomUUID()
    private fun service(codes: InviteCodeGenerator) = GroupService(repository, noActivity, codes, clock)

    @Test
    fun aTakenCodeIsReplacedByANewOne(): Unit = runBlocking {
        val codes = ArrayDeque(listOf("AAAAAAA", "AAAAAAA", "BBBBBBB"))
        val service = service { codes.removeFirst() }
        service.create(sara, "First", ZoneOffset.UTC) // takes AAAAAAA

        val second = service.create(sara, "Second", ZoneOffset.UTC)

        assertEquals("BBBBBBB", second.group.inviteCode)
    }

    @Test
    fun givesUpAfterAFewTakenCodes(): Unit = runBlocking {
        val service = service { "AAAAAAA" }
        service.create(sara, "First", ZoneOffset.UTC)
        assertFailsWith<IllegalStateException> { service.create(sara, "Second", ZoneOffset.UTC) }
    }

    @Test
    fun secureCodesUseOnlyTheAlphabet() {
        val generator = SecureInviteCodeGenerator()
        repeat(200) {
            val code = generator.next()
            assertTrue(GroupRules.isValidCode(code), code)
        }
    }

    @Test
    fun fullGroupIsAnError(): Unit = runBlocking {
        var n = 0
        val service = service { "AAAAAA" + GroupRules.CODE_ALPHABET[n++] }
        val group = service.create(sara, "Crew", ZoneOffset.UTC)
        repeat(GroupRules.MAX_MEMBERS - 1) { service.join(UUID.randomUUID(), group.group.inviteCode, ZoneOffset.UTC) }

        assertFailsWith<GroupFullException> { service.join(UUID.randomUUID(), group.group.inviteCode, ZoneOffset.UTC) }
    }
}
