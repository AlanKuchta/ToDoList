package com.example.todolist

import java.io.Serializable

data class Task(
    val id: Int = 0,
    var title: String = "",
    var description: String = "",
    var isCompleted: Boolean = false
) : Serializable {
    fun copyWithNewId(newId: Int): Task {
        return Task(
            id = newId,
            title = this.title,
            description = this.description,
            isCompleted = this.isCompleted
        )
    }

    fun toggleCompletion(): Task {
        return this.copy(isCompleted = !this.isCompleted)
    }

    fun isEmpty(): Boolean {
        return title.isBlank() && description.isBlank()
    }

    fun hasTitle(): Boolean {
        return title.isNotBlank()
    }
}