package ru.thetrapnest.timemanager.repository

import kotlinx.coroutines.flow.Flow
import ru.thetrapnest.timemanager.database.DatabaseRepository
import ru.thetrapnest.timemanager.models.Task
import ru.thetrapnest.timemanager.models.TaskUpdates
import java.time.LocalDateTime

class DatabaseTaskRepository(
    private val databaseRepository: DatabaseRepository
) : TaskRepositoryInterface {
    private var currentUserTasks: List<Task> = emptyList()
    
    override fun getTasksByUser(userId: String): Flow<List<Task>> {
        return databaseRepository.getTasksByUser(userId)
    }
    
    override suspend fun getTaskById(taskId: String): Task? {
        return databaseRepository.getTaskById(taskId)
    }
    
    override suspend fun insertTask(task: Task) {
        databaseRepository.insertTask(task)
    }
    
    override suspend fun updateTask(task: Task) {
        databaseRepository.updateTask(task)
    }
    
    override suspend fun deleteTask(taskId: String): Boolean {
        return databaseRepository.deleteTask(taskId)
    }
    
    override suspend fun shareTask(taskId: String, userId: String): Task? {
        return databaseRepository.shareTask(taskId, userId)
    }
    
    override suspend fun getTasksWithUpcomingDeadlines(): List<Task> {
        return databaseRepository.getTasksWithUpcomingDeadlines()
    }
}