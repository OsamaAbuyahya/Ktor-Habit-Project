package os.abuyahya.habit.habits.api

import os.abuyahya.habit.api.HabitDto
import os.abuyahya.habit.habits.domain.Habit
import java.time.format.DateTimeFormatter

private val reminderFormat = DateTimeFormatter.ofPattern("HH:mm")

fun Habit.toDto() = HabitDto(
    id = id.toString(),
    name = name,
    emoji = emoji,
    color = color,
    reminderTime = reminderTime?.format(reminderFormat),
    createdAt = createdAt.toString(), // ISO-8601, UTC
)
