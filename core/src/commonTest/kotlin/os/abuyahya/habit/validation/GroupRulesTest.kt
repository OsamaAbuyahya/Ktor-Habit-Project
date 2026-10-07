package os.abuyahya.habit.validation

import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GroupRulesTest {

    @Test
    fun nameRules() {
        assertEquals(emptyList(), GroupRules.validateName("Morning Crew"))
        assertEquals(emptyList(), GroupRules.validateName("شلة الصباح"))
        assertEquals(listOf(FieldError("name", ErrorCodes.NAME_EMPTY)), GroupRules.validateName("  "))
        assertEquals(listOf(FieldError("name", ErrorCodes.NAME_TOO_LONG)), GroupRules.validateName("a".repeat(41)))
    }

    @Test
    fun codesAreNormalizedHoweverTheyAreTyped() {
        listOf("K7P-2QXM", "k7p-2qxm", " K7P 2QXM ", "k7p2qxm").forEach {
            assertEquals("K7P2QXM", GroupRules.normalizeCode(it), it)
        }
    }

    @Test
    fun onlySevenLettersFromTheAlphabetAreValid() {
        assertTrue(GroupRules.isValidCode("K7P2QXM"))
        assertFalse(GroupRules.isValidCode("K7P2QX")) // too short
        assertFalse(GroupRules.isValidCode("K7P2QXM2")) // too long
        assertFalse(GroupRules.isValidCode("K0P2QXM")) // 0 is not in the alphabet
    }

    @Test
    fun codesAreShownWithADash() {
        assertEquals("K7P-2QXM", GroupRules.formatCode("K7P2QXM"))
    }

    @Test
    fun alphabetHasNoLookAlikes() {
        "0O1IL".forEach { assertFalse(it in GroupRules.CODE_ALPHABET, "$it") }
        assertEquals(31, GroupRules.CODE_ALPHABET.length)
    }
}
