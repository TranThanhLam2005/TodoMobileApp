package hackathon.naver.presentation.mode

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import hackathon.naver.domain.model.UserMode
import hackathon.naver.navigation.Screen

@Composable
fun SelectedModeScreen(
    userId: String?,
    navController: NavController
) {
    Log.d("SelectedModeScreen", "userId: $userId")
    var selectedMode by remember { mutableStateOf<UserMode?>(null) }

    val viewModel: SelectedModeViewModel = hiltViewModel()
    val isLoading by viewModel.isLoading.collectAsState()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFF1C1), Color(0xFFFFD6E0)) // soft cartoon pastel
                )
            )
            .padding(horizontal = 16.dp).padding(top = 50.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Absolute.Left,
            verticalAlignment = Alignment.CenterVertically
        ){
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = Color(0xFFff80ab),
                modifier = Modifier
                    .size(30.dp)
                    .clickable { navController.popBackStack() }

            )
        }

        Spacer(modifier = Modifier.height(50.dp))
        Text(
            text = "✨ Choose Your Mode ✨",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Cursive,
            color = Color(0xFF444444),
            modifier = Modifier.padding(top = 24.dp, bottom = 16.dp)
        )

        CartoonModeCard(
            title = UserMode.STUDENT.title,
            icon = UserMode.STUDENT.emoji,
            description = UserMode.STUDENT.description,
            color = Color(0xFFa5d6a7), // pastel green
            selected = selectedMode == UserMode.STUDENT,
            onClick = { selectedMode = UserMode.STUDENT }
        )

        CartoonModeCard(
            title = UserMode.WORK.title,
            icon = UserMode.WORK.emoji,
            description = UserMode.WORK.description,
            color = Color(0xFF90caf9), // pastel blue
            selected = selectedMode == UserMode.WORK,
            onClick = { selectedMode = UserMode.WORK }
        )

        CartoonModeCard(
            title = UserMode.NIGHT_OWL.title,
            icon = UserMode.NIGHT_OWL.emoji,
            description = UserMode.NIGHT_OWL.description,
            color = Color(0xFFce93d8), // pastel purple
            selected = selectedMode == UserMode.NIGHT_OWL,
            onClick = { selectedMode = UserMode.NIGHT_OWL }
        )

        CartoonModeCard(
            title = UserMode.CUSTOM.title,
            icon = UserMode.CUSTOM.emoji,
            description = UserMode.CUSTOM.description,
            color = Color(0xFFFFCC80), // pastel orange
            selected = selectedMode == UserMode.CUSTOM,
            onClick = { selectedMode = UserMode.CUSTOM }
        )
        Spacer(modifier = Modifier.height(16.dp))
        ConfirmSelectionButton(
            selected = selectedMode != null,
            onSubmit = {
                if (userId != null) {
                    selectedMode?.let { viewModel.updateUserMode(userId, it) }
                }
                navController.navigate(Screen.HomeScreen.route)
            },
            isLoading = isLoading
        )
    }
}

@Composable
fun CartoonModeCard(
    title: String,
    icon: String,
    description: String,
    color: Color,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() }
            .then(
                if (selected) Modifier.border(
                    width = 3.dp,
                    color = Color(0xFFff80ab), // pink highlight
                    shape = RoundedCornerShape(24.dp)
                ) else Modifier
            ),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = if (selected) 1f else 0.7f)
        ),
        shape = RoundedCornerShape(24.dp),
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Cartoon-style emoji as mascot
            Text(
                text = icon,
                fontSize = 32.sp,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column {
                Text(
                    text = title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Cursive,
                    color = if (selected) Color.White else Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 16.sp,
                    color = if (selected) Color.White else Color.DarkGray
                )
            }
        }
    }
}
@Composable
fun ConfirmSelectionButton(
    selected: Boolean,
    onSubmit: () -> Unit,
    isLoading: Boolean
) {
    Button(
        onClick = { if (selected) onSubmit() },
        enabled = selected, // only clickable if user selected a card
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color(0xFFff80ab) else Color.LightGray,
            contentColor = Color.White,
            disabledContainerColor = Color(0xFFE0E0E0),
            disabledContentColor = Color.Gray
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (selected) 6.dp else 0.dp
        )
    ) {
        if(isLoading){
            CircularProgressIndicator(color = Color.White)
        }else{
            Text(
                text = if (selected) "✨ Confirm My Mode ✨" else "Select a Mode First",
                fontFamily = if(selected) FontFamily.Cursive else null,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
