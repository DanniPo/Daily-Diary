package com.example.map.data.model

import java.util.*

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val deadline: String, // Format: yyyy-MM-dd
    val createdDate: String,
    var status: TaskStatus = TaskStatus.PENDING,
    var incompletionReason: String = "",
    val isDeleted: Boolean = false
)

enum class TaskStatus {
    PENDING,
    COMPLETED,
    OVERDUE,
    INCOMPLETE
}

data class TaskAction(
    val taskId: String,
    val action: String, // "completed", "incomplete", "extended", "deleted"
    val timestamp: Long,
    val reason: String = "",
    val newDeadline: String = ""
)

