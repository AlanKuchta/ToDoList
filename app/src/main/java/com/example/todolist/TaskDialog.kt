package com.example.todolist  // MUSI BYĆ TEN SAM PAKIET!

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.EditText
import androidx.fragment.app.DialogFragment
import com.example.todolist.databinding.DialogTaskBinding

class TaskDialog : DialogFragment() {

    interface OnTaskDialogListener {
        fun onTaskSaved(task: Task)
    }

    private var task: Task? = null
    private var listener: OnTaskDialogListener? = null

    companion object {
        private const val ARG_TASK = "task"

        fun newInstance(task: Task? = null): TaskDialog {
            val args = Bundle().apply {
                if (task != null) {
                    putSerializable(ARG_TASK, task)
                }
            }
            return TaskDialog().apply {
                arguments = args
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        task = arguments?.getSerializable(ARG_TASK) as? Task
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogTaskBinding.inflate(layoutInflater)

        val titleEditText = binding.titleEditText
        val descriptionEditText = binding.descriptionEditText

        task?.let {
            titleEditText.setText(it.title)
            descriptionEditText.setText(it.description)
        }

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setTitle(if (task == null) "Dodaj zadanie" else "Edytuj zadanie")
            .setPositiveButton("Zapisz") { _, _ ->
                val title = titleEditText.text.toString().trim()
                val description = descriptionEditText.text.toString().trim()

                if (title.isNotEmpty()) {
                    val currentTask = task?.copy(
                        title = title,
                        description = description
                    ) ?: Task(
                        title = title,
                        description = description
                    )

                    listener?.onTaskSaved(currentTask)
                }
            }
            .setNegativeButton("Anuluj") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
    }

    fun setOnTaskDialogListener(listener: OnTaskDialogListener) {
        this.listener = listener
    }
}