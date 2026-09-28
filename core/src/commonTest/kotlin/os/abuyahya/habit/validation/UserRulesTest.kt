package os.abuyahya.habit.validation

import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import os.abuyahya.habit.api.RegisterRequest
import kotlin.test.Test
import kotlin.test.assertEquals

class UserRulesTest {

    private fun validate(name: String = "Sara", email: String = "sara@example.com", password: String = "password123") =
        UserRules.validateRegister(RegisterRequest(name, email, password))

    @Test
    fun validRequestHasNoErrors() {
        assertEquals(emptyList(), validate())
    }

    @Test
    fun blankNameIsRejected() {
        assertEquals(listOf(FieldError("name", ErrorCodes.NAME_EMPTY)), validate(name = "   "))
    }

    @Test
    fun longNameIsRejected() {
        assertEquals(listOf(FieldError("name", ErrorCodes.NAME_TOO_LONG)), validate(name = "a".repeat(51)))
    }

    @Test
    fun arabicNameIsAccepted() {
        assertEquals(emptyList(), validate(name = "سارة"))
    }

    @Test
    fun invalidEmailIsRejected() {
        listOf("", "sara", "sara@", "sara@example", "sa ra@example.com").forEach { email ->
            assertEquals(listOf(FieldError("email", ErrorCodes.EMAIL_INVALID)), validate(email = email), email)
        }
    }

    @Test
    fun emailIsNormalized() {
        assertEquals("sara@example.com", UserRules.normalizeEmail("  Sara@Example.COM "))
    }

    @Test
    fun shortPasswordIsRejected() {
        assertEquals(listOf(FieldError("password", ErrorCodes.PASSWORD_TOO_SHORT)), validate(password = "1234567"))
    }

    @Test
    fun passwordWithoutNumberIsRejected() {
        assertEquals(listOf(FieldError("password", ErrorCodes.PASSWORD_NEEDS_NUMBER)), validate(password = "longpassword"))
    }

    @Test
    fun allErrorsAreReportedTogether() {
        assertEquals(3, validate(name = "", email = "x", password = "1").size)
    }
}
