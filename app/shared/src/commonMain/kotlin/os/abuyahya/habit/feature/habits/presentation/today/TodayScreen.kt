package os.abuyahya.habit.feature.habits.presentation.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import os.abuyahya.habit.feature.habits.domain.Habit
import os.abuyahya.habit.feature.habits.presentation.today.components.HabitCard
import os.abuyahya.habit.feature.habits.presentation.today.components.NewHabitButton
import os.abuyahya.habit.feature.habits.presentation.today.components.TodayEmptyState
import os.abuyahya.habit.feature.habits.presentation.today.components.TodayErrorState
import os.abuyahya.habit.feature.habits.presentation.today.components.TodayHeader
import os.abuyahya.habit.feature.habits.presentation.today.components.TodaySkeleton
import os.abuyahya.habit.ui.components.HayyaScreen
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
                else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.habits.orEmpty().forEach { habit ->
                        HabitCard(habit, onClick = { onOpenHabit(habit.id) })
                    }
                    NewHabitButton(onClick = onNewHabit)
                }
            }
        }
    }
}

// Previews: one per state.

private val sampleHabits = listOf(
    Habit("1", "Morning run", "🏃", 0, "06:30"),
    Habit("2", "Read 10 pages", "📖", 2, "21:00"),
    Habit("3", "Drink 8 glasses of water", "💧", 1, null),
    Habit("4", "Pray Fajr on time", "🕌", 3, "04:25"),
)

@Preview
@Composable
private fun TodayListPreview() = HayyaPreview(padded = false) {
    TodayScreen(TodayState(habits = sampleHabits, isLoading = false), "Tuesday 30 September", {}, {}, {})
}

@Preview
@Composable
private fun TodayListArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    TodayScreen(
        TodayState(habits = listOf(Habit("1", "الجري الصباحي", "🏃", 0, "06:30"), Habit("2", "قراءة 10 صفحات", "📖", 2, null)), isLoading = false),
        "الثلاثاء 30 سبتمبر", {}, {}, {},
    )
}

@Preview
@Composable
private fun TodayEmptyPreview() = HayyaPreview(padded = false) {
    TodayScreen(TodayState(habits = emptyList(), isLoading = false), "Tuesday 30 September", {}, {}, {})
}

@Preview
@Composable
private fun TodayLoadingPreview() = HayyaPreview(padded = false) {
    TodayScreen(TodayState(), "Tuesday 30 September", {}, {}, {})
}

@Preview
@Composable
private fun TodayErrorArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    TodayScreen(TodayState(habits = null, isLoading = false, loadFailed = true), "الثلاثاء 30 سبتمبر", {}, {}, {})
}
