package hackathon.naver.presentation.home

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import hackathon.naver.navigation.Screen

@Composable
fun HomeScreen(
    navController: NavController
) {
    val viewModel: LoginViewModel = hiltViewModel()
    val isLoading by viewModel.isLoading.collectAsState()
    val user by viewModel.user.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFF1C1), Color(0xFFFFD6E0)) // pastel yellow → pastel pink
                )
            )
    ) {
        if(isLoading){
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ){
                CircularProgressIndicator(color = Color(0xFFEC407A))
            }
        }else{
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .padding(top = 110.dp)
                ,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
//                 Greeting + Mascot
            Text(
                text = "👋 Hey ${user?.fullName}!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Cursive,
                color = Color(0xFF444444)
            )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ready to focus today?",
                    fontSize = 18.sp,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Cartoon Mascot Placeholder
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF8E7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🐱", fontSize = 60.sp) // Cute mascot (replaceable with image later)
                }
                Spacer(modifier = Modifier.height(24.dp))

                if(user?.mode == null){
                    // Big Cartoon Start Button
                    Spacer(modifier = Modifier.height(30.dp))
                    Button(
                        onClick = {
                            Log.d("HomeScreen", "userId: ${user?.id}")
                            navController.navigate(Screen.SelectedModeScreen.route + "/${user?.id}")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFA726),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                    ) {
                        Text("🎯 Start By Choosing Mode", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }else{

                    // Mode Overview
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F7FA)),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text("🎓 Current Mode: ${user?.mode?.title}" ,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Cursive,
                                fontSize = 20.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text("Next: Math Class 9:00–11:00")
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Task Progress
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFD1C4E9)),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("✅ Tasks Progress",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Cursive,
                                fontSize = 20.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = 0.6f,
                                color = Color(0xFF7E57C2),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("You’ve completed 3 of 5 tasks today!")
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Big Cartoon Start Button
                    Button(
                        onClick = {
                            navController.navigate(Screen.PoroporoTimerScreen.route)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFA726),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                    ) {
                        Text("🎯 Start Focus", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Cartoon Feedback / Mascot Speech
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF59D)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "🌙 You’ve been most productive at night. Want to switch to Night Owl Mode?",
                            modifier = Modifier.padding(16.dp),
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }
}