package com.studyplanner.model

import java.util.Date

enum class Priority { LOW, MEDIUM, HIGH }

data class Task(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val description: String = "",
    val subject: String,
    val dueDate: Date,
    val priority: Priority = Priority.MEDIUM,
    var isCompleted: Boolean = false
)

data class Reminder(
    val id: Long = System.currentTimeMillis(),
    val taskId: Long,
    val reminderTime: Date,
    val type: ReminderType = ReminderType.NOTIFICATION,
    val repeat: Boolean = false
)

enum class ReminderType { NOTIFICATION, ALARM, SILENT }
