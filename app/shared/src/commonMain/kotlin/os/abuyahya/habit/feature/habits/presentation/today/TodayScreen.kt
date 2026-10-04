package os.abuyahya.habit.feature.habits.presentation.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.error_generic
import habit_app.app.shared.generated.resources.first_check_in
import habit_app.app.shared.generated.resources.offline_title
import habit_app.app.shared.generated.resources.streak_message
import habit_app.app.shared.generated.resources.undo
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.feature.habits.presentation.today.components.AllDoneCard
import os.abuyahya.habit.feature.habits.presentation.today.components.HabitCard
import os.abuyahya.habit.feature.habits.presentation.today.components.NewHabitButton
import os.abuyahya.habit.feature.habits.presentation.today.components.TodayEmptyState
import os.abuyahya.habit.feature.habits.presentation.today.components.TodayErrorState
import os.abuyahya.habit.feature.habits.presentation.today.components.TodayHeader
import os.abuyahya.habit.feature.habits.presentation.today.components.TodaySkeleton
import os.abuyahya.habit.feature.habits.presentation.today.components.TodaySummaryCard
import os.abuyahya.habit.ui.components.HayyaScreen
import os.abuyahya.habit.ui.components.LocalAppSnackbarHostState
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.i18n.todayLabel
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

@Composable
fun TodayRoute(
    onOpenHabit: (id: String) -> Unit,
    onNewHabit: () -> Unit,
    viewModel: TodayViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = HayyaTheme.language
    val snackbar = LocalAppSnackbarHostState.current ?: remember { SnackbarHostState() }

    // Coming back to the app (maybe after midnight): reload, so "today" is right.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(TodayIntent.Refresh) }

    // The streak message needs plural rules, so it's resolved here in composition, then shown.
    var celebration by remember { mutableStateOf<TodayEffect.CheckedIn?>(null) }
    val offlineText = stringResource(Res.string.offline_title)
    val errorText = stringResource(Res.string.error_generic)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is TodayEffect.CheckedIn -> celebration = effect
                TodayEffect.ShowOffline -> snackbar.showSnackbar(offlineText)
                TodayEffect.ShowGenericError -> snackbar.showSnackbar(errorText)
            }
        }
    }
    celebration?.let { event ->
        val message = if (event.streak <= 1) stringResource(Res.string.first_check_in)
        else pluralStringResource(Res.plurals.streak_message, event.streak, event.streak)
        val undoLabel = stringResource(Res.string.undo)
        LaunchedEffect(event) {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(message, actionLabel = undoLabel, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) viewModel.onIntent(TodayIntent.UndoCheckIn(event.habitId))
            celebration = null
        }
    }

    val dateLabel = remember(language) { todayLabel(language) }
    TodayScreen(state, dateLabel, viewModel::onIntent, onOpenHabit, onNewHabit)
}

@Composable
fun TodayScreen(
    state: TodayState,
    dateLabel: String,
    onIntent: (TodayIntent) -> Unit,
    onOpenHabit: (id: String) -> Unit,
    onNewHabit: () -> Unit,
) {
    HayyaScreen {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                // Extra space at the bottom so the floating nav bar never covers the last card.
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TodayHeader(dateLabel, onNewHabit)
            when {
                state.showSkeleton -> TodaySkeleton()
                state.showError -> TodayErrorState(onRetry = { onIntent(TodayIntent.Retry) })
                state.showEmpty -> TodayEmptyState(onCreateHabit = onNewHabit)
                else -> {
                    if (state.allDone) AllDoneCard()
                    if (state.showSummary) TodaySummaryCard(done = state.doneCount, total = state.total)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.habits.orEmpty().forEach { habit ->
                            HabitCard(
                                habit = habit,
                                loading = habit.id in state.pendingIds,
                                onOpen = { onOpenHabit(habit.id) },
                                onToggleCheckIn = { onIntent(TodayIntent.ToggleCheckIn(habit.id)) },
                            )
                        }
                        NewHabitButton(onClick = onNewHabit)
                    }
                }
            }
        }
    }
}

// Previews: one per state.

private val sampleHabits = listOf(
    Habit("1", "Morning run", "🏃", 0, "06:30", doneToday = true, currentStreak = 12),
    Habit("2", "Read 10 pages", "📖", 2, "21:00", currentStreak = 5),
    Habit("3", "Drink 8 glasses of water", "💧", 1, null, doneToday = true, currentStreak = 21),
    Habit("4", "Pray Fajr on time", "🕌", 3, "04:25"),
)

@Preview
@Composable
private fun TodayInProgressPreview() = HayyaPreview(padded = false) {
    TodayScreen(TodayState(habits = sampleHabits, isLoading = false, pendingIds = setOf("2")), "Sunday 4 October", {}, {}, {})
}

@Preview
@Composable
private fun TodayAllDoneArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    TodayScreen(
        TodayState(
            habits = listOf(
                Habit("1", "الجري الصباحي", "🏃", 0, null, doneToday = true, currentStreak = 12),
                Habit("2", "قراءة 10 صفحات", "📖", 2, null, doneToday = true, currentStreak = 2),
            ),
            isLoading = false,
        ),
        "الأحد 4 أكتوبر", {}, {}, {},
    )
}

@Preview
@Composable
private fun TodayEmptyPreview() = HayyaPreview(padded = false) {
    TodayScreen(TodayState(habits = emptyList(), isLoading = false), "Sunday 4 October", {}, {}, {})
}

@Preview
@Composable
private fun TodayLoadingPreview() = HayyaPreview(padded = false) {
    TodayScreen(TodayState(), "Sunday 4 October", {}, {}, {})
}

@Preview
@Composable
private fun TodayErrorArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    TodayScreen(TodayState(habits = null, isLoading = false, loadFailed = true), "الأحد 4 أكتوبر", {}, {}, {})
}
