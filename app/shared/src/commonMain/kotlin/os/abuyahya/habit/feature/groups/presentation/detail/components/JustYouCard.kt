package os.abuyahya.habit.feature.groups.presentation.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.just_you_body
import habit_app.app.shared.generated.resources.just_you_title
import habit_app.app.shared.generated.resources.share_invite
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.groups.presentation.components.InviteCodeText
import os.abuyahya.habit.ui.components.PrimaryButton
import os.abuyahya.habit.ui.components.cardShadow
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** Shown while nobody else has joined: the code, and a button to share it. */
@Composable
fun JustYouCard(inviteCode: String, onShare: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier.fillMaxWidth().cardShadow(shape).background(MaterialTheme.colorScheme.surface, shape).padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("🪑", fontSize = 44.sp)
        Text(stringResource(Res.string.just_you_title), style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp), textAlign = TextAlign.Center)
        Text(
            stringResource(Res.string.just_you_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 260.dp),
        )
        InviteCodeText(inviteCode, fontSize = 22.sp, modifier = Modifier.padding(top = 6.dp))
        PrimaryButton(stringResource(Res.string.share_invite), onClick = onShare, modifier = Modifier.padding(top = 6.dp))
    }
}

@Preview
@Composable
private fun JustYouCardPreview() = HayyaPreview { JustYouCard("K7P-2QXM", onShare = {}) }

@Preview
@Composable
private fun JustYouCardArabicPreview() = HayyaPreview(Language.AR) { JustYouCard("K7P-2QXM", onShare = {}) }
