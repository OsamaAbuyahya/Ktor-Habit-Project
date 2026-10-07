package os.abuyahya.habit.validation

import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.FieldError

object GroupRules {
    const val NAME_MAX_LENGTH = 40
    const val MAX_MEMBERS = 8

    /**
     * Invite code letters: no 0/O, 1/I/L, so codes are easy to read aloud and type.
     * 31 letters, 7 of them: 31^7 ≈ 27.5 billion codes, too many to guess by trying them all.
     * (The design's "HAY-" + 4 letters would be only ~1 million: a script could try those in hours.)
     */
    const val CODE_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
    const val CODE_LENGTH = 7

    fun validateName(name: String): List<FieldError> {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> listOf(FieldError("name", ErrorCodes.NAME_EMPTY))
            trimmed.length > NAME_MAX_LENGTH -> listOf(FieldError("name", ErrorCodes.NAME_TOO_LONG))
            else -> emptyList()
        }
    }

    /** "k7p-2qxm " → "K7P2QXM": people type codes in many ways. */
    fun normalizeCode(input: String): String = input.uppercase().filter { it in CODE_ALPHABET }

    fun isValidCode(code: String): Boolean = code.length == CODE_LENGTH && code.all { it in CODE_ALPHABET }

    /** "K7P2QXM" → "K7P-2QXM", easier to read. */
    fun formatCode(code: String): String = if (code.length == CODE_LENGTH) "${code.take(3)}-${code.drop(3)}" else code
}
