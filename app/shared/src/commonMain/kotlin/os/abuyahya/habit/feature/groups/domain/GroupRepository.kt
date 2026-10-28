package os.abuyahya.habit.feature.groups.domain

import kotlinx.coroutines.flow.StateFlow

/** The user's groups, kept in one shared list (null until loaded), plus group actions. */
interface GroupRepository {
    val groups: StateFlow<List<GroupSummary>?>

    suspend fun refresh(): GroupResult<Unit>
    suspend fun detail(id: String): GroupResult<GroupDetail>
    suspend fun create(name: String): GroupResult<GroupDetail>
    suspend fun join(code: String): GroupResult<GroupDetail>
    suspend fun leave(id: String): GroupResult<Unit>

    /** Forgets everything, for example on logout. */
    fun clear()
}
