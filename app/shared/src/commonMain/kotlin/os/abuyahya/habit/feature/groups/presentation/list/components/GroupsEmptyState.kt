package os.abuyahya.habit.feature.groups.presentation.list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.no_groups_body
import habit_app.app.shared.generated.resources.no_groups_title
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** "No groups yet", with a waving hand. The Create and Join buttons sit below it. */
@Composable
fun GroupsEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.padding(bottom = 8.dp).size(128.dp).rotate(5f).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(44.dp)),
            contentAlignment = Alignment.Center,
        ) { Text("👋", fontSize = 60.sp) }
        Text(stringResource(Res.string.no_groups_title), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            stringResource(Res.string.no_groups_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 290.dp),
        )
    }
}

@Preview
@Composable
private fun GroupsEmptyStatePreview() = HayyaPreview { GroupsEmptyState() }

@Preview
@Composable
private fun GroupsEmptyStateArabicPreview() = HayyaPreview(Language.AR) { GroupsEmptyState() }
