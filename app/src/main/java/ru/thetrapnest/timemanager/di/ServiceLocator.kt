package ru.thetrapnest.timemanager.di

import android.content.Context
import ru.thetrapnest.timemanager.auth.AuthService
import ru.thetrapnest.timemanager.database.DatabaseRepository
import ru.thetrapnest.timemanager.notification.NotificationService
import ru.thetrapnest.timemanager.repository.TaskRepository
import ru.thetrapnest.timemanager.repository.TaskRepositoryInterface

object ServiceLocator {
    private var authService: AuthService? = null
    private var taskRepository: TaskRepository? = null
    private var databaseRepository: DatabaseRepository? = null
    private var notificationService: NotificationService? = null
    
    fun provideAuthService(): AuthService {
        return authService ?: AuthService().also { authService = it }
    }
    
    fun provideTaskRepository(): TaskRepositoryInterface {
        return taskRepository ?: TaskRepository().also { taskRepository = it }
    }
    
    fun provideDatabaseRepository(context: Context): ru.thetrapnest.timemanager.repository.TaskRepositoryInterface {
        return databaseRepository ?: DatabaseRepository(context).also { databaseRepository = it }
    }
    
    fun provideNotificationService(context: Context): NotificationService {
        val repository = provideDatabaseRepository(context)
        return notificationService ?: NotificationService(repository).also { notificationService = it }
    }
    
    fun cleanup() {
        authService = null
        taskRepository = null
        databaseRepository = null
        notificationService = null
    }
}