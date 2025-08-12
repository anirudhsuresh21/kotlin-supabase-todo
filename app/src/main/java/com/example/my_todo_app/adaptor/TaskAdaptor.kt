package com.example.my_todo_app

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val onDeleteClick: (Int) -> Unit,
    private val onCheckedChange: (Int, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbTaskDone: CheckBox = itemView.findViewById(R.id.cbTaskDone)
        val tvTaskTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val tvTaskDescription: TextView = itemView.findViewById(R.id.tvTaskDescription)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.tvTaskTitle.text = task.title

        // Handle description - hide if empty
        if (task.description.isNullOrEmpty()) {
            holder.tvTaskDescription.visibility = View.GONE
        } else {
            holder.tvTaskDescription.visibility = View.VISIBLE
            holder.tvTaskDescription.text = task.description
        }

        // Set checkbox state
        holder.cbTaskDone.setOnCheckedChangeListener(null) // Clear previous listener
        holder.cbTaskDone.isChecked = task.isDone

        // Apply visual changes based on completion status
        updateTaskAppearance(holder, task.isDone)

        // Set checkbox listener
        holder.cbTaskDone.setOnCheckedChangeListener { _, isChecked ->
            onCheckedChange(position, isChecked)
            updateTaskAppearance(holder, isChecked)
        }

        // Delete button
        holder.btnDelete.setOnClickListener {
            onDeleteClick(position)
        }
    }

    private fun updateTaskAppearance(holder: TaskViewHolder, isDone: Boolean) {
        if (isDone) {
            // Strike through text and make it gray
            holder.tvTaskTitle.paintFlags = holder.tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvTaskDescription.paintFlags = holder.tvTaskDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            val grayColor = ContextCompat.getColor(holder.itemView.context, android.R.color.darker_gray)
            holder.tvTaskTitle.setTextColor(grayColor)
            holder.tvTaskDescription.setTextColor(grayColor)
        } else {
            // Remove strike through and restore normal color
            holder.tvTaskTitle.paintFlags = holder.tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvTaskDescription.paintFlags = holder.tvTaskDescription.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

            val normalColor = ContextCompat.getColor(holder.itemView.context, android.R.color.black)
            holder.tvTaskTitle.setTextColor(normalColor)

            val descriptionColor = ContextCompat.getColor(holder.itemView.context, android.R.color.darker_gray)
            holder.tvTaskDescription.setTextColor(descriptionColor)
        }
    }

    override fun getItemCount(): Int = tasks.size
}
