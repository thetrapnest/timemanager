package ru.thetrapnest.timemanager.database

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.thetrapnest.timemanager.models.Task
import ru.thetrapnest.timemanager.models.User
import ru.thetrapnest.timemanager.repository.TaskRepositoryInterface
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class DatabaseRepository(context: Context) : TaskRepositoryInterface {
    private val database = AppDatabase.getDatabase(context)
    private val taskDao = database.taskDao()
    private val userDao = database.userDao()
    
    // TaskRepositoryInterface implementations
    override fun getTasksByUser(userId: String): Flow<List<Task>> {
        return taskDao.getTasksByUser(userId).map { taskEntities ->
            taskEntities.map { it.toTask() }
        }
    }
    
    override suspend fun getTaskById(taskId: String): Task? {
        return taskDao.getTaskById(taskId)?.toTask()
    }
    
    override suspend fun insertTask(task: Task) {
        taskDao.insertTask(task.toTaskEntity())
    }
    
    override suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.toTaskEntity())
    }
    
    override suspend fun deleteTask(taskId: String): Boolean {
        return taskDao.deleteTask(taskId) > 0
    }
    
    override suspend fun getTasksWithUpcomingDeadlines(): List<Task> {
        val now = LocalDateTime.now()
        val threshold = now.plusHours(24)
        val nowStr = now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val thresholdStr = threshold.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        
        return taskDao.getTasksWithUpcomingDeadlines(nowStr, thresholdStr)
            .map { it.toTask() }
    }
    
    override suspend fun shareTask(taskId: String, userId: String): Task? {
        val taskEntity = taskDao.getTaskById(taskId) ?: return null
        if (taskEntity.sharedWith.contains(userId)) return taskEntity.toTask()
        
        val updatedSharedWith = taskEntity.sharedWith + userId
        val updatedTaskEntity = taskEntity.copy(sharedWith = updatedSharedWith)
        taskDao.updateTask(updatedTaskEntity)
        return updatedTaskEntity.toTask()
    }
    
    // User operations
    fun getAllUsers(): Flow<List<User>> {
        return userDao.getAllUsers().map { userEntities ->
            userEntities.map { it.toUser() }
        }
    }
    
    suspend fun getUserById(userId: String): User? {
        return userDao.getUserById(userId)?.toUser()
    }
    
    suspend fun getUserByUsernameOrEmail(username: String): User? {
        return userDao.getUserByUsernameOrEmail(username)?.toUser()
    }
    
    suspend fun insertUser(user: User) {
        userDao.insertUser(user.toUserEntity())
    }
    
    suspend fun deleteUser(userId: String): Boolean {
        return userDao.deleteUser(userId) > 0
    }
}

// Extension functions to convert between entities and models
fun UserEntity.toUser(): User {
    return User(
        id = id,
        username = username,
        email = email,
        password = password
    )
}

fun User.toUserEntity(): UserEntity {
    return UserEntity(
        id = id,
        username = username,
        email = email,
        password = password
    )
}

fun TaskEntity.toTask(): Task {
    return Task(
        id = id,
        title = title,
        description = description,
        deadline = deadline,
        createdAt = createdAt,
        isCompleted = isCompleted,
        ownerId = ownerId,
        sharedWith = sharedWith
    )
}

fun Task.toTaskEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        title = title,
        description = description,
        deadline = deadline,
        createdAt = createdAt,
        isCompleted = isCompleted,
        ownerId = ownerId,
        sharedWith = sharedWith
    )
}