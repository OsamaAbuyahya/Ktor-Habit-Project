package os.abuyahya.habit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import os.abuyahya.habit.ui.i18n.Language
import os.abuyahya.habit.ui.preview.HayyaPreview

/** The design's destructive confirmation: a red icon, a question, what it means, then Delete / Keep. */
@Composable
fun DestructiveDialog(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        DestructiveDialogContent(title, body, confirmLabel, cancelLabel, onConfirm, onDismiss)
    }
}

@Composable
private fun DestructiveDialogContent(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .widthIn(max = 340.dp)
            .fillMaxWidth()
            .background(colors.surface, RoundedCornerShape(28.dp))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.padding(bottom = 6.dp).size(52.dp).background(colors.errorContainer, CircleShape), contentAlignment = Alignment.Center) {
            HayyaIconImage(HayyaIcon.Delete, contentDescription = null, size = 26.dp, tint = colors.error)
        }
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val shape = RoundedCornerShape(16.dp)
            Button(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = shape,
                colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError),
            ) { Text(confirmLabel, style = MaterialTheme.typography.labelLarge) }
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = shape,
                colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceContainerHigh, contentColor = colors.onSurface),
            ) { Text(cancelLabel, style = MaterialTheme.typography.labelLarge) }
        }
    }
}

@Preview
@Composable
private fun DestructiveDialogPreview() = HayyaPreview {
    DestructiveDialogContent(
        "Delete this habit?", "Its streak history will be removed. Your groups stay as they are.",
        "Delete", "Cancel", onConfirm = {}, onDismiss = {},
    )
}

@Preview
@Composable
private fun DestructiveDialogArabicPreview() = HayyaPreview(Language.AR) {
    DestructiveDialogContent(
        "حذف هذه العادة؟", "سيُحذف سجل السلسلة الخاص بها. تبقى مجموعاتك كما هي.",
        "حذف", "إلغاء", onConfirm = {}, onDismiss = {},
    )
}
