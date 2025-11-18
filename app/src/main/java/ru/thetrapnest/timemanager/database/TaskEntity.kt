package ru.thetrapnest.timemanager.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String?,
    val deadline: LocalDateTime,
    val createdAt: LocalDateTime,
    val isCompleted: Boolean,
    val ownerId: String,
    val sharedWith: List<String>
)