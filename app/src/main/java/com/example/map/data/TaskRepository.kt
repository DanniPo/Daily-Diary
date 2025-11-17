package com.example.map.data

import android.content.Context
import android.content.SharedPreferences
import com.example.map.data.model.Task
import com.example.map.data.model.TaskAction
import com.example.map.data.model.TaskStatus
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class TaskRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("TaskData", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun saveTask(task: Task) {
        val tasks = getAllTasks().toMutableList()
        val existingIndex = tasks.indexOfFirst { it.id == task.id }

        if (existingIndex != -1) {
            tasks[existingIndex] = task
        } else {
            tasks.add(task)
        }

        saveTasks(tasks)
    }

    fun deleteTask(taskId: String) {
        val tasks = getAllTasks().toMutableList()
        val task = tasks.find { it.id == taskId }

        if (task != null) {
            val deletedTask = task.copy(isDeleted = true)
            tasks[tasks.indexOf(task)] = deletedTask
            saveTasks(tasks)

            // Log deletion action
            logTaskAction(TaskAction(
                taskId = taskId,
                action = "deleted",
                timestamp = System.currentTimeMillis()
            ))
        }
    }

    fun getAllTasks(): List<Task> {
        val tasksJson = prefs.getString("tasks", "[]") ?: "[]"
        val type = object : TypeToken<List<Task>>() {}.type
        val tasks: List<Task> = gson.fromJson(tasksJson, type)
        return updateTaskStatuses(tasks)
    }

    fun getTasksForDate(date: String): List<Task> {
        return getAllTasks().filter { it.deadline == date && !it.isDeleted }
    }

    fun getPendingTasks(): List<Task> {
        return getAllTasks().filter {
            it.status == TaskStatus.PENDING && !it.isDeleted
        }
    }

    fun getCompletedTasks(): List<Task> {
        return getAllTasks().filter {
            it.status == TaskStatus.COMPLETED && !it.isDeleted
        }
    }

    fun getOverdueTasks(): List<Task> {
        return getAllTasks().filter {
            it.status == TaskStatus.OVERDUE && !it.isDeleted
        }
    }

    fun markTaskComplete(taskId: String) {
        val tasks = getAllTasks().toMutableList()
        val taskIndex = tasks.indexOfFirst { it.id == taskId }

        if (taskIndex != -1) {
            tasks[taskIndex] = tasks[taskIndex].copy(status = TaskStatus.COMPLETED)
            saveTasks(tasks)

            logTaskAction(TaskAction(
                taskId = taskId,
                action = "completed",
                timestamp = System.currentTimeMillis()
            ))
        }
    }

    fun markTaskIncomplete(taskId: String, reason: String) {
        val tasks = getAllTasks().toMutableList()
        val taskIndex = tasks.indexOfFirst { it.id == taskId }

        if (taskIndex != -1) {
            tasks[taskIndex] = tasks[taskIndex].copy(
                status = TaskStatus.INCOMPLETE,
                incompletionReason = reason
            )
            saveTasks(tasks)

            logTaskAction(TaskAction(
                taskId = taskId,
                action = "incomplete",
                timestamp = System.currentTimeMillis(),
                reason = reason
            ))
        }
    }

    fun extendTaskDeadline(taskId: String, newDeadline: String) {
        val tasks = getAllTasks().toMutableList()
        val taskIndex = tasks.indexOfFirst { it.id == taskId }

        if (taskIndex != -1) {
            tasks[taskIndex] = tasks[taskIndex].copy(
                deadline = newDeadline,
                status = TaskStatus.PENDING
            )
            saveTasks(tasks)

            logTaskAction(TaskAction(
                taskId = taskId,
                action = "extended",
                timestamp = System.currentTimeMillis(),
                newDeadline = newDeadline
            ))
        }
    }

    fun getTaskHistory(): List<TaskAction> {
        val historyJson = prefs.getString("task_history", "[]") ?: "[]"
        val type = object : TypeToken<List<TaskAction>>() {}.type
        return gson.fromJson(historyJson, type)
    }

    private fun saveTasks(tasks: List<Task>) {
        val editor = prefs.edit()
        editor.putString("tasks", gson.toJson(tasks))
        editor.apply()
    }

    private fun logTaskAction(action: TaskAction) {
        val history = getTaskHistory().toMutableList()
        history.add(action)

        val editor = prefs.edit()
        editor.putString("task_history", gson.toJson(history))
        editor.apply()
    }

    private fun updateTaskStatuses(tasks: List<Task>): List<Task> {
        val today = dateFormat.format(Date())

        return tasks.map { task ->
            when {
                task.status == TaskStatus.COMPLETED || task.isDeleted -> task
                isDateBefore(task.deadline, today) -> task.copy(status = TaskStatus.OVERDUE)
                else -> task
            }
        }
    }

    private fun isDateBefore(date1: String, date2: String): Boolean {
        return try {
            val d1 = dateFormat.parse(date1)
            val d2 = dateFormat.parse(date2)
            d1 != null && d2 != null && d1.before(d2)
        } catch (e: Exception) {
            false
        }
    }
}