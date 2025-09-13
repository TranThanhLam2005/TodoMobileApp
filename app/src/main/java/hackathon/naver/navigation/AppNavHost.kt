package hackathon.naver.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Task
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Task
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import hackathon.naver.presentation.home.HomeScreen
import hackathon.naver.presentation.mode.SelectedModeScreen
import hackathon.naver.presentation.profile.ProfileScreen
import hackathon.naver.presentation.session.SessionScreen
import hackathon.naver.presentation.task.TaskScreen
import hackathon.naver.presentation.timer.PoroporoTimerScreen

enum class AppDestination(
    val route: String,
    val label: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector,
    val contentDescription: String
) {
    HOME(Screen.HomeScreen.route, "Home", Icons.Outlined.Home, Icons.Filled.Home, "Home"),
    SESSION(Screen.SessionScreen.route, "Session", Icons.Outlined.Assessment, Icons.Filled.Assessment, "Session"),
    SUMMARY(Screen.TaskScreen.route, "Task", Icons.Outlined.Task, Icons.Filled.Task, "Task"),
    PROFILE(Screen.ProfileScreen.route, "Profile", Icons.Outlined.Person, Icons.Filled.Person, "Profile")
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: AppDestination,
    modifier: Modifier = Modifier,
    rootNavController: NavController
) {
    NavHost(navController, startDestination = startDestination.route) {
        AppDestination.entries.forEach { destination ->
            composable(destination.route) {
                when (destination) {
                    AppDestination.HOME -> HomeScreen(navController)
                    AppDestination.SESSION -> SessionScreen(navController)
                    AppDestination.SUMMARY -> TaskScreen()
                    AppDestination.PROFILE -> ProfileScreen(rootNavController)

                }
            }
        }
        composable(Screen.SelectedModeScreen.route + "/{userId}"){
            backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            SelectedModeScreen(userId = userId, navController = navController)
        }
        composable(Screen.PoroporoTimerScreen.route){
            PoroporoTimerScreen()
        }
    }
}

@Composable
fun AppNavigationBar(
    rootNavController: NavController,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val startDestination = AppDestination.HOME
    var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFFFFF1C1), Color(0xFFFFD6E0)) // yellow → pink pastel
                            )
                        )
                ) {
                    NavigationBar(
                        windowInsets = NavigationBarDefaults.windowInsets,
                        containerColor = Color.Transparent // we already set color in Surface
                    ) {
                        AppDestination.entries.forEachIndexed { index, destination ->
                            NavigationBarItem(
                                selected = selectedDestination == index,
                                onClick = {
                                    if (selectedDestination != index) {
                                        navController.navigate(route = destination.route)
                                        selectedDestination = index
                                    }
                                },
                                icon = {
                                    val displayIcon = if (index == selectedDestination)
                                        destination.selectedIcon else destination.unselectedIcon
                                    Icon(
                                        displayIcon,
                                        contentDescription = destination.contentDescription,
                                        modifier = Modifier.size(26.dp),
                                        tint = if (selectedDestination == index)
                                            Color(0xFFE91E63) // active pink
                                        else
                                            Color(0xFF7E57C2) // inactive gray
                                    )
                                },
                                label = {
                                    Text(
                                        text = destination.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (selectedDestination == index) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selectedDestination == index)
                                            Color(0xFFE91E63)
                                        else
                                            Color(0xFF7E57C2)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { contentPadding ->
        AppNavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(contentPadding),
            rootNavController = rootNavController
        )
    }
}
