package os.abuyahya.habit.feature.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import habit_app.app.shared.generated.resources.Res
import habit_app.app.shared.generated.resources.account
import habit_app.app.shared.generated.resources.log_out
import org.jetbrains.compose.resources.stringResource
import os.abuyahya.habit.ui.components.HayyaIcon
import os.abuyahya.habit.ui.components.HayyaIconImage
import os.abuyahya.habit.ui.components.cardShadow
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** A grey section title ("Preferences", "Account") over a white rounded card. */
@Composable
fun ProfileSection(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 8.dp),
        )
        val shape = RoundedCornerShape(24.dp)
        Column(
            Modifier.fillMaxWidth().cardShadow(shape).background(MaterialTheme.colorScheme.surface, shape).padding(horizontal = 16.dp, vertical = 6.dp),
            content = content,
        )
    }
}

/** One tappable row in a profile card: an icon and a label. */
@Composable
fun ProfileRow(icon: HayyaIcon, label: String, onClick: () -> Unit, color: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HayyaIconImage(icon, contentDescription = null, tint = color)
        Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = color)
    }
}

@Preview
@Composable
private fun ProfileSectionPreview() = HayyaPreview {
    ProfileSection(stringResource(Res.string.account)) {
        ProfileRow(HayyaIcon.Logout, stringResource(Res.string.log_out), onClick = {})
    }
}

@Preview
@Composable
private fun ProfileSectionArabicPreview() = HayyaPreview(Language.AR) {
    ProfileSection(stringResource(Res.string.account)) {
        ProfileRow(HayyaIcon.Logout, stringResource(Res.string.log_out), onClick = {})
    }
}
