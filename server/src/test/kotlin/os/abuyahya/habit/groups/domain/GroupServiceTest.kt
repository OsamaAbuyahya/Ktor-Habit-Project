package os.abuyahya.habit.groups.domain

import kotlinx.coroutines.runBlocking
import os.abuyahya.habit.validation.GroupRules
import java.time.Instant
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
        override suspend fun create(name: String, inviteCode: String, creatorId: UUID): Group? {
            if (groups.any { it.inviteCode == inviteCode }) return null
            return Group(UUID.randomUUID(), name, inviteCode, Instant.EPOCH).also {
                groups += it
                members[it.id] = mutableListOf(creatorId)
            }
        }
        override suspend fun findByCode(inviteCode: String) = groups.firstOrNull { it.inviteCode == inviteCode }
        override suspend fun findForMember(groupId: UUID, userId: UUID): GroupDetail? {
            val group = groups.firstOrNull { it.id == groupId } ?: return null
            if (userId !in members[groupId].orEmpty()) return null
            return GroupDetail(group, members[groupId]!!.map { GroupMember(it, "user", Instant.EPOCH) })
        }
        override suspend fun listForUser(userId: UUID) =
            groups.filter { userId in members[it.id].orEmpty() }.map { GroupSummary(it, members[it.id]!!.size) }
        override suspend fun addMember(groupId: UUID, userId: UUID, maxMembers: Int): JoinOutcome {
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
    private val sara = UUID.randomUUID()

    @Test
    fun aTakenCodeIsReplacedByANewOne(): Unit = runBlocking {
        val codes = ArrayDeque(listOf("AAAAAAA", "AAAAAAA", "BBBBBBB"))
        val service = GroupService(repository) { codes.removeFirst() }
        service.create(sara, "First") // takes AAAAAAA

        val second = service.create(sara, "Second")

        assertEquals("BBBBBBB", second.group.inviteCode)
    }

    @Test
    fun givesUpAfterAFewTakenCodes(): Unit = runBlocking {
        val service = GroupService(repository) { "AAAAAAA" }
        service.create(sara, "First")
        assertFailsWith<IllegalStateException> { service.create(sara, "Second") }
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
        val service = GroupService(repository) { "AAAAAA" + GroupRules.CODE_ALPHABET[n++] }
        val group = service.create(sara, "Crew")
        repeat(GroupRules.MAX_MEMBERS - 1) { service.join(UUID.randomUUID(), group.group.inviteCode) }

        assertFailsWith<GroupFullException> { service.join(UUID.randomUUID(), group.group.inviteCode) }
    }
}
