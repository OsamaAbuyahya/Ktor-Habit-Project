package os.abuyahya.habit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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

@Preview
@Composable
private fun AvatarPreview() = HayyaPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Avatar("Layla Hassan", 0, size = 60.dp)
        Avatar("Omar", 2)
        Avatar("ليلى حسن", 4)
    }
}
