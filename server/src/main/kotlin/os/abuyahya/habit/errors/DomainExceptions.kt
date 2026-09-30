package os.abuyahya.habit.errors

import os.abuyahya.habit.api.FieldError

/**
 * An expected business error, thrown by a domain service. Pure Kotlin: it knows nothing about HTTP.
 * Each feature's api layer decides which HTTP status and error code it becomes (see `plugins/ErrorHandling.kt`).
 */
abstract class DomainException(message: String) : RuntimeException(message)

/** Some input fields break the rules. Shared by all features. */
class ValidationException(val fields: List<FieldError>) : DomainException("Some fields are invalid")
