package hackathon.naver.navigation

sealed class Screen(val route: String){
    // Authentication
    object LoginScreen: Screen("login_screen")
    object RegisterScreen: Screen("register_screen")


    // App Screen
    object HomeScreen: Screen("home_screen")
    object SessionScreen: Screen("session_screen")
    object TaskScreen: Screen("task_screen")
    object ProfileScreen: Screen("profile_screen")
    object SelectedModeScreen: Screen("selected_mode_screen")
    object PoroporoTimerScreen: Screen("poroporo_timer_screen")
}