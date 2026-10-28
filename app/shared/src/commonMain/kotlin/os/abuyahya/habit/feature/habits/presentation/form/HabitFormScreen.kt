package os.abuyahya.habit.feature.habits.presentation.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.cancel
import habit_app.app.shared.generated.resources.delete
import habit_app.app.shared.generated.resources.delete_habit_body
import habit_app.app.shared.generated.resources.delete_habit_question
import habit_app.app.shared.generated.resources.edit_habit
import habit_app.app.shared.generated.resources.habit_name
import habit_app.app.shared.generated.resources.habit_name_placeholder
import habit_app.app.shared.generated.resources.new_habit
import habit_app.app.shared.generated.resources.save_habit
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import os.abuyahya.habit.feature.habits.presentation.form.components.ColorPicker
import os.abuyahya.habit.feature.habits.presentation.form.components.DeleteHabitButton
import os.abuyahya.habit.feature.habits.presentation.form.components.EmojiPicker
import os.abuyahya.habit.feature.habits.presentation.form.components.GroupPicker
import os.abuyahya.habit.feature.habits.presentation.form.components.HabitPreviewCard
import os.abuyahya.habit.feature.habits.presentation.form.components.ReminderSection
import os.abuyahya.habit.ui.components.BackBar
import os.abuyahya.habit.ui.components.DestructiveDialog
import os.abuyahya.habit.ui.components.HayyaScreen
import os.abuyahya.habit.ui.components.HayyaTextField
import os.abuyahya.habit.ui.components.OfflineBanner
import os.abuyahya.habit.ui.components.PrimaryButton
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.validation.HabitRules

/** What happened when the form closed, so the screen underneath can show a message. */
enum class HabitFormResult { Saved, Deleted, Closed }

/**
 * @param habitId the habit to edit, or null to create one.
 * @param onDone called when the form should close; [onError] when a snackbar should say "something went wrong".
 */
@Composable
fun HabitFormRoute(
    habitId: String?,
    onBack: () -> Unit,
    onDone: (HabitFormResult) -> Unit,
    onError: () -> Unit,
    viewModel: HabitFormViewModel = koinViewModel(key = habitId ?: "new") { parametersOf(habitId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HabitFormEffect.Saved -> onDone(HabitFormResult.Saved)
                HabitFormEffect.Deleted -> onDone(HabitFormResult.Deleted)
                HabitFormEffect.Gone -> onDone(HabitFormResult.Closed)
                HabitFormEffect.ShowGenericError -> onError()
            }
        }
    }
    HabitFormScreen(state, viewModel::onIntent, onBack)
}

@Composable
fun HabitFormScreen(
    state: HabitFormState,
    onIntent: (HabitFormIntent) -> Unit,
    onBack: () -> Unit,
) {
    HayyaScreen {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            BackBar(onBack, title = stringResource(if (state.isEdit) Res.string.edit_habit else Res.string.new_habit))
            if (state.isLoading) {
                Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@Column
            }
            Column(
                Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                if (state.isOffline) OfflineBanner()

                HabitPreviewCard(state.name, state.emoji, state.color)

                HayyaTextField(
                    label = stringResource(Res.string.habit_name),
                    value = state.name,
                    onValueChange = { onIntent(HabitFormIntent.NameChanged(it)) },
                    placeholder = stringResource(Res.string.habit_name_placeholder),
                    error = state.nameProblem?.let { stringResource(it.resource) },
                    labelTrailing = {
                        // "12/50". Digits and slash read left to right in both languages.
                        Text(
                            "${state.nameLength}/${HabitRules.NAME_MAX_LENGTH}",
                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                            color = if (state.nameTooLong) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )

                EmojiPicker(selected = state.emoji, onPick = { onIntent(HabitFormIntent.EmojiPicked(it)) })

                ColorPicker(selected = state.color, onPick = { onIntent(HabitFormIntent.ColorPicked(it)) })

                ReminderSection(
                    enabled = state.reminderOn,
                    time = state.reminderTime,
                    onToggle = { onIntent(HabitFormIntent.ReminderToggled) },
                    onTimePicked = { onIntent(HabitFormIntent.ReminderTimePicked(it)) },
                )

                GroupPicker(
                    groups = state.groups,
                    selectedId = state.groupId,
                    onPick = { onIntent(HabitFormIntent.GroupPicked(it)) },
                )

                PrimaryButton(
                    text = stringResource(Res.string.save_habit),
                    loading = state.isSaving,
                    onClick = { onIntent(HabitFormIntent.Save) },
                )

                if (state.isEdit) {
                    DeleteHabitButton(onClick = { onIntent(HabitFormIntent.DeleteClicked) }, modifier = Modifier.padding(top = 0.dp))
                }
            }
        }
    }

    if (state.showDeleteDialog) {
        DestructiveDialog(
            title = stringResource(Res.string.delete_habit_question),
            body = stringResource(Res.string.delete_habit_body),
            confirmLabel = stringResource(Res.string.delete),
            cancelLabel = stringResource(Res.string.cancel),
            onConfirm = { onIntent(HabitFormIntent.DeleteConfirmed) },
            onDismiss = { onIntent(HabitFormIntent.DeleteDismissed) },
        )
    }
}

// Previews: one per important state.

@Preview
@Composable
private fun HabitFormNewPreview() = HayyaPreview(padded = false) {
    HabitFormScreen(HabitFormState(), onIntent = {}, onBack = {})
}

@Preview
@Composable
private fun HabitFormEditArabicPreview() = HayyaPreview(Language.AR, padded = false) {
    HabitFormScreen(
        HabitFormState(habitId = "1", name = "قراءة 10 صفحات", emoji = "📖", color = 2, reminderTime = "21:00", groupId = "g1", groups = listOf(GroupOption("g1", "شلة الصباح"))),
        onIntent = {}, onBack = {},
    )
}

@Preview
@Composable
private fun HabitFormErrorsPreview() = HayyaPreview(padded = false) {
    HabitFormScreen(
        HabitFormState(
            name = "Read ten pages of a new book every night before bed, phone off",
            nameProblem = HabitNameProblem.TooLong,
            reminderOn = false,
            isOffline = true,
        ),
        onIntent = {}, onBack = {},
    )
}
