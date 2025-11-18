package ru.thetrapnest.timemanager.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.thetrapnest.timemanager.di.ServiceLocator
import ru.thetrapnest.timemanager.models.Task
import ru.thetrapnest.timemanager.models.User
import ru.thetrapnest.timemanager.repository.TaskRepositoryInterface
import ru.thetrapnest.timemanager.models.TaskUpdates
import java.time.LocalDateTime

class TaskViewModel(
    private val taskRepository: TaskRepositoryInterface
) : ViewModel() {
    var tasks = SnapshotStateList<Task>()
        private set
    
    var selectedTask by mutableStateOf<Task?>(null)
        private set
    
    var taskError by mutableStateOf<String?>(null)
        private set
    
    fun loadTasksForUser(user: User) {
        taskError = null
        viewModelScope.launch {
            try {
                taskRepository.getTasksByUser(user.id).collect { userTasks ->
                    tasks.clear()
                    tasks.addAll(userTasks)
                }
            } catch (e: Exception) {
                taskError = "Failed to load tasks: ${e.message}"
            }
        }
    }
    
    fun createTask(
        title: String,
        description: String?,
        deadline: LocalDateTime,
        ownerId: String
    ) {
        taskError = null
        viewModelScope.launch {
            try {
                val task = ru.thetrapnest.timemanager.models.Task(
                    id = java.util.UUID.randomUUID().toString(),
                    title = title,
                    description = description,
                    deadline = deadline,
                    createdAt = LocalDateTime.now(),
                    isCompleted = false,
                    ownerId = ownerId
                )
                taskRepository.insertTask(task)
            } catch (e: Exception) {
                taskError = "Failed to create task: ${e.message}"
            }
        }
    }
    
    fun updateTask(taskId: String, updates: TaskUpdates) {
        taskError = null
        viewModelScope.launch {
            try {
                val existingTask = tasks.find { it.id == taskId }
                if (existingTask != null) {
                    val updatedTask = existingTask.copy(
                        title = updates.title ?: existingTask.title,
                        description = updates.description ?: existingTask.description,
                        deadline = updates.deadline ?: existingTask.deadline,
                        isCompleted = updates.isCompleted ?: existingTask.isCompleted
                        // Note: sharedWith is not updated in this simplified implementation
                    )
                    taskRepository.updateTask(updatedTask)
                }
            } catch (e: Exception) {
                taskError = "Failed to update task: ${e.message}"
            }
        }
    }
    
    fun deleteTask(taskId: String) {
        taskError = null
        viewModelScope.launch {
            try {
                taskRepository.deleteTask(taskId)
                tasks.removeIf { it.id == taskId }
                if (selectedTask?.id == taskId) {
                    selectedTask = null
                }
            } catch (e: Exception) {
                taskError = "Failed to delete task: ${e.message}"
            }
        }
    }
    
    fun selectTask(task: Task?) {
        selectedTask = task
    }
    
    fun toggleTaskCompletion(taskId: String) {
        val task = tasks.find { it.id == taskId }
        if (task != null) {
            updateTask(taskId, TaskUpdates(isCompleted = !task.isCompleted))
        }
    }
    
    fun shareTask(taskId: String, userId: String) {
        taskError = null
        viewModelScope.launch {
            try {
                val updatedTask = taskRepository.shareTask(taskId, userId)
                if (updatedTask != null) {
                    val index = tasks.indexOfFirst { it.id == taskId }
                    if (index != -1) {
                        tasks[index] = updatedTask
                    }
                    if (selectedTask?.id == taskId) {
                        selectedTask = updatedTask
                    }
                }
            } catch (e: Exception) {
                taskError = "Failed to share task: ${e.message}"
            }
        }
    }
}