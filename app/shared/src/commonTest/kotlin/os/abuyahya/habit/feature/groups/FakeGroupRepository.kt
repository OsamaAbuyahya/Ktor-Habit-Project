package os.abuyahya.habit.feature.groups

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import os.abuyahya.habit.feature.groups.domain.GroupDetail
import os.abuyahya.habit.feature.groups.domain.GroupError
import os.abuyahya.habit.feature.groups.domain.GroupRepository
import os.abuyahya.habit.feature.groups.domain.GroupResult
import os.abuyahya.habit.feature.groups.domain.GroupSummary

/** In-memory groups. Set [failWith] to make calls fail, [gate] to hold answers. */
class FakeGroupRepository(initial: List<GroupSummary>? = null) : GroupRepository {
    override val groups = MutableStateFlow(initial)
    val details = mutableMapOf<String, GroupDetail>()
    var failWith: GroupError? = null
    var gate: CompletableDeferred<Unit>? = null
    val calls = mutableListOf<String>()

    private suspend fun <T> answer(block: () -> T): GroupResult<T> {
        gate?.await()
        failWith?.let { return GroupResult.Failure(it) }
        return GroupResult.Success(block())
    }

    override suspend fun refresh() = answer { groups.value = groups.value.orEmpty() }.also { calls += "refresh" }

    override suspend fun detail(id: String): GroupResult<GroupDetail> {
        calls += "detail:$id"
        val result = answer { details[id] }
        if (result is GroupResult.Success && result.value == null) return GroupResult.Failure(GroupError.NotFound)
        @Suppress("UNCHECKED_CAST") return result as GroupResult<GroupDetail>
    }

    override suspend fun create(name: String) = answer {
        GroupDetail("new", name, "K7P-2QXM", emptyList(), 0, null, emptyList()).also { details[it.id] = it }
    }.also { calls += "create:$name" }

    override suspend fun join(code: String): GroupResult<GroupDetail> {
        calls += "join:$code"
        return answer { details.values.first() }
    }

    override suspend fun leave(id: String) = answer { groups.value = groups.value?.filterNot { it.id == id }; Unit }.also { calls += "leave:$id" }

    override fun clear() {
        groups.value = null
        calls += "clear"
    }
}
