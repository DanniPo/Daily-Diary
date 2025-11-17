package com.example.map.adapters

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.map.R
import com.example.map.data.model.Task
import com.example.map.data.model.TaskStatus
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val onTaskClick: (Task) -> Unit,
    private val onTaskChecked: (Task, Boolean) -> Unit,
    private val onTaskEdit: (Task) -> Unit,
    private val onTaskDelete: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.taskCard)
        val checkBox: CheckBox = itemView.findViewById(R.id.cbTaskComplete)
        val tvTaskTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val tvTaskDescription: TextView = itemView.findViewById(R.id.tvTaskDescription)
        val tvTaskDeadline: TextView = itemView.findViewById(R.id.tvTaskDeadline)
        val tvOverdueLabel: TextView = itemView.findViewById(R.id.tvOverdueLabel)
        val btnEdit: ImageButton = itemView.findViewById(R.id.btnEditTask)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteTask)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.tvTaskTitle.text = task.title
        holder.tvTaskDescription.text = task.description
        holder.tvTaskDeadline.text = "Due: ${formatDate(task.deadline)}"

        // Set checkbox state
        holder.checkBox.isChecked = task.status == TaskStatus.COMPLETED

        // Handle completed tasks
        if (task.status == TaskStatus.COMPLETED) {
            holder.tvTaskTitle.paintFlags = holder.tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.cardView.alpha = 0.6f
        } else {
            holder.tvTaskTitle.paintFlags = holder.tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.cardView.alpha = 1.0f
        }

        // Handle overdue tasks
        if (task.status == TaskStatus.OVERDUE) {
            holder.tvOverdueLabel.visibility = View.VISIBLE
            holder.cardView.setCardBackgroundColor(0xFFFFEBEE.toInt()) // Light red
            holder.tvTaskDeadline.setTextColor(0xFFD32F2F.toInt()) // Red
        } else {
            holder.tvOverdueLabel.visibility = View.GONE
            holder.cardView.setCardBackgroundColor(0xFFFFFFFF.toInt()) // White
            holder.tvTaskDeadline.setTextColor(0xFF757575.toInt()) // Gray
        }

        // Show/hide description
        if (task.description.isEmpty()) {
            holder.tvTaskDescription.visibility = View.GONE
        } else {
            holder.tvTaskDescription.visibility = View.VISIBLE
        }

        // Click listeners
        holder.cardView.setOnClickListener {
            onTaskClick(task)
        }

        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            onTaskChecked(task, isChecked)
        }

        holder.btnEdit.setOnClickListener {
            onTaskEdit(task)
        }

        holder.btnDelete.setOnClickListener {
            onTaskDelete(task)
        }
    }

    override fun getItemCount(): Int = tasks.size

    fun updateTasks(newTasks: List<Task>) {
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }

    private fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            date?.let { dateFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }
}