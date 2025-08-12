package com.example.my_todo_app

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.my_todo_app.auth.SupabaseClient
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private lateinit var rvTasks: RecyclerView
    private lateinit var fabAddTask: FloatingActionButton
    private lateinit var taskAdapter: TaskAdapter
    private val tasks = mutableListOf<Task>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvTasks = view.findViewById(R.id.rvTasks)
        fabAddTask = view.findViewById(R.id.fabAddTask)

        setupRecyclerView()
        checkUserAuthentication()
        loadTasks()

        fabAddTask.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            tasks,
            onDeleteClick = { position ->
                deleteTask(position)
            },
            onCheckedChange = { position, isDone ->
                updateTaskCompletion(position, isDone)
            }
        )

        rvTasks.layoutManager = LinearLayoutManager(requireContext())
        rvTasks.adapter = taskAdapter
    }

    private fun checkUserAuthentication() {
        lifecycleScope.launch {
            try {
                val currentUser = SupabaseClient.client.auth.currentUserOrNull()
                if (currentUser == null) {
                    // User not logged in, redirect to login
                    findNavController().navigate(R.id.action_homeFragment_to_loginFragment)
                }
            } catch (e: Exception) {
                showToast("Authentication error: ${e.message}")
                findNavController().navigate(R.id.action_homeFragment_to_loginFragment)
            }
        }
    }

    private fun loadTasks() {
        lifecycleScope.launch {
            try {
                val currentUser = SupabaseClient.client.auth.currentUserOrNull()
                if (currentUser == null) return@launch

                val response = SupabaseClient.client.from("todos")
                    .select(columns = Columns.list("id", "title", "description", "isDone", "userId", "created_at", "updated_at")) {
                        filter {
                            eq("userId", currentUser.id)
                        }
                    }
                    .decodeList<Task>()

                tasks.clear()
                tasks.addAll(response)
                taskAdapter.notifyDataSetChanged()

            } catch (e: Exception) {
                showToast("Failed to load tasks: ${e.message}")
            }
        }
    }

    private fun showAddTaskDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val etTaskTitle = dialogView.findViewById<TextInputEditText>(R.id.etTaskTitle)
        val etTaskDescription = dialogView.findViewById<TextInputEditText>(R.id.etTaskDescription)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("New Task")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val title = etTaskTitle.text.toString().trim()
                val description = etTaskDescription.text.toString().trim()

                if (title.isNotEmpty()) {
                    addTask(title, description)
                } else {
                    showToast("Task title is required")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addTask(title: String, description: String) {
        lifecycleScope.launch {
            try {
                val currentUser = SupabaseClient.client.auth.currentUserOrNull()
                if (currentUser == null) {
                    showToast("User not authenticated")
                    return@launch
                }

                val newTask = Task(
                    title = title,
                    description = description.ifEmpty { null },
                    isDone = false,
                    userId = currentUser.id
                )
                // Log the task object you are about to insert
                Log.d("AddTask", "Inserting new task: $newTask")

                val insertedTask = SupabaseClient.client.from("todos")
                    .insert(newTask) {
                        select(columns = Columns.list("id", "title", "description", "isDone", "userId", "created_at", "updated_at"))
                    }
                    .decodeSingle<Task>()

                // Log the inserted task response
                Log.d("AddTask", "Inserted task response: $insertedTask")

                tasks.add(0, insertedTask) // Add to beginning of list
                taskAdapter.notifyItemInserted(0)
                rvTasks.scrollToPosition(0)

                showToast("Task added successfully")

            } catch (e: Exception) {
                Log.e("AddTaskError", "Failed to add task", e)  // log full stacktrace
                showToast("Failed to add task: ${e.message}")
            }
        }
    }


    private fun updateTaskCompletion(position: Int, isDone: Boolean) {
        lifecycleScope.launch {
            try {
                val task = tasks[position]
                val taskId = task.id ?: return@launch

                SupabaseClient.client.from("todos")
                    .update({
                        set("isDone", isDone)
                    }) {
                        filter {
                            eq("id", taskId)
                        }
                    }

                tasks[position] = task.copy(isDone = isDone)
                taskAdapter.notifyItemChanged(position)

            } catch (e: Exception) {
                // Revert the checkbox state if update failed
                tasks[position] = tasks[position].copy(isDone = !isDone)
                taskAdapter.notifyItemChanged(position)
                showToast("Failed to update task: ${e.message}")
            }
        }
    }

    private fun deleteTask(position: Int) {
        lifecycleScope.launch {
            try {
                val task = tasks[position]
                val taskId = task.id ?: return@launch

                SupabaseClient.client.from("todos")
                    .delete {
                        filter {
                            eq("id", taskId)
                        }
                    }

                tasks.removeAt(position)
                taskAdapter.notifyItemRemoved(position)
                showToast("Task deleted")

            } catch (e: Exception) {
                showToast("Failed to delete task: ${e.message}")
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }
}