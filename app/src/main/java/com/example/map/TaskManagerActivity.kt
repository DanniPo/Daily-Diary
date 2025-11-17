package com.example.map

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.map.adapters.TaskAdapter
import com.example.map.data.TaskRepository
import com.example.map.data.model.Task
import com.example.map.data.model.TaskStatus
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.tabs.TabLayout
import java.text.SimpleDateFormat
import java.util.*

class TaskManagerActivity : AppCompatActivity() {

    private lateinit var taskRepository: TaskRepository
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var rvTasks: RecyclerView
    private lateinit var fabAddTask: FloatingActionButton
    private lateinit var tabLayout: TabLayout

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_manager)

        taskRepository = TaskRepository(this)

        initializeViews()
        setupRecyclerView()
        setupTabLayout()
        loadTasks()
    }

    private fun initializeViews() {
        rvTasks = findViewById(R.id.rvTasks)
        fabAddTask = findViewById(R.id.fabAddTask)
        tabLayout = findViewById(R.id.tabLayout)

        fabAddTask.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            tasks = mutableListOf(),
            onTaskClick = { task ->
                showTaskDetailsDialog(task)
            },
            onTaskChecked = { task, isChecked ->
                handleTaskChecked(task, isChecked)
            },
            onTaskEdit = { task ->
                showEditTaskDialog(task)
            },
            onTaskDelete = { task ->
                showDeleteTaskConfirmation(task)
            }
        )

        rvTasks.apply {
            layoutManager = LinearLayoutManager(this@TaskManagerActivity)
            adapter = taskAdapter
        }
    }

    private fun setupTabLayout() {
        tabLayout.addTab(tabLayout.newTab().setText("All").setContentDescription("Show all tasks"))
        tabLayout.addTab(tabLayout.newTab().setText("Pending").setContentDescription("Show pending tasks"))
        tabLayout.addTab(tabLayout.newTab().setText("Completed").setContentDescription("Show completed tasks"))
        tabLayout.addTab(tabLayout.newTab().setText("Overdue").setContentDescription("Show overdue tasks"))

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                loadTasks()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun loadTasks() {
        val tasks = when (tabLayout.selectedTabPosition) {
            0 -> taskRepository.getAllTasks().filter { !it.isDeleted }
            1 -> taskRepository.getPendingTasks()
            2 -> taskRepository.getCompletedTasks()
            3 -> taskRepository.getOverdueTasks()
            else -> taskRepository.getAllTasks().filter { !it.isDeleted }
        }
        taskAdapter.updateTasks(tasks)
    }

    private fun showAddTaskDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val etTitle = dialogView.findViewById<TextInputEditText>(R.id.etTaskTitle)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.etTaskDescription)
        val btnSelectDeadline = dialogView.findViewById<MaterialButton>(R.id.btnSelectDeadline)

        var selectedDeadline = ""

        btnSelectDeadline.setOnClickListener {
            showDatePicker { date ->
                selectedDeadline = date
                btnSelectDeadline.text = "Deadline: ${displayDateFormat.format(dateFormat.parse(date))}"
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Create New Task")
            .setView(dialogView)
            .setPositiveButton("Create") { _, _ ->
                val title = etTitle.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (selectedDeadline.isEmpty()) {
                    Toast.makeText(this, "Please select a deadline", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val task = Task(
                    title = title,
                    description = etDescription.text.toString().trim(),
                    deadline = selectedDeadline,
                    createdDate = dateFormat.format(Date())
                )

                taskRepository.saveTask(task)
                loadTasks()
                Toast.makeText(this, "Task created!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditTaskDialog(task: Task) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val etTitle = dialogView.findViewById<TextInputEditText>(R.id.etTaskTitle)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.etTaskDescription)
        val btnSelectDeadline = dialogView.findViewById<MaterialButton>(R.id.btnSelectDeadline)

        etTitle.setText(task.title)
        etDescription.setText(task.description)
        var selectedDeadline = task.deadline
        btnSelectDeadline.text = "Deadline: ${displayDateFormat.format(dateFormat.parse(task.deadline))}"

        btnSelectDeadline.setOnClickListener {
            showDatePicker { date ->
                selectedDeadline = date
                btnSelectDeadline.text = "Deadline: ${displayDateFormat.format(dateFormat.parse(date))}"
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Task")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val title = etTitle.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val updatedTask = task.copy(
                    title = title,
                    description = etDescription.text.toString().trim(),
                    deadline = selectedDeadline
                )

                taskRepository.saveTask(updatedTask)
                loadTasks()
                Toast.makeText(this, "Task updated!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun handleTaskChecked(task: Task, isChecked: Boolean) {
        if (isChecked) {
            taskRepository.markTaskComplete(task.id)
            Toast.makeText(this, "Task completed!", Toast.LENGTH_SHORT).show()
            loadTasks()
        } else {
            showIncompleteTaskDialog(task)
        }
    }

    private fun showIncompleteTaskDialog(task: Task) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_incomplete_task, null)
        val etReason = dialogView.findViewById<TextInputEditText>(R.id.etIncompletionReason)

        AlertDialog.Builder(this)
            .setTitle("Task Not Completed")
            .setMessage("Why wasn't this task completed?")
            .setView(dialogView)
            .setPositiveButton("Submit") { _, _ ->
                val reason = etReason.text.toString().trim()
                if (reason.isEmpty()) {
                    Toast.makeText(this, "Please provide a reason", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                taskRepository.markTaskIncomplete(task.id, reason)
                showIncompleteTaskActionsDialog(task)
            }
            .setNegativeButton("Cancel") { _, _ ->
                loadTasks()
            }
            .show()
    }

    private fun showIncompleteTaskActionsDialog(task: Task) {
        val options = arrayOf("Extend Deadline", "Delete Task")

        AlertDialog.Builder(this)
            .setTitle("What would you like to do?")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showExtendDeadlineDialog(task)
                    1 -> showDeleteTaskConfirmation(task)
                }
            }
            .setNegativeButton("Cancel") { _, _ ->
                loadTasks()
            }
            .show()
    }

    private fun showExtendDeadlineDialog(task: Task) {
        showDatePicker { newDeadline ->
            taskRepository.extendTaskDeadline(task.id, newDeadline)
            Toast.makeText(this, "Deadline extended!", Toast.LENGTH_SHORT).show()
            loadTasks()
        }
    }

    private fun showDeleteTaskConfirmation(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete \"${task.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                taskRepository.deleteTask(task.id)
                Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show()
                loadTasks()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showTaskDetailsDialog(task: Task) {
        val message = buildString {
            append("Title: ${task.title}\n\n")
            if (task.description.isNotEmpty()) {
                append("Description: ${task.description}\n\n")
            }
            append("Deadline: ${displayDateFormat.format(dateFormat.parse(task.deadline))}\n")
            append("Status: ${task.status.name}\n")
            if (task.incompletionReason.isNotEmpty()) {
                append("\nIncompletion Reason: ${task.incompletionReason}")
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Task Details")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(year, month, day)
                onDateSelected(dateFormat.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}