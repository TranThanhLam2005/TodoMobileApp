package hackathon.naver.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import hackathon.naver.presentation.auth.login.LoginScreen
import hackathon.naver.presentation.auth.register.RegisterScreen


@Composable
fun Navigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController();
    val currentUser = FirebaseAuth.getInstance().currentUser
    val startDestination = if (currentUser != null) "main" else Screen.LoginScreen.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(route = Screen.LoginScreen.route) {
            LoginScreen(navController)
        }
        composable(route = Screen.RegisterScreen.route) {
            RegisterScreen(navController)
        }
        composable(route = "main") {
            AppNavigationBar(navController)
        }
    }
}