package os.abuyahya.habit.habits.domain

import os.abuyahya.habit.errors.DomainException

/**
 * Also used when the habit exists but belongs to another user. Saying "not found" instead of "forbidden"
 * means nobody can find out which habit ids exist.
 */
class HabitNotFoundException : DomainException("Habit not found")
