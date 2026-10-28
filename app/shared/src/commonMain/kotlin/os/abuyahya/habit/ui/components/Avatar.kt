package os.abuyahya.habit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

/** "Layla Hassan" → "LH". Arabic names use their first letter, because Arabic letters change shape when joined. */
fun initialsOf(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return "?"
    val isArabic = words.first().first() in '؀'..'ۿ'
    if (isArabic) return words.first().take(1)
    return words.take(2).joinToString("") { it.take(1) }.uppercase()
}

/** A circle with the person's initials on one of the habit tile colors. */
@Composable
fun Avatar(name: String, colorIndex: Int, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val tiles = HayyaTheme.colors.habitTiles
    Box(
        modifier.size(size).background(tiles[colorIndex.mod(tiles.size)], CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(initialsOf(name), style = MaterialTheme.typography.labelLarge.copy(fontSize = (size.value * 0.36f).sp))
    }
}

/** A stable color for a person: the same user always gets the same avatar color. */
fun avatarColorIndex(userId: String): Int = userId.hashCode().mod(6)

/** [Avatar] with a small check badge at the end corner when [done], like the group screens. */
@Composable
fun AvatarWithBadge(name: String, colorIndex: Int, done: Boolean, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.size(size)) {
        Avatar(name, colorIndex, size)
        if (done) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size(size * 0.45f)
                    .background(colors.primary, CircleShape)
                    .border(2.dp, colors.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                HayyaIconImage(HayyaIcon.Check, contentDescription = null, size = size * 0.3f, tint = colors.onPrimary)
            }
        }
    }
}

@Preview
@Composable
private fun AvatarPreview() = HayyaPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Avatar("Layla Hassan", 0, size = 60.dp)
        Avatar("Omar", 2)
        Avatar("ليلى حسن", 4)
        AvatarWithBadge("Omar Farouk", 1, done = true)
    }
}
