package org.example.todoapp.dto

import org.example.todoapp.entity.Priority
import org.example.todoapp.entity.TodoStatus
import jakarta.validation.constraints.Size

data class TodoUpdateRequest(

    @field:Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    val title: String? = null,

    @field:Size(max = 1000, message = "Description cannot exceed 1000 characters")
    val description: String? = null,

    val priority: Priority? = null,

    val status: TodoStatus? = null
)

