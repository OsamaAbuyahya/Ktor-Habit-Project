package os.abuyahya.habit.ui.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The snackbar of the logged-in shell (`MainNavHost`), so any tab can show a message above the nav bar.
 * Null outside the shell, for example in previews.
 */
val LocalAppSnackbarHostState = staticCompositionLocalOf<SnackbarHostState?> { null }
