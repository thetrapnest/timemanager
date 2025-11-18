package ru.thetrapnest.timemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.thetrapnest.timemanager.database.DatabaseRepository
import ru.thetrapnest.timemanager.di.ServiceLocator
import ru.thetrapnest.timemanager.models.Task
import ru.thetrapnest.timemanager.notification.NotificationService
import ru.thetrapnest.timemanager.repository.TaskRepositoryInterface
import ru.thetrapnest.timemanager.ui.LoginScreen
import ru.thetrapnest.timemanager.ui.TaskEditScreen
import ru.thetrapnest.timemanager.ui.TaskListScreen
import ru.thetrapnest.timemanager.ui.theme.TimemanagerTheme
import ru.thetrapnest.timemanager.viewmodel.AuthViewModel
import ru.thetrapnest.timemanager.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {
    private lateinit var notificationService: NotificationService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize services with context
        val databaseRepository = ServiceLocator.provideDatabaseRepository(this)
        notificationService = ServiceLocator.provideNotificationService(this)
        
        // Start notification monitoring
        notificationService.startMonitoring()
        
        setContent {
            TimemanagerTheme {
                MainApp(databaseRepository)
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Stop notification monitoring
        notificationService.stopMonitoring()
    }
}

@Composable
fun MainApp(databaseRepository: ru.thetrapnest.timemanager.repository.TaskRepositoryInterface) {
    val authViewModel = remember { AuthViewModel() }
    val taskViewModel = remember { TaskViewModel(databaseRepository) }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }
    var selectedTask by remember { mutableStateOf<Task?>(null) }
    
    LaunchedEffect(authViewModel.isAuthenticated) {
        if (authViewModel.isAuthenticated) {
            currentScreen = Screen.TaskList
        } else {
            currentScreen = Screen.Login
        }
    }
    
    when (currentScreen) {
        Screen.Login -> {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = { currentScreen = Screen.TaskList }
            )
        }
        
        Screen.TaskList -> {
            TaskListScreen(
                authViewModel = authViewModel,
                taskViewModel = taskViewModel,
                onAddTask = { currentScreen = Screen.TaskEdit },
                onEditTask = {
                    selectedTask = it
                    currentScreen = Screen.TaskEdit
                }
            )
        }
        
        Screen.TaskEdit -> {
            TaskEditScreen(
                task = selectedTask,
                authViewModel = authViewModel,
                taskViewModel = taskViewModel,
                onBack = {
                    selectedTask = null
                    currentScreen = Screen.TaskList
                }
            )
        }
    }
}

sealed class Screen {
    object Login : Screen()
    object TaskList : Screen()
    object TaskEdit : Screen()
}
