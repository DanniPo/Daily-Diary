package com.example.map

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.map.adapters.EmotionAdapter
import com.example.map.adapters.TaskAdapter
import com.example.map.data.TaskRepository
import com.example.map.models.Emotion
import com.example.map.models.PredefinedEmotions
import com.example.map.data.model.Task
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class DiaryEntryActivity : AppCompatActivity() {

    private lateinit var tvEntryDate: TextView
    private lateinit var etTitle: TextInputEditText
    private lateinit var etContent: TextInputEditText
    private lateinit var btnSave: Button
    private lateinit var btnDelete: Button
    private lateinit var btnAddEmotion: MaterialButton
    private lateinit var rvEmotions: RecyclerView
    private lateinit var rvDailyTasks: RecyclerView
    private lateinit var tvTasksSection: TextView
    private lateinit var emotionAdapter: EmotionAdapter
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var taskRepository: TaskRepository
    private lateinit var btnAddTask: MaterialButton

    private val selectedEmotions = mutableListOf<Emotion>()
    private val gson = Gson()

    private var selectedDate: String = ""
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diary_entry)

        // Get date from intent
        val year = intent.getIntExtra("year", -1)
        val month = intent.getIntExtra("month", -1)
        val day = intent.getIntExtra("day", -1)

        if (year == -1 || month == -1 || day == -1) {
            Toast.makeText(this, "Invalid date", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val calendar = Calendar.getInstance()
        calendar.set(year, month, day)
        selectedDate = dateFormat.format(calendar.time)

        taskRepository = TaskRepository(this)

        initializeViews()
        setupEmotionRecyclerView()
        setupTaskRecyclerView()
        setupListeners()
        loadEntry()
        loadTasksForDate()
    }

    override fun onResume() {
        super.onResume()
        // Reload tasks when returning from Task Manager
        loadTasksForDate()
    }

    private fun initializeViews() {
        tvEntryDate = findViewById(R.id.tvEntryDate)
        etTitle = findViewById(R.id.etTitle)
        etContent = findViewById(R.id.etContent)
        btnSave = findViewById(R.id.btnSave)
        btnDelete = findViewById(R.id.btnDelete)
        btnAddEmotion = findViewById(R.id.btnAddEmotion)
        btnAddTask = findViewById(R.id.btnAddTask)
        rvEmotions = findViewById(R.id.rvEmotions)
        rvDailyTasks = findViewById(R.id.rvDailyTasks)
        tvTasksSection = findViewById(R.id.tvTasksSection)


        // Display formatted date
        val calendar = Calendar.getInstance()
        val dateParts = selectedDate.split("-")
        calendar.set(dateParts[0].toInt(), dateParts[1].toInt() - 1, dateParts[2].toInt())
        tvEntryDate.text = displayDateFormat.format(calendar.time)
    }

    private fun setupEmotionRecyclerView() {
        emotionAdapter = EmotionAdapter(
            emotions = selectedEmotions,
            onEmotionUpdated = { position, updatedEmotion ->
                selectedEmotions[position] = updatedEmotion
            },
            onEmotionDeleted = { position ->
                showDeleteEmotionConfirmation(position)
            }
        )

        rvEmotions.apply {
            layoutManager = LinearLayoutManager(this@DiaryEntryActivity)
            adapter = emotionAdapter
        }
    }

    private fun setupTaskRecyclerView() {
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

        rvDailyTasks.apply {
            layoutManager = LinearLayoutManager(this@DiaryEntryActivity)
            adapter = taskAdapter
        }
    }

    private fun setupListeners() {
        btnSave.setOnClickListener {
            saveEntry()
        }

        btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }

        btnAddEmotion.setOnClickListener {
            showEmotionSelectionDialog()
        }
        btnAddTask.setOnClickListener {
            showAddTaskDialog()
        }


    }
    private fun showAddTaskDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val etTitle = dialogView.findViewById<TextInputEditText>(R.id.etTaskTitle)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.etTaskDescription)
        val btnSelectDeadline = dialogView.findViewById<MaterialButton>(R.id.btnSelectDeadline)

        var taskDeadline = selectedDate
        try {
            val deadlineDate = dateFormat.parse(selectedDate)
            btnSelectDeadline.text = "Deadline: ${displayDateFormat.format(deadlineDate!!)}"
        } catch (e: Exception) {
            btnSelectDeadline.text = "Select Deadline"
        }

        btnSelectDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()

            val dateParts = selectedDate.split("-")
            calendar.set(dateParts[0].toInt(), dateParts[1].toInt() - 1, dateParts[2].toInt())

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    taskDeadline = dateFormat.format(calendar.time)
                    btnSelectDeadline.text = "Deadline: ${displayDateFormat.format(calendar.time)}"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        AlertDialog.Builder(this)
            .setTitle("Create Task for ${tvEntryDate.text}")
            .setView(dialogView)
            .setPositiveButton("Create") { _, _ ->
                val title = etTitle.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(this, "Please enter a task title", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val task = Task(
                    title = title,
                    description = etDescription.text.toString().trim(),
                    deadline = taskDeadline,
                    createdDate = dateFormat.format(Date())
                )

                taskRepository.saveTask(task)
                Toast.makeText(this, "Task created!", Toast.LENGTH_SHORT).show()
                loadTasksForDate()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadTasksForDate() {
        val tasks = taskRepository.getTasksForDate(selectedDate)
        taskAdapter.updateTasks(tasks)

        val tvNoTasks = findViewById<TextView>(R.id.tvNoTasks)

        if (tasks.isEmpty()) {
            tvTasksSection.text = "Tasks for this day (0)"
            rvDailyTasks.visibility = View.GONE
            tvNoTasks?.visibility = View.VISIBLE
        } else {
            tvTasksSection.text = "Tasks for this day (${tasks.size})"
            rvDailyTasks.visibility = View.VISIBLE
            tvNoTasks?.visibility = View.GONE
        }
    }

    private fun handleTaskChecked(task: Task, isChecked: Boolean) {
        if (isChecked) {
            taskRepository.markTaskComplete(task.id)
            Toast.makeText(this, "Task completed! ✓", Toast.LENGTH_SHORT).show()
            loadTasksForDate()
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
                    loadTasksForDate() // Reload to restore checkbox
                    return@setPositiveButton
                }

                taskRepository.markTaskIncomplete(task.id, reason)
                showIncompleteTaskActionsDialog(task)
            }
            .setNegativeButton("Cancel") { _, _ ->
                loadTasksForDate() // Reload to restore checkbox
            }
            .setCancelable(false)
            .show()
    }

    private fun showIncompleteTaskActionsDialog(task: Task) {
        val options = arrayOf("Extend Deadline", "Delete Task", "Keep as Incomplete")

        AlertDialog.Builder(this)
            .setTitle("What would you like to do with this task?")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showExtendDeadlineDialog(task)
                    1 -> showDeleteTaskConfirmation(task)
                    2 -> {
                        Toast.makeText(this, "Task marked as incomplete", Toast.LENGTH_SHORT).show()
                        loadTasksForDate()
                    }
                }
            }
            .setCancelable(false)
            .show()
    }

    private fun showExtendDeadlineDialog(task: Task) {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(year, month, day)
                val newDeadline = dateFormat.format(calendar.time)
                taskRepository.extendTaskDeadline(task.id, newDeadline)
                Toast.makeText(this, "Deadline extended to ${displayDateFormat.format(calendar.time)}", Toast.LENGTH_SHORT).show()
                loadTasksForDate()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showEditTaskDialog(task: Task) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val etTitle = dialogView.findViewById<TextInputEditText>(R.id.etTaskTitle)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.etTaskDescription)
        val btnSelectDeadline = dialogView.findViewById<MaterialButton>(R.id.btnSelectDeadline)

        etTitle.setText(task.title)
        etDescription.setText(task.description)
        var selectedDeadline = task.deadline

        try {
            val deadlineDate = dateFormat.parse(task.deadline)
            btnSelectDeadline.text = "Deadline: ${displayDateFormat.format(deadlineDate)}"
        } catch (e: Exception) {
            btnSelectDeadline.text = "Select Deadline"
        }

        btnSelectDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    selectedDeadline = dateFormat.format(calendar.time)
                    btnSelectDeadline.text = "Deadline: ${displayDateFormat.format(calendar.time)}"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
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
                Toast.makeText(this, "Task updated!", Toast.LENGTH_SHORT).show()
                loadTasksForDate()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteTaskConfirmation(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete \"${task.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                taskRepository.deleteTask(task.id)
                Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show()
                loadTasksForDate()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showTaskDetailsDialog(task: Task) {
        val displayFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val message = buildString {
            append("Title: ${task.title}\n\n")
            if (task.description.isNotEmpty()) {
                append(" Description:\n${task.description}\n\n")
            }
            try {
                val deadlineDate = dateFormat.parse(task.deadline)
                append("Deadline: ${displayFormat.format(deadlineDate)}\n")
            } catch (e: Exception) {
                append("Deadline: ${task.deadline}\n")
            }
            append("Status: ${task.status.name}\n")

            if (task.incompletionReason.isNotEmpty()) {
                append("\nIncompletion Reason:\n${task.incompletionReason}")
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Task Details")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .setNeutralButton("Edit") { _, _ ->
                showEditTaskDialog(task)
            }
            .show()
    }

    private fun showEmotionSelectionDialog() {
        val emotionNames = PredefinedEmotions.emotions.map { it.name }.toMutableList()
        emotionNames.add("+ Create Custom Emotion")

        AlertDialog.Builder(this)
            .setTitle("Select an Emotion")
            .setItems(emotionNames.toTypedArray()) { _, which ->
                if (which == emotionNames.size - 1) {
                    showCreateCustomEmotionDialog()
                } else {
                    val emotion = PredefinedEmotions.emotions[which]
                    addEmotion(emotion)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showCreateCustomEmotionDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val etTitle = dialogView.findViewById<TextInputEditText>(R.id.etTaskTitle)
        etTitle.hint = "Emotion name"

        // Hide description and deadline button
        dialogView.findViewById<View>(R.id.etTaskDescription)?.visibility = View.GONE
        dialogView.findViewById<View>(R.id.btnSelectDeadline)?.visibility = View.GONE

        AlertDialog.Builder(this)
            .setTitle("Create Custom Emotion")
            .setView(dialogView)
            .setPositiveButton("Create") { _, _ ->
                val emotionName = etTitle.text.toString().trim()
                if (emotionName.isNotEmpty()) {
                    val customEmotion = Emotion(
                        id = "custom_${System.currentTimeMillis()}",
                        name = emotionName,
                        intensity = 5,
                        color = getRandomColor(),
                        isCustom = true
                    )
                    addEmotion(customEmotion)
                    saveCustomEmotion(customEmotion)
                } else {
                    Toast.makeText(this, "Please enter an emotion name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addEmotion(emotion: Emotion) {
        if (selectedEmotions.any { it.name == emotion.name }) {
            Toast.makeText(this, "${emotion.name} is already added", Toast.LENGTH_SHORT).show()
            return
        }
        emotionAdapter.addEmotion(emotion.copy())
    }

    private fun showDeleteEmotionConfirmation(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Remove Emotion")
            .setMessage("Are you sure you want to remove this emotion?")
            .setPositiveButton("Remove") { _, _ ->
                emotionAdapter.removeEmotion(position)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadEntry() {
        val prefs = getSharedPreferences("DiaryEntries", MODE_PRIVATE)

        val title = prefs.getString("${selectedDate}_title", "")
        val content = prefs.getString("${selectedDate}_content", "")
        etTitle.setText(title)
        etContent.setText(content)

        val emotionsJson = prefs.getString("${selectedDate}_emotions", "[]")
        val type = object : TypeToken<List<Emotion>>() {}.type
        val loadedEmotions: List<Emotion> = gson.fromJson(emotionsJson, type)


        selectedEmotions.clear()
        selectedEmotions.addAll(loadedEmotions)
        emotionAdapter.notifyDataSetChanged()
    }

    private fun saveEntry() {
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()

        if (title.isEmpty() && content.isEmpty() && selectedEmotions.isEmpty()) {
            Toast.makeText(this, "Please write something or add emotions", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences("DiaryEntries", MODE_PRIVATE)
        val editor = prefs.edit()

        editor.putString("${selectedDate}_title", title)
        editor.putString("${selectedDate}_content", content)
        editor.putLong("${selectedDate}_timestamp", System.currentTimeMillis())

        val emotionsJson = gson.toJson(selectedEmotions)
        editor.putString("${selectedDate}_emotions", emotionsJson)

        val existingDates = prefs.getStringSet("entry_dates", mutableSetOf()) ?: mutableSetOf()
        existingDates.add(selectedDate)
        editor.putStringSet("entry_dates", existingDates)

        editor.apply()

        val emotionCount = if (selectedEmotions.isEmpty()) "" else " with ${selectedEmotions.size} emotion(s)"
        Toast.makeText(this, "Entry saved$emotionCount!", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete Entry")
            .setMessage("Are you sure you want to delete this entry and all its emotions?")
            .setPositiveButton("Delete") { _, _ ->
                deleteEntry()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteEntry() {
        val prefs = getSharedPreferences("DiaryEntries", MODE_PRIVATE)
        val editor = prefs.edit()

        editor.remove("${selectedDate}_title")
        editor.remove("${selectedDate}_content")
        editor.remove("${selectedDate}_timestamp")
        editor.remove("${selectedDate}_emotions")

        val existingDates = prefs.getStringSet("entry_dates", mutableSetOf())?.toMutableSet()
        existingDates?.remove(selectedDate)
        editor.putStringSet("entry_dates", existingDates)

        editor.apply()

        Toast.makeText(this, "Entry deleted", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun saveCustomEmotion(emotion: Emotion) {
        val prefs = getSharedPreferences("CustomEmotions", MODE_PRIVATE)
        val existingEmotionsJson = prefs.getString("custom_emotions", "[]")
        val type = object : TypeToken<MutableList<Emotion>>() {}.type
        val existingEmotions: MutableList<Emotion> = gson.fromJson(existingEmotionsJson, type)

        if (!existingEmotions.any { it.name == emotion.name }) {
            existingEmotions.add(emotion)
            val editor = prefs.edit()
            editor.putString("custom_emotions", gson.toJson(existingEmotions))
            editor.apply()
        }
    }

    private fun getRandomColor(): String {
        val colors = listOf(
            "#FF6347", "#FFD700", "#32CD32", "#4169E1",
            "#FF69B4", "#FFA500", "#9370DB", "#87CEEB",
            "#DC143C", "#00CED1", "#FF1493", "#00FF7F",
            "#FF4500", "#DA70D6", "#20B2AA", "#F08080"
        )
        return colors.random()
    }
}

