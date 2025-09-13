package hackathon.naver.presentation.profile

import androidx.compose.runtime.Composable

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import hackathon.naver.R
import hackathon.naver.navigation.Screen

@Composable
fun ProfileScreen(
    rootNavController: NavController   // global navigation (logout)
) {
    val viewModel: ProfileViewModel = hiltViewModel()

    val user by viewModel.user.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFF1C1), Color(0xFFFFD6E0)) // cartoon gradient
                )
            )
    ) {
        if(isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFEC407A))
            }
        }else{
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp).padding(top = 110.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Header
                Text(
                    text = "Your ZenDo Profile 🌈",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFEC407A),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Avatar
                Image(
                    painter = painterResource(id = R.drawable.avatar), // replace with real avatar
                    contentDescription = "Profile Avatar",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Full Name
                user?.let { ProfileInfoCard(label = "Full Name", value = it.fullName) }

                Spacer(modifier = Modifier.height(12.dp))

                // Email
                user?.let { ProfileInfoCard(label = "Email", value = it.email) }

                Spacer(modifier = Modifier.height(20.dp))

                // Special: Mood of the Day
                MoodCard(rootNavController = rootNavController)
            }
        }
    }
}

@Composable
fun ProfileInfoCard(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333)
            )
        }
    }
}

@Composable
fun MoodCard(
    rootNavController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val moods = listOf("😎 Chill", "🌻 Happy", "🔥 Motivated", "🎉 Excited", "🧘 Calm")
    var moodIndex by remember { mutableStateOf((0..moods.lastIndex).random()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEC407A)),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Mood of the Day 💖",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = moods[moodIndex],
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ){
                Button(
                    onClick = { moodIndex = (moods.indices).random() },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFFEC407A)
                    )
                ) {
                    Text("✨ Change Mood ✨")
                }
                Button(
                    onClick = {
                        rootNavController.navigate(Screen.LoginScreen.route) {
                            viewModel.logout()
                            launchSingleTop = true
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFFEC407A)
                    )
                ) {
                    Text("Logout")
                }
            }
        }
    }
}