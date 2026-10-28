package os.abuyahya.habit.feature.groups.presentation.invite.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.code_ready
import habit_app.app.shared.generated.resources.code_ready_sub
import habit_app.app.shared.generated.resources.copied
import habit_app.app.shared.generated.resources.copy_code
import habit_app.app.shared.generated.resources.go_to_group
import habit_app.app.shared.generated.resources.invite_code
import habit_app.app.shared.generated.resources.share_invite
import habit_app.app.shared.generated.resources.up_to_8
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.feature.groups.presentation.components.InviteCodeText
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.components.PrimaryButton
import os.abuyahya.habit.ui.components.SecondaryButton
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview
import os.abuyahya.habit.ui.theme.HayyaTheme

/** After creating a group: a green ✓ pops, then the code to copy or share. */
@Composable
fun GroupCreatedCard(
    groupName: String,
    inviteCode: String,
    copied: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onGoToGroup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val pop = remember { Animatable(1f) }
    val inPreview = LocalInspectionMode.current
    LaunchedEffect(Unit) {
        if (inPreview) return@LaunchedEffect
        pop.snapTo(0.86f)
        pop.animateTo(1f, keyframes { durationMillis = 500; 1.14f at 220 using FastOutSlowInEasing })
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(72.dp).graphicsLayer { scaleX = pop.value; scaleY = pop.value }.background(HayyaTheme.colors.successContainer, RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center,
            ) { HayyaIconImage(HayyaIcon.Check, contentDescription = null, size = 40.dp, tint = HayyaTheme.colors.success) }
            Text(stringResource(Res.string.code_ready), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
            Text(
                stringResource(Res.string.code_ready_sub, groupName),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 300.dp),
            )
        }
        Column(
            Modifier.fillMaxWidth().background(colors.surface, RoundedCornerShape(24.dp)).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(Res.string.invite_code), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            InviteCodeText(inviteCode)
            Button(
                onClick = onCopy,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = if (copied) HayyaTheme.colors.success else colors.onSurface,
                ),
            ) {
                HayyaIconImage(if (copied) HayyaIcon.Check else HayyaIcon.Copy, contentDescription = null, size = 18.dp)
                Text(stringResource(if (copied) Res.string.copied else Res.string.copy_code), modifier = Modifier.padding(start = 6.dp))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            HayyaIconImage(HayyaIcon.GroupsTab, contentDescription = null, size = 18.dp, tint = colors.onSurfaceVariant)
            Text(stringResource(Res.string.up_to_8), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryButton(stringResource(Res.string.share_invite), onClick = onShare)
            SecondaryButton(stringResource(Res.string.go_to_group), onClick = onGoToGroup)
        }
    }
}

@Preview
@Composable
private fun GroupCreatedCardPreview() = HayyaPreview {
    GroupCreatedCard("Gym Buddies", "K7P-2QXM", copied = false, onCopy = {}, onShare = {}, onGoToGroup = {})
}

@Preview
@Composable
private fun GroupCreatedCardArabicPreview() = HayyaPreview(Language.AR) {
    GroupCreatedCard("رفاق النادي", "K7P-2QXM", copied = true, onCopy = {}, onShare = {}, onGoToGroup = {})
}
