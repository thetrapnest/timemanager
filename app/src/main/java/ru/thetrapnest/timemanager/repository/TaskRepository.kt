package ru.thetrapnest.timemanager.repository

import ru.thetrapnest.timemanager.models.Task
import ru.thetrapnest.timemanager.models.TaskUpdates
import java.time.LocalDateTime
import java.util.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class TaskRepository : TaskRepositoryInterface {
    private val tasks = mutableMapOf<String, Task>()
    
    // Helper methods for non-suspend functions
    private fun createTask(
        title: String,
        description: String?,
        deadline: LocalDateTime,
        ownerId: String
    ): Task {
        val taskId = UUID.randomUUID().toString()
        val task = Task(
            id = taskId,
            title = title,
            description = description,
            deadline = deadline,
            createdAt = LocalDateTime.now(),
            isCompleted = false,
            ownerId = ownerId
        )
        tasks[taskId] = task
        return task
    }
    
    private fun getTaskByIdInternal(taskId: String): Task? {
        return tasks[taskId]
    }
    
    private fun getTasksByUserInternal(userId: String): List<Task> {
        return tasks.values.filter { 
            it.ownerId == userId || it.sharedWith.contains(userId) 
        }.sortedBy { it.deadline }
    }
    
    private fun updateTaskInternal(taskId: String, updates: TaskUpdates): Task? {
        val existingTask = tasks[taskId] ?: return null
        
        val updatedTask = existingTask.copy(
            title = updates.title ?: existingTask.title,
            description = updates.description ?: existingTask.description,
            deadline = updates.deadline ?: existingTask.deadline,
            isCompleted = updates.isCompleted ?: existingTask.isCompleted,
            sharedWith = updates.sharedWith ?: existingTask.sharedWith
        )
        
        tasks[taskId] = updatedTask
        return updatedTask
    }
    
    private fun deleteTaskInternal(taskId: String): Boolean {
        return tasks.remove(taskId) != null
    }
    
    private fun shareTaskInternal(taskId: String, userId: String): Task? {
        val task = tasks[taskId] ?: return null
        if (task.sharedWith.contains(userId)) return task
        
        val updatedSharedWith = task.sharedWith + userId
        val updatedTask = task.copy(sharedWith = updatedSharedWith)
        tasks[taskId] = updatedTask
        return updatedTask
    }
    
    private fun getTasksWithUpcomingDeadlinesInternal(): List<Task> {
        val now = LocalDateTime.now()
        val threshold = now.plusHours(24) // Tasks due within 24 hours
        return tasks.values.filter { 
            !it.isCompleted && it.deadline.isAfter(now) && it.deadline.isBefore(threshold) 
        }
    }
    
    // Interface implementations
    override fun getTasksByUser(userId: String): Flow<List<Task>> {
        return flowOf(getTasksByUserInternal(userId))
    }
    
    override suspend fun getTaskById(taskId: String): Task? {
        return getTaskByIdInternal(taskId)
    }
    
    override suspend fun insertTask(task: Task) {
        tasks[task.id] = task
    }
    
    override suspend fun updateTask(task: Task) {
        tasks[task.id] = task
    }
    
    override suspend fun deleteTask(taskId: String): Boolean {
        return deleteTaskInternal(taskId)
    }
    
    override suspend fun shareTask(taskId: String, userId: String): Task? {
        return shareTaskInternal(taskId, userId)
    }
    
    override suspend fun getTasksWithUpcomingDeadlines(): List<Task> {
        return getTasksWithUpcomingDeadlinesInternal()
    }
}