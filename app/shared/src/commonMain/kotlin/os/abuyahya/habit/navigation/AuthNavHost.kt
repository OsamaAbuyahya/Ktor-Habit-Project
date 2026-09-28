package os.abuyahya.habit.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import os.abuyahya.habit.feature.auth.presentation.login.LoginRoute
import os.abuyahya.habit.feature.auth.presentation.signup.SignUpRoute
import os.abuyahya.habit.feature.auth.presentation.welcome.WelcomeScreen

@Serializable private data object WelcomeDestination
@Serializable private data object SignUpDestination
@Serializable private data object LoginDestination

/** Screens for logged-out users. After a successful login the session changes and [App] shows the home screen. */
@Composable
fun AuthNavHost(onToggleLanguage: () -> Unit) {
    val navController = rememberNavController()

    // Switching between sign-up and login replaces the screen, so Back always returns to Welcome.
    fun switchTo(destination: Any) = navController.navigate(destination) {
        popUpTo(WelcomeDestination)
    }

    NavHost(navController, startDestination = WelcomeDestination) {
        composable<WelcomeDestination> {
            WelcomeScreen(
                onToggleLanguage = onToggleLanguage,
                onSignUp = { navController.navigate(SignUpDestination) },
                onLogIn = { navController.navigate(LoginDestination) },
            )
        }
        composable<SignUpDestination> {
            SignUpRoute(onBack = navController::popBackStack, onLogIn = { switchTo(LoginDestination) })
        }
        composable<LoginDestination> {
            LoginRoute(onBack = navController::popBackStack, onSignUp = { switchTo(SignUpDestination) })
        }
    }
}
