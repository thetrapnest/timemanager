package ru.thetrapnest.timemanager.repository

import kotlinx.coroutines.flow.Flow
import ru.thetrapnest.timemanager.models.Task
import java.time.LocalDateTime

interface TaskRepositoryInterface {
    fun getTasksByUser(userId: String): Flow<List<Task>>
    suspend fun getTaskById(taskId: String): Task?
    suspend fun insertTask(task: Task)
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(taskId: String): Boolean
    suspend fun shareTask(taskId: String, userId: String): Task?
    suspend fun getTasksWithUpcomingDeadlines(): List<Task>
}