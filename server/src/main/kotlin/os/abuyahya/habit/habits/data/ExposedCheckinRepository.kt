package os.abuyahya.habit.habits.data

import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.select
import os.abuyahya.habit.database.query
import os.abuyahya.habit.habits.domain.CheckinRepository
import java.time.LocalDate
import java.util.UUID

class ExposedCheckinRepository(private val database: Database) : CheckinRepository {

    override suspend fun add(habitId: UUID, date: LocalDate): Boolean = database.query {
        // INSERT ... ON CONFLICT DO NOTHING: two taps at the same moment can't create two check-ins.
        CheckinsTable.insertIgnore {
            it[CheckinsTable.habitId] = habitId
            it[CheckinsTable.date] = date
        }.insertedCount > 0
    }

    override suspend fun remove(habitId: UUID, date: LocalDate): Boolean = database.query {
        CheckinsTable.deleteWhere { (CheckinsTable.habitId eq habitId) and (CheckinsTable.date eq date) } > 0
    }

    override suspend fun datesFor(habitIds: Collection<UUID>): Map<UUID, List<LocalDate>> {
        if (habitIds.isEmpty()) return emptyMap()
        return database.query {
            CheckinsTable.select(CheckinsTable.habitId, CheckinsTable.date)
                .where { CheckinsTable.habitId inList habitIds }
                .toList() // Query has its own SQL groupBy; this is Kotlin's, on the rows
                .groupBy({ it[CheckinsTable.habitId] }, { it[CheckinsTable.date] })
        }
    }
}
