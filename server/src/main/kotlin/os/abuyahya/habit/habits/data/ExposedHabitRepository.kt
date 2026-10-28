package os.abuyahya.habit.habits.data

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.javatime.CurrentTimestamp
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import os.abuyahya.habit.database.query
import os.abuyahya.habit.habits.domain.Habit
import os.abuyahya.habit.habits.domain.HabitDraft
import os.abuyahya.habit.habits.domain.HabitRepository
import java.util.UUID

class ExposedHabitRepository(private val database: Database) : HabitRepository {

    /** The owner check is part of every query: "this habit AND this user". */
    private fun ownedBy(userId: UUID, habitId: UUID) = (HabitsTable.id eq habitId) and (HabitsTable.userId eq userId)

    override suspend fun listFor(userId: UUID): List<Habit> = database.query {
        HabitsTable.selectAll()
            .where { HabitsTable.userId eq userId }
            .orderBy(HabitsTable.createdAt to SortOrder.ASC, HabitsTable.id to SortOrder.ASC)
            .map { it.toHabit() }
    }

    override suspend fun find(userId: UUID, habitId: UUID): Habit? = database.query {
        HabitsTable.selectAll().where { ownedBy(userId, habitId) }.singleOrNull()?.toHabit()
    }

    override suspend fun create(userId: UUID, draft: HabitDraft): Habit = database.query {
        draft.groupId?.let { freeGroupSlot(userId, it, exceptHabitId = null) }
        HabitsTable.insert {
            it[id] = UUID.randomUUID()
            it[HabitsTable.userId] = userId
            it.setFields(draft)
        }.resultedValues!!.single().toHabit()
    }

    override suspend fun update(userId: UUID, habitId: UUID, draft: HabitDraft): Habit? = database.query {
        draft.groupId?.let { freeGroupSlot(userId, it, exceptHabitId = habitId) }
        val changed = HabitsTable.update({ ownedBy(userId, habitId) }) {
            it.setFields(draft)
            it[updatedAt] = CurrentTimestamp
        }
        if (changed == 0) null
        else HabitsTable.selectAll().where { ownedBy(userId, habitId) }.single().toHabit()
    }

    override suspend fun delete(userId: UUID, habitId: UUID): Boolean = database.query {
        HabitsTable.deleteWhere { ownedBy(userId, habitId) } > 0
    }

    /**
     * Each person shares one habit per group (the partial unique index guarantees it).
     * Linking a habit to a group therefore first unlinks the person's other habit in that group: the link "moves".
     */
    private fun freeGroupSlot(userId: UUID, groupId: UUID, exceptHabitId: UUID?) {
        HabitsTable.update({
            val sameSlot = (HabitsTable.userId eq userId) and (HabitsTable.groupId eq groupId)
            if (exceptHabitId == null) sameSlot else sameSlot and (HabitsTable.id neq exceptHabitId)
        }) {
            it[HabitsTable.groupId] = null
        }
    }

    private fun UpdateBuilder<*>.setFields(draft: HabitDraft) {
        this[HabitsTable.name] = draft.name
        this[HabitsTable.emoji] = draft.emoji
        this[HabitsTable.color] = draft.color.toShort()
        this[HabitsTable.reminderTime] = draft.reminderTime
        this[HabitsTable.groupId] = draft.groupId
    }

    private fun ResultRow.toHabit() = Habit(
        id = this[HabitsTable.id],
        userId = this[HabitsTable.userId],
        name = this[HabitsTable.name],
        emoji = this[HabitsTable.emoji],
        color = this[HabitsTable.color].toInt(),
        reminderTime = this[HabitsTable.reminderTime],
        groupId = this[HabitsTable.groupId],
        createdAt = this[HabitsTable.createdAt],
        updatedAt = this[HabitsTable.updatedAt],
    )
}
