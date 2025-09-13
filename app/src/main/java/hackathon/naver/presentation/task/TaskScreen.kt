package hackathon.naver.presentation.task

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import hackathon.naver.domain.model.Task
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TaskScreen() {
    val viewModel: TaskViewModel = hiltViewModel()
    val sessions by viewModel.sessions.collectAsState()
    val dailyTasks by viewModel.dailyTasks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    val calendar = Calendar.getInstance()
    val todayIndex = calendar.get(Calendar.DAY_OF_WEEK) - 1
    val todayDate = calendar.get(Calendar.DAY_OF_MONTH)

    var selectedDay by remember { mutableStateOf(todayIndex) }

    // ✅ Title date updates with selectedDay
    val selectedDate = remember(selectedDay) {
        calendar.clone() as Calendar
    }.apply {
        set(Calendar.DAY_OF_MONTH, todayDate - todayIndex + selectedDay)
    }

    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val selectedDateString = dateFormat.format(selectedDate.time)
    LaunchedEffect(selectedDay) {
        viewModel.loadDataForDate(selectedDateString)
    }
    val today = Calendar.getInstance()

    // Remove time components to compare only dates
    today.set(Calendar.HOUR_OF_DAY, 0)
    today.set(Calendar.MINUTE, 0)
    today.set(Calendar.SECOND, 0)
    today.set(Calendar.MILLISECOND, 0)

    val selected = selectedDate.clone() as Calendar
    selected.set(Calendar.HOUR_OF_DAY, 0)
    selected.set(Calendar.MINUTE, 0)
    selected.set(Calendar.SECOND, 0)
    selected.set(Calendar.MILLISECOND, 0)

    val diffDays = ((selected.timeInMillis - today.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()

    val dayLabel = when (diffDays) {
        0 -> "Today"
        -1 -> "Yesterday"
        1 -> "Tomorrow"
        else -> SimpleDateFormat("EEEE", Locale.getDefault()).format(selected.time)
    }

    var showDialogForSession by remember { mutableStateOf<String?>(null) }
    var showAddTodayTask by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFF1C1), Color(0xFFFFD6E0)) // pastel bg
                )
            )
            .padding(horizontal = 16.dp).padding(top = 60.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dayLabel,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(selected.time),
                fontSize = 18.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = {showAddTodayTask = true }
            ) {
                Icon(
                    imageVector = Icons.Default.MoreHoriz,
                    contentDescription = "More Options",
                    tint = Color(0xFFff80ab)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // --- Calendar Row ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            daysOfWeek.forEachIndexed { index, day ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (index == selectedDay) Color(0xFFff80ab) else Color.White.copy(0.5f)
                        )
                        .clickable { selectedDay = index } // ✅ user selects
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                ) {
                    Text(
                        text = day,
                        fontWeight = FontWeight.Bold,
                        color = if (index == selectedDay) Color.White else Color.DarkGray
                    )

                    // Show actual dates (relative to today)
                    val dateForDay = todayDate - todayIndex + index
                    Text(
                        text = dateForDay.toString(),
                        color = if (index == selectedDay) Color.White else Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if(isLoading){
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ){
                CircularProgressIndicator(color = Color(0xFFEC407A))
            }
        }else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxSize().padding(bottom = 110.dp)
            ) {
                sessions.forEach { sessionWithTasks ->
                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ){
                                // Session Title
                                Text(
                                    text = sessionWithTasks.session,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFEC407A),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                IconButton(
                                    onClick = { showDialogForSession = sessionWithTasks.id }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreHoriz,
                                        contentDescription = "More Options",
                                        tint = Color(0xFFff80ab)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            // Tasks inside session
                            sessionWithTasks.tasks.forEach { task ->
                                TaskItem(
                                    taskName = task.task,
                                    isChecked = task.isDone,
                                    onCheckedChange = { checked ->
                                        // 1. Update UI immediately
                                        viewModel.updateTaskLocally(sessionWithTasks.id, task.copy(isDone = checked))
                                        viewModel.markTaskCompleted(sessionWithTasks.id, selectedDateString, task.copy(isDone = checked))
                                    },
                                    onDelete = {
                                        viewModel.deletePermanentTaskLocally(task)
                                        viewModel.deletePermanentTask(selectedDateString, sessionWithTasks.id, task)
                                    }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
                item{
                    if(dailyTasks.isEmpty()) return@item
                    // Session Title
                    Text(
                        text = "Daily Tasks",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEC407A),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    dailyTasks.forEach { task ->
                        DailyTaskItem(
                            taskName = task.task,
                            isChecked = task.isDone,
                            onCheckedChange = { checked ->
                                // 1. Update UI immediately
                                viewModel.updateDailyTaskLocally(task.copy(isDone = checked))
                                viewModel.markDailyTaskCompleted(selectedDateString, task.copy(isDone = checked))
                            },
                            onDelete = {
                                viewModel.deleteDailyTaskLocally(task)
                                viewModel.deleteDailyTask(selectedDateString, task)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        if (showDialogForSession != null) {
            InputTaskDialog(
                sessionId = showDialogForSession!!,
                onDismiss = { showDialogForSession = null },
                onAddTask = { newTask ->
                    viewModel.addPermanentTask(selectedDateString, showDialogForSession!!, Task(task = newTask))
                }
            )
        }
        if (showAddTodayTask) {
            InputTodayTask(
                onDismiss = { showAddTodayTask = false },
                onAddTask = { newTask ->
                    viewModel.addDailyTask(selectedDateString, Task(task = newTask))
                }
            )
        }
    }
}

@Composable
fun TaskItem(
    taskName: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit = {},
    onDelete: () -> Unit = {}
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f), // 👈 give it flexible space
            verticalAlignment = Alignment.CenterVertically,
        ){
            Checkbox(
                checked = isChecked,
                onCheckedChange = {onCheckedChange(it)},
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFFff80ab),
                    uncheckedColor = Color.Gray
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = taskName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isChecked) Color.Gray else Color.Black,
                textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                maxLines = 1, // 👈 restrict to 1 line
                overflow = TextOverflow.Ellipsis // 👈 show "..." if too long
            )
        }
        IconButton(
            onClick = { onDelete()}
        ) {
            Icon(
                imageVector = Icons.Default.RestoreFromTrash,
                contentDescription = "More Delete",
                tint = Color(0xFFff80ab),
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
fun DailyTaskItem(
    taskName: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit = {},
    onDelete: () -> Unit = {}
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f), // 👈 give it flexible space
            verticalAlignment = Alignment.CenterVertically,
        ){
            Checkbox(
                checked = isChecked,
                onCheckedChange = {onCheckedChange(it)},
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFFff80ab),
                    uncheckedColor = Color.Gray
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = taskName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isChecked) Color.Gray else Color.Black,
                textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                maxLines = 1, // 👈 restrict to 1 line
                overflow = TextOverflow.Ellipsis // 👈 show "..." if too long
            )
        }

        IconButton(
            onClick = {
                onDelete()
            }
        ) {
            Icon(
                imageVector = Icons.Default.RestoreFromTrash,
                contentDescription = "More Delete",
                tint = Color(0xFFff80ab),
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
fun InputTaskDialog(
    sessionId: String,
    onDismiss: () -> Unit,
    onAddTask: (String) -> Unit
) {
    var taskName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFFFF1C1))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = "✨ Add Task For Session✨",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFff80ab)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Input field
            TextField(
                value = taskName,
                onValueChange = { taskName = it },
                placeholder = { Text("Enter task...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.LightGray.copy(alpha = 0.3f),
                    focusedIndicatorColor = Color(0xFFEC407A),
                    unfocusedIndicatorColor = Color.LightGray,
                    cursorColor = Color(0xFFEC407A)
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "✨ This task will repeat every day ✨",
                color = Color(0xFF757575), // softer gray
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFF1C1).copy(alpha = 0.6f)) // pastel yellow bubble
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .align(Alignment.CenterHorizontally)
            )


            Spacer(modifier = Modifier.height(12.dp))

            // Buttons row
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.LightGray
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Cancel", color = Color.DarkGray)
                }

                Button(
                    onClick = {
                        if (taskName.isNotBlank()) {
                            onAddTask(taskName)
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFff80ab) // pink theme
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Add Task", color = Color.White)
                }
            }
        }
    }
}
@Composable
fun InputTodayTask(
    onDismiss: () -> Unit,
    onAddTask: (String) -> Unit
) {
    var taskName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFFFF1C1))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = "✨ Add Task For Today ✨",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFff80ab)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Input field
            TextField(
                value = taskName,
                onValueChange = { taskName = it },
                placeholder = { Text("Enter task...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.LightGray.copy(alpha = 0.3f),
                    focusedIndicatorColor = Color(0xFFEC407A),
                    unfocusedIndicatorColor = Color.LightGray,
                    cursorColor = Color(0xFFEC407A)
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "✨ This task is just for today ✨",
                color = Color(0xFF757575), // softer gray
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFF1C1).copy(alpha = 0.6f)) // pastel yellow bubble
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .align(Alignment.CenterHorizontally)
            )


            Spacer(modifier = Modifier.height(16.dp))

            // Buttons row
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.LightGray
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Cancel", color = Color.DarkGray)
                }

                Button(
                    onClick = {
                        if (taskName.isNotBlank()) {
                            onAddTask(taskName)
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFff80ab) // pink theme
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Add Task", color = Color.White)
                }
            }
        }
    }
}