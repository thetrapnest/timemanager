package ru.thetrapnest.timemanager.notification

import ru.thetrapnest.timemanager.models.Task
import ru.thetrapnest.timemanager.repository.TaskRepositoryInterface
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationService(private val taskRepository: TaskRepositoryInterface) {
    private val timer = Timer()
    private var isRunning = false
    
    fun startMonitoring() {
        if (isRunning) return
        
        isRunning = true
        // Check for upcoming deadlines every 30 minutes
        timer.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                checkUpcomingDeadlines()
            }
        }, 0, 30 * 60 * 1000) // 30 minutes in milliseconds
    }
    
    fun stopMonitoring() {
        timer.cancel()
        isRunning = false
    }
    
    private fun checkUpcomingDeadlines() {
        CoroutineScope(Dispatchers.IO).launch {
            val upcomingTasks = taskRepository.getTasksWithUpcomingDeadlines()
            for (task in upcomingTasks) {
                sendNotification(task)
            }
        }
    }
    
    private fun sendNotification(task: Task) {
        // In a real app, this would send an actual notification
        // For simulation, we'll just print to console
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        val deadlineStr = task.deadline.format(formatter)
        println("NOTIFICATION: Task '${task.title}' is due soon! Deadline: $deadlineStr")
        
        // Also simulate email notification
        sendEmailNotification(task)
    }
    
    private fun sendEmailNotification(task: Task) {
        // Simulate sending an email
        println("EMAIL SENT: Reminder for task '${task.title}' with deadline ${task.deadline}")
    }
    
    fun sendImmediateNotification(task: Task) {
        sendNotification(task)
    }
}