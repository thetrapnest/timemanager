package ru.thetrapnest.timemanager.models

import java.time.LocalDateTime

data class TaskUpdates(
    val title: String? = null,
    val description: String? = null,
    val deadline: LocalDateTime? = null,
    val isCompleted: Boolean? = null,
    val sharedWith: List<String>? = null
)