package os.abuyahya.habit.feature.groups

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import os.abuyahya.habit.feature.auth.FakeAuthRepository
import os.abuyahya.habit.feature.auth.domain.usecase.LogoutUseCase
import os.abuyahya.habit.feature.groups.domain.GroupDetail
import os.abuyahya.habit.feature.groups.domain.GroupError
import os.abuyahya.habit.feature.groups.domain.GroupMember
import os.abuyahya.habit.feature.groups.domain.usecase.CreateGroupUseCase
import os.abuyahya.habit.feature.groups.domain.usecase.GetGroupDetailUseCase
import os.abuyahya.habit.feature.groups.domain.usecase.JoinGroupUseCase
import os.abuyahya.habit.feature.groups.domain.usecase.LeaveGroupUseCase
import os.abuyahya.habit.feature.groups.domain.usecase.ObserveGroupsUseCase
import os.abuyahya.habit.feature.groups.domain.usecase.RefreshGroupsUseCase
import os.abuyahya.habit.feature.groups.presentation.detail.GroupDetailEffect
import os.abuyahya.habit.feature.groups.presentation.detail.GroupDetailIntent
import os.abuyahya.habit.feature.groups.presentation.detail.GroupDetailViewModel
import os.abuyahya.habit.feature.groups.presentation.invite.GroupNameProblem
import os.abuyahya.habit.feature.groups.presentation.invite.InviteEffect
import os.abuyahya.habit.feature.groups.presentation.invite.InviteIntent
import os.abuyahya.habit.feature.groups.presentation.invite.InviteTab
import os.abuyahya.habit.feature.groups.presentation.invite.InviteViewModel
import os.abuyahya.habit.feature.groups.presentation.invite.JoinProblem
import os.abuyahya.habit.feature.groups.presentation.list.GroupsViewModel
import os.abuyahya.habit.feature.habits.FakeHabitRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GroupViewModelsTest {

    private val groups = FakeGroupRepository()
    private val habits = FakeHabitRepository(initial = emptyList())
    private val logout = LogoutUseCase(FakeAuthRepository(), habits, groups)
    private val crew = GroupDetail("g1", "Morning Crew", "K7P-2QXM", listOf(GroupMember("u1", "Layla", true, false, 0, true)), 0, null, emptyList())

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    // Groups list

    @Test
    fun listShowsEmptyStateWhenNoGroups() {
        val vm = GroupsViewModel(ObserveGroupsUseCase(groups), RefreshGroupsUseCase(groups, logout))
        assertTrue(vm.state.value.showEmpty)
    }

    @Test
    fun listShowsErrorWhenFirstLoadFails() {
        groups.failWith = GroupError.Network
        val vm = GroupsViewModel(ObserveGroupsUseCase(groups), RefreshGroupsUseCase(groups, logout))
        assertTrue(vm.state.value.showError)
    }

    // Group detail

    private fun detailViewModel() = GroupDetailViewModel("g1", GetGroupDetailUseCase(groups, logout), LeaveGroupUseCase(groups, habits, logout))

    @Test
    fun detailLoadsTheGroup() {
        groups.details["g1"] = crew
        val state = detailViewModel().state.value
        assertEquals(crew, state.detail)
        assertTrue(state.onlyMe)
    }

    @Test
    fun goneGroupClosesTheScreen() = runTest {
        assertEquals(GroupDetailEffect.Gone, detailViewModel().effects.first())
    }

    @Test
    fun leaveAsksFirstThenLeavesAndReloadsHabits() = runTest {
        groups.details["g1"] = crew
        val vm = detailViewModel()

        vm.onIntent(GroupDetailIntent.LeaveClicked)
        assertTrue(vm.state.value.showLeaveDialog)
        assertFalse("leave:g1" in groups.calls)

        vm.onIntent(GroupDetailIntent.LeaveConfirmed)

        assertEquals(GroupDetailEffect.Left, vm.effects.first())
        assertTrue("leave:g1" in groups.calls)
        assertTrue("refresh" in habits.calls) // my habit was unshared on the server
    }

    // Create and join

    private fun inviteViewModel(tab: InviteTab = InviteTab.Create) =
        InviteViewModel(tab, CreateGroupUseCase(groups, logout), JoinGroupUseCase(groups, logout))

    @Test
    fun emptyNameIsRejectedWithoutCallingTheServer() {
        val vm = inviteViewModel()
        vm.onIntent(InviteIntent.NameChanged("   "))
        vm.onIntent(InviteIntent.Create)
        assertEquals(GroupNameProblem.Required, vm.state.value.nameProblem)
        assertTrue(groups.calls.none { it.startsWith("create") })
    }

    @Test
    fun creatingShowsTheCodeToShare() {
        val vm = inviteViewModel()
        vm.onIntent(InviteIntent.NameChanged("Gym Buddies"))
        vm.onIntent(InviteIntent.Create)
        assertNotNull(vm.state.value.created)
        assertEquals("K7P-2QXM", vm.state.value.created!!.inviteCode)
    }

    @Test
    fun codeFieldKeepsOnlyCodeLettersInUpperCase() {
        val vm = inviteViewModel(InviteTab.Join)
        vm.onIntent(InviteIntent.CodeChanged("k7p-2qxm!!"))
        assertEquals("K7P-2QXM", vm.state.value.code)
    }

    @Test
    fun impossibleCodeIsRejectedWithoutCallingTheServer() {
        val vm = inviteViewModel(InviteTab.Join)
        vm.onIntent(InviteIntent.CodeChanged("AB"))
        vm.onIntent(InviteIntent.Join)
        assertEquals(JoinProblem.InvalidCode, vm.state.value.joinProblem)
        assertTrue(groups.calls.none { it.startsWith("join") })
    }

    @Test
    fun fullGroupShowsItsOwnMessage() {
        groups.failWith = GroupError.Full
        val vm = inviteViewModel(InviteTab.Join)
        vm.onIntent(InviteIntent.CodeChanged("K7P-2QXM"))
        vm.onIntent(InviteIntent.Join)
        assertEquals(JoinProblem.GroupFull, vm.state.value.joinProblem)
    }

    @Test
    fun joiningOpensTheGroup() = runTest {
        groups.details["g1"] = crew
        val vm = inviteViewModel(InviteTab.Join)
        vm.onIntent(InviteIntent.CodeChanged("K7P-2QXM"))
        vm.onIntent(InviteIntent.Join)
        assertEquals(InviteEffect.Joined("g1", "Morning Crew"), vm.effects.first())
    }
}
