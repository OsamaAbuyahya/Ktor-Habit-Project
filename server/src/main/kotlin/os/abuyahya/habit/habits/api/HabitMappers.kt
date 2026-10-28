package os.abuyahya.habit.habits.api

import os.abuyahya.habit.api.HabitDto
import os.abuyahya.habit.habits.domain.HabitWithProgress
import java.time.format.DateTimeFormatter

private val reminderFormat = DateTimeFormatter.ofPattern("HH:mm")

fun HabitWithProgress.toDto() = HabitDto(
    id = habit.id.toString(),
    name = habit.name,
    emoji = habit.emoji,
    color = habit.color,
    reminderTime = habit.reminderTime?.format(reminderFormat),
    createdAt = habit.createdAt.toString(), // ISO-8601, UTC
    doneToday = progress.doneToday,
    currentStreak = progress.currentStreak,
    bestStreak = progress.bestStreak,
    groupId = habit.groupId?.toString(),
)
