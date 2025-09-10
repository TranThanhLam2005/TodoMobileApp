package hackathon.naver.presentation.session

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SessionItem(val id: String, val title: String, val subtitle: String, val iconType: IconType)
enum class IconType { PLAY, TIMER, STAR }

@Composable
fun SessionScreen(modifier: Modifier = Modifier) {
    // sample sessions
    val sessions = listOf(
        SessionItem("s1", "Cartoon Warm-up", "5 min — quick stretch", IconType.PLAY),
        SessionItem("s2", "Creative Sprint", "15 min — focus games", IconType.TIMER),
        SessionItem("s3", "Fun Review", "8 min — recap & badges", IconType.STAR)
    )

    var selectedId by remember { mutableStateOf<String?>(null) }

    // background gradient
    val backgroundBrush = Brush.verticalGradient(
        listOf(Color(0xFFFFF1C1), Color(0xFFFFD6E0)) // pastel bg
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(20.dp)
    ) {
        // decorative floating blobs (cartoon-ish)
        CartoonBlobs()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Choose a Session",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Cursive,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Text(
                text = "Short, playful sessions to brighten your day 🌟",
                fontSize = 16.sp,
                color = Color(0xFF6B6B6B),
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Session list
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                sessions.forEach { item ->
                    SessionCard(
                        item = item,
                        isSelected = selectedId == item.id,
                        onClick = { selectedId = if (selectedId == item.id) null else item.id }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Big playful CTA (if a session selected)
            val isAnySelected = selectedId != null
            Card(
                modifier = Modifier
                    .height(54.dp)
                    .width(220.dp)
                    .scale(if (isAnySelected) 1.03f else 1.0f)
                    .clickable(enabled = isAnySelected) { /* start session */ },
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = if (isAnySelected) Color(0xFF6A8CFF) else Color(0xFFE0E0E0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start",
                        tint = if (isAnySelected) Color.White else Color.DarkGray,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isAnySelected) "Start Session" else "Pick a session",
                        color = if (isAnySelected) Color.White else Color.DarkGray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
@Composable
private fun SessionCard(item: SessionItem, isSelected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.03f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .scale(scale)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFFFF3D9) else Color.White)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Main content
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // icon bubble
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(
                            brush = Brush.radialGradient(listOf(Color(0xFFFFD3A5), Color(0xFFFFA07A))),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when (item.iconType) {
                        IconType.PLAY -> Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        IconType.TIMER -> Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White)
                        IconType.STAR -> Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Cursive
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.subtitle,
                        fontSize = 13.sp,
                        color = Color(0xFF6B6B6B)
                    )
                }
            }

            // "Selected" tag at top end
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(Color(0xFF6A8CFF), shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Selected",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}


@Composable
private fun CartoonBlobs() {
    // decorative floating shapes: simple Canvas
    Box(modifier = Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        Canvas(modifier = Modifier.fillMaxSize()) {
            // soft big top-left blob
            drawCircle(
                color = Color(0xFFFFF0D6),
                radius = size.minDimension * 0.32f,
                center = Offset(x = -size.width * 0.08f, y = -size.height * 0.05f)
            )
            // right-hand squiggle-ish rotated rectangle (cartoon)
            rotate(18f, pivot = center) {
                drawRect(
                    color = Color(0xFFDDEAFF),
                    topLeft = Offset(x = size.width * 0.72f, y = size.height * 0.05f),
                    size = androidx.compose.ui.geometry.Size(width = size.width * 0.5f, height = size.height * 0.25f),
                    alpha = 0.85f
                )
            }
            // small bottom blob
            drawCircle(
                color = Color(0xFFFFE6F2),
                radius = size.minDimension * 0.16f,
                center = Offset(x = size.width * 0.85f, y = size.height * 0.92f)
            )
        }
    }
}
