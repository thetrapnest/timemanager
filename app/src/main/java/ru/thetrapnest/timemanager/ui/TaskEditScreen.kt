package ru.thetrapnest.timemanager.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import ru.thetrapnest.timemanager.models.Task
import ru.thetrapnest.timemanager.models.TaskUpdates
import ru.thetrapnest.timemanager.viewmodel.AuthViewModel
import ru.thetrapnest.timemanager.viewmodel.TaskViewModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun TaskEditScreen(
    task: Task?,
    authViewModel: AuthViewModel,
    taskViewModel: TaskViewModel,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(TextFieldValue(task?.description ?: "")) }
    var date by remember { mutableStateOf(task?.deadline?.toLocalDate() ?: LocalDate.now()) }
    var time by remember { mutableStateOf(task?.deadline?.toLocalTime() ?: LocalTime.now().withSecond(0).withNano(0)) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var shareUserId by remember { mutableStateOf("") }
    
    val scrollState = rememberScrollState()
    val currentUser = authViewModel.currentUser
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (task == null) "Create Task" else "Edit Task") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (task != null) {
                        IconButton(onClick = {
                            taskViewModel.deleteTask(task.id)
                            onBack()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                    IconButton(onClick = {
                        val deadline = LocalDateTime.of(date, time)
                        if (task == null) {
                            // Create new task
                            currentUser?.let {
                                taskViewModel.createTask(title, description.text, deadline, it.id)
                            }
                        } else {
                            // Update existing task
                            taskViewModel.updateTask(
                                task.id,
                                ru.thetrapnest.timemanager.models.TaskUpdates(
                                    title = if (title != task.title) title else null,
                                    description = if (description.text != task.description) description.text else null,
                                    deadline = if (deadline != task.deadline) deadline else null
                                )
                            )
                        }
                        onBack()
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 5
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Deadline",
                style = MaterialTheme.typography.titleMedium
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(onClick = { showDatePicker = true }) {
                    Text(date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")))
                }
                
                Button(onClick = { showTimePicker = true }) {
                    Text(time.format(DateTimeFormatter.ofPattern("HH:mm")))
                }
            }
            
            if (task != null) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Share Task",
                    style = MaterialTheme.typography.titleMedium
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = shareUserId,
                        onValueChange = { shareUserId = it },
                        label = { Text("User ID to share with") },
                        modifier = Modifier.weight(1f)
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = {
                            if (shareUserId.isNotEmpty()) {
                                taskViewModel.shareTask(task.id, shareUserId)
                                shareUserId = ""
                            }
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                }
                
                if (task.sharedWith.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Shared with: ${task.sharedWith.joinToString(", ")}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            taskViewModel.taskError?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
    
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            }
        ) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = date.atStartOfDay().toInstant(java.time.ZoneId.systemDefault().rules.getOffset(java.time.Instant.now())).toEpochMilli()
            )
            DatePicker(
                state = datePickerState
            )
            LaunchedEffect(datePickerState.selectedDateMillis) {
                datePickerState.selectedDateMillis?.let { dateMillis ->
                    date = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(dateMillis), java.time.ZoneId.systemDefault()).toLocalDate()
                }
            }
        }
    }
    
    if (showTimePicker) {
        TimePickerDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTimePicker = false
                    }
                ) {
                    Text("OK")
                }
            }
        ) {
            val timePickerState = rememberTimePickerState(
                initialHour = time.hour,
                initialMinute = time.minute
            )
            TimePicker(
                state = timePickerState
            )
            LaunchedEffect(timePickerState.hour, timePickerState.minute) {
                time = LocalTime.of(timePickerState.hour, timePickerState.minute)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                content()
            }
        }
    )
}