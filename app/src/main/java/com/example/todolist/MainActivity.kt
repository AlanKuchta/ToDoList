package com.example.todolist

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity(), TaskDialog.OnTaskDialogListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var taskAdapter: TaskAdapter
    private val tasks = mutableListOf<Task>()
    private var taskIdCounter = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        addSampleTasks()

        taskAdapter = TaskAdapter(
            onItemClick = { task ->
                showEditTaskDialog(task)
            },
            onDeleteClick = { task ->
                deleteTask(task)
            },
            onCheckboxClick = { task, isChecked ->
                updateTaskCompletion(task, isChecked)
            }
        )

        binding.recyclerView.apply {
            adapter = taskAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }

        binding.fab.setOnClickListener {
            showAddTaskDialog()
        }

        loadTasks()
    }

    private fun addSampleTasks() {
        if (tasks.isEmpty()) {
            tasks.addAll(listOf(
                Task(id = taskIdCounter++, title = "Kupić mleko", description = "Z marketu"),
                Task(id = taskIdCounter++, title = "Zrobić pranie", description = "Bielizna i ręczniki"),
                Task(id = taskIdCounter++, title = "Nauczyć się Kotlina", isCompleted = true)
            ))
        }
    }

    private fun loadTasks() {
        taskAdapter.setTasks(tasks)
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (tasks.isEmpty()) {
            binding.emptyState.visibility = android.view.View.VISIBLE
            binding.recyclerView.visibility = android.view.View.GONE
        } else {
            binding.emptyState.visibility = android.view.View.GONE
            binding.recyclerView.visibility = android.view.View.VISIBLE
        }
    }

    private fun showAddTaskDialog() {
        val dialog = TaskDialog.newInstance()
        dialog.setOnTaskDialogListener(this)
        dialog.show(supportFragmentManager, "TaskDialog")
    }

    private fun showEditTaskDialog(task: Task) {
        val dialog = TaskDialog.newInstance(task)
        dialog.setOnTaskDialogListener(this)
        dialog.show(supportFragmentManager, "TaskDialog")
    }

    override fun onTaskSaved(task: Task) {
        if (task.id == 0) {
            // Nowe zadanie
            addTask(task.copy(id = taskIdCounter++))
        } else {
            // Edytuj istniejące
            updateTask(task)
        }
    }

    private fun addTask(task: Task) {
        tasks.add(task)
        loadTasks()
        Snackbar.make(binding.root, "Zadanie dodane", Snackbar.LENGTH_SHORT).show()
    }

    private fun updateTask(updatedTask: Task) {
        val index = tasks.indexOfFirst { it.id == updatedTask.id }
        if (index != -1) {
            tasks[index] = updatedTask
            loadTasks()
            Snackbar.make(binding.root, "Zadanie zaktualizowane", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun updateTaskCompletion(task: Task, isCompleted: Boolean) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index != -1) {
            tasks[index] = task.copy(isCompleted = isCompleted)
        }
    }

    private fun deleteTask(task: Task) {
        tasks.removeAll { it.id == task.id }
        loadTasks()

        Snackbar.make(binding.root, "Zadanie usunięte", Snackbar.LENGTH_LONG)
            .setAction("Cofnij") {
                tasks.add(task)
                loadTasks()
            }
            .show()
    }
}