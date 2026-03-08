package com.studyplanner.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.studyplanner.R
import com.studyplanner.model.Priority
import com.studyplanner.model.Task
import java.text.SimpleDateFormat
import java.util.Locale

class TaskAdapter(
    private var tasks: List<Task>,
    private val onCheckedChanged: (Task, Boolean) -> Unit,
    private val onTaskClick: (Task) -> Unit = {}
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val viewPriority: View = itemView.findViewById(R.id.viewPriority)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val tvSubject: TextView = itemView.findViewById(R.id.tvSubject)
        val tvDueTime: TextView = itemView.findViewById(R.id.tvDueTime)
        val cbDone: CheckBox = itemView.findViewById(R.id.cbTaskDone)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.tvTitle.text = task.title
        holder.tvSubject.text = task.subject
        holder.tvDueTime.text = " · Due ${timeFormat.format(task.dueDate)}"
        holder.cbDone.isChecked = task.isCompleted

        // Priority color
        val priorityColor = when (task.priority) {
            Priority.HIGH -> Color.parseColor("#E94560")
            Priority.MEDIUM -> Color.parseColor("#FFB347")
            Priority.LOW -> Color.parseColor("#4CAF88")
        }
        holder.viewPriority.setBackgroundColor(priorityColor)

        // Strike through for completed
        holder.tvTitle.alpha = if (task.isCompleted) 0.5f else 1.0f

        holder.cbDone.setOnCheckedChangeListener { _, isChecked ->
            onCheckedChanged(task, isChecked)
        }

        holder.itemView.setOnClickListener { onTaskClick(task) }
    }

    override fun getItemCount() = tasks.size

    fun updateTasks(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }
}
