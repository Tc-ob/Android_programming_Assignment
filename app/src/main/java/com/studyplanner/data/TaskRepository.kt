package com.studyplanner.data

import com.studyplanner.model.Priority
import com.studyplanner.model.Reminder
import com.studyplanner.model.Task
import java.util.Calendar
import java.util.Date

object TaskRepository {

    private val tasks = mutableListOf<Task>()
    private val reminders = mutableListOf<Reminder>()

    init {
        // Seed sample data
        val cal = Calendar.getInstance()
        cal.add(Calendar.HOUR, 3)
        tasks.add(Task(1L, "Complete Math Assignment", "Chapter 5 exercises", "Mathematics", cal.time, Priority.HIGH))
        cal.add(Calendar.HOUR, 2)
        tasks.add(Task(2L, "Read History Chapter", "Pages 120–145", "History", cal.time, Priority.MEDIUM))
        cal.add(Calendar.DAY_OF_YEAR, 1)
        tasks.add(Task(3L, "Physics Lab Report", "Write up experiment results", "Physics", cal.time, Priority.HIGH))
        cal.add(Calendar.DAY_OF_YEAR, 1)
        tasks.add(Task(4L, "French Vocabulary Quiz", "", "French", cal.time, Priority.LOW, isCompleted = true))
        cal.add(Calendar.DAY_OF_YEAR, 1)
        tasks.add(Task(5L, "CS50 Problem Set 4", "Memory allocation problems", "Computer Science", cal.time, Priority.MEDIUM))
    }

    fun getAllTasks(): List<Task> = tasks.toList()

    fun getTasksForDate(date: Date): List<Task> {
        val cal = Calendar.getInstance()
        cal.time = date
        val dayStart = cal.apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        }.time
        val dayEnd = cal.apply {
            set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59)
        }.time
        return tasks.filter { it.dueDate in dayStart..dayEnd }
    }

    fun getTodayTasks(): List<Task> = getTasksForDate(Date())

    fun getCompletedTodayCount(): Int = getTodayTasks().count { it.isCompleted }

    fun getUpcomingTasks(): List<Task> = tasks
        .filter { !it.isCompleted && it.dueDate.after(Date()) }
        .sortedBy { it.dueDate }

    fun addTask(task: Task) { tasks.add(task) }

    fun updateTask(task: Task) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index != -1) tasks[index] = task
    }

    fun deleteTask(taskId: Long) { tasks.removeIf { it.id == taskId } }

    fun toggleTaskCompletion(taskId: Long) {
        val index = tasks.indexOfFirst { it.id == taskId }
        if (index != -1) tasks[index] = tasks[index].copy(isCompleted = !tasks[index].isCompleted)
    }

    fun addReminder(reminder: Reminder) { reminders.add(reminder) }

    fun getRemindersForTask(taskId: Long): List<Reminder> =
        reminders.filter { it.taskId == taskId }

    fun getWeeklyStats(): Map<String, Int> {
        val cal = Calendar.getInstance()
        val result = linkedMapOf("Mon" to 0, "Tue" to 0, "Wed" to 0, "Thu" to 0, "Fri" to 0, "Sat" to 0, "Sun" to 0)
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        // Simulated hours per day
        val simulated = listOf(4, 6, 3, 5, 7, 5, 2)
        days.forEachIndexed { i, day -> result[day] = simulated[i] }
        return result
    }

    fun getSubjectBreakdown(): Map<String, Int> {
        return tasks.groupBy { it.subject }
            .mapValues { it.value.size }
    }

    fun getStudyStreak(): Int = 12 // Simulated streak

    fun getTotalHoursThisWeek(): Int = 32 // Simulated

    fun getCompletionRate(): Float {
        if (tasks.isEmpty()) return 0f
        return tasks.count { it.isCompleted }.toFloat() / tasks.size * 100
    }
}
