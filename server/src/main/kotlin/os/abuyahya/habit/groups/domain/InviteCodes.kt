package os.abuyahya.habit.groups.domain

import os.abuyahya.habit.validation.GroupRules
import java.security.SecureRandom

/** Makes random invite codes. */
fun interface InviteCodeGenerator {
    fun next(): String
}

/**
 * SecureRandom, not Random: Random's next values can be predicted from earlier ones,
 * so someone who saw a few codes could guess the next. SecureRandom can't be predicted.
 */
class SecureInviteCodeGenerator(private val random: SecureRandom = SecureRandom()) : InviteCodeGenerator {
    override fun next(): String = buildString(GroupRules.CODE_LENGTH) {
        repeat(GroupRules.CODE_LENGTH) { append(GroupRules.CODE_ALPHABET[random.nextInt(GroupRules.CODE_ALPHABET.length)]) }
    }
}
