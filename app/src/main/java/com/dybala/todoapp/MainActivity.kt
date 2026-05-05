package com.dybala.todoapp

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.dybala.todoapp.databinding.ActivityMainBinding
import com.dybala.todoapp.databinding.DialogAddTaskBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TaskAdapter
    private lateinit var storage: FileStorageHelper
    private val tasks = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load saved tasks from file
        storage = FileStorageHelper(this)
        tasks.addAll(storage.loadTasks())

        // Set up RecyclerView
        adapter = TaskAdapter(
            tasks,
            onToggle = { pos ->
                tasks[pos] = tasks[pos].copy(isDone = !tasks[pos].isDone)
                adapter.notifyItemChanged(pos)
                storage.saveTasks(tasks)
            },
            onDelete = { pos ->
                tasks.removeAt(pos)
                adapter.notifyItemRemoved(pos)
                storage.saveTasks(tasks)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        // FAB opens the add-task dialog
        binding.fabAdd.setOnClickListener { showAddTaskDialog() }
    }

    private fun showAddTaskDialog() {
        val dialogBinding = DialogAddTaskBinding.inflate(layoutInflater)

        AlertDialog.Builder(this)
            .setTitle("Add New Task")
            .setView(dialogBinding.root)
            .setPositiveButton("Add") { _, _ ->
                val title = dialogBinding.etTitle.text.toString().trim()
                if (title.isNotEmpty()) {
                    val newTask = Task(
                        title = title,
                        description = dialogBinding.etDescription.text.toString().trim()
                    )
                    tasks.add(newTask)
                    adapter.notifyItemInserted(tasks.size - 1)
                    binding.recyclerView.smoothScrollToPosition(tasks.size - 1)
                    storage.saveTasks(tasks)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}