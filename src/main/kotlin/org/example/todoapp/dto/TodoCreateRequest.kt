package org.example.todoapp.dto

import org.example.todoapp.entity.Priority
import org.example.todoapp.entity.TodoStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class TodoCreateRequest(

    @field:NotBlank(message = "Title is required")
    @field:Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    val title: String,

    @field:Size(max = 1000, message = "Description cannot exceed 1000 characters")
    val description: String? = null,

    val priority: Priority = Priority.MEDIUM,

    val status: TodoStatus = TodoStatus.PENDING
)

