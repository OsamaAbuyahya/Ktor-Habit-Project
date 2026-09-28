package os.abuyahya.habit.feature.auth

import os.abuyahya.habit.feature.auth.presentation.signup.PasswordStrength
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PasswordStrengthTest {
    @Test
    fun emptyHasNoMeter() = assertNull(PasswordStrength.of(""))

    @Test
    fun shortOrNoNumberIsWeak() {
        assertEquals(PasswordStrength.Weak, PasswordStrength.of("abc1"))
        assertEquals(PasswordStrength.Weak, PasswordStrength.of("longpassword"))
    }

    @Test
    fun eightWithNumberIsOkay() = assertEquals(PasswordStrength.Okay, PasswordStrength.of("sunrise2"))

    @Test
    fun longOrMixedIsStrong() {
        assertEquals(PasswordStrength.Strong, PasswordStrength.of("Sunrise2"))
        assertEquals(PasswordStrength.Strong, PasswordStrength.of("sunrise20262"))
    }
}
