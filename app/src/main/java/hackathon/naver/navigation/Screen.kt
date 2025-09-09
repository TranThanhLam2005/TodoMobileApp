package hackathon.naver.navigation

sealed class Screen(val route: String){
    // Authentication
    object LoginScreen: Screen("login_screen")
    object RegisterScreen: Screen("register_screen")


    // App Screen
    object HomeScreen: Screen("home_screen")
    object SessionScreen: Screen("session_screen")
    object SummaryScreen: Screen("summary_screen")
    object ProfileScreen: Screen("profile_screen")
}