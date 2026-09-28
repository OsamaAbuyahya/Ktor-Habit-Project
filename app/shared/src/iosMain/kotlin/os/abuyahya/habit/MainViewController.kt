package os.abuyahya.habit

import androidx.compose.ui.window.ComposeUIViewController
import os.abuyahya.habit.di.initKoin

private var koinStarted = false

fun MainViewController() = ComposeUIViewController(
    configure = {
        if (!koinStarted) {
            initKoin()
            koinStarted = true
        }
    },
) { App() }
