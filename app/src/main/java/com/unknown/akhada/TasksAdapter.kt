package com.unknown.akhada

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.unknown.akhada.models.TaskDifficulty
import com.unknown.akhada.models.TaskItem

class TasksAdapter(
    private val tasks: List<TaskItem>,
    private val isUltimateLocked: Boolean,
    private val onTaskClick: (TaskItem) -> Unit
) : RecyclerView.Adapter<TasksAdapter.TaskViewHolder>() {

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTaskTitle)
        val tvPoints: TextView = view.findViewById(R.id.tvTaskPoints)
        val tvDifficulty: TextView = view.findViewById(R.id.tvTaskDifficulty)
        val tvDescription: TextView = view.findViewById(R.id.tvTaskDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task_row, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.tvTitle.text = task.title
        holder.tvDescription.text = task.description

        val (color, pointsText) = when (task.difficulty) {
            TaskDifficulty.EASY -> Pair(Color.parseColor("#4CAF50"), "${task.points} Points")
            TaskDifficulty.MEDIUM -> Pair(Color.parseColor("#FFEB3B"), "${task.points} Points")
            TaskDifficulty.HARD -> Pair(Color.parseColor("#FF9800"), "${task.points} Points")
            TaskDifficulty.ULTIMATE -> {
                if (isUltimateLocked) {
                    Pair(Color.parseColor("#F44336"), "Locked")
                } else {
                    Pair(Color.parseColor("#F44336"), "${task.points} Points")
                }
            }
        }

        holder.tvDifficulty.text = task.difficulty.name
        holder.tvDifficulty.setTextColor(color)
        holder.tvPoints.text = pointsText

        holder.itemView.setOnClickListener {
            if (task.difficulty == TaskDifficulty.ULTIMATE && isUltimateLocked) {
                // Ignore click or show message via fragment callback
            } else {
                onTaskClick(task)
            }
        }
    }

    override fun getItemCount() = tasks.size
}
