package ru.thetrapnest.timemanager.models

import java.time.LocalDateTime

data class Task(
    val id: String,
    val title: String,
    val description: String? = null,
    val deadline: LocalDateTime,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val isCompleted: Boolean = false,
    val ownerId: String,
    val sharedWith: List<String> = emptyList() // List of user IDs this task is shared with
)