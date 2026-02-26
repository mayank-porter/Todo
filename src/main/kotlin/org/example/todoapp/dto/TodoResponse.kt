package org.example.todoapp.dto

import org.example.todoapp.entity.Priority
import org.example.todoapp.entity.TodoStatus
import java.time.LocalDateTime

data class TodoResponse(
    val id: Long,
    val title: String,
    val description: String?,
    val status: TodoStatus,
    val priority: Priority,
    val userId: Long,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
