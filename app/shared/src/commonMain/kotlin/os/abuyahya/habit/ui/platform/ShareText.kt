package os.abuyahya.habit.ui.platform

import androidx.compose.runtime.Composable

/** Opens the phone's share sheet (WhatsApp, Messages…) with [text]. */
@Composable
expect fun rememberShareText(): (text: String) -> Unit
