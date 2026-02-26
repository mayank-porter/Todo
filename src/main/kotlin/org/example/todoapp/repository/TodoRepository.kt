package org.example.todoapp.repository

import org.example.todoapp.entity.Priority
import org.example.todoapp.entity.Todo
import org.example.todoapp.entity.TodoStatus
import org.example.todoapp.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TodoRepository : JpaRepository<Todo, Long> {

    // Find all todos for a specific user
    fun findByUserIdOrderByCreatedAtDesc(userId: Long): List<Todo>

    // Find a specific todo by ID and userId (database-level filtering)
    fun findByIdAndUserId(id: Long, userId: Long): Todo?

    // Find todos by status for a specific user (database-level filtering)
    fun findByUserIdAndStatusOrderByCreatedAtDesc(userId: Long, status: TodoStatus): List<Todo>

    // Find todos by user and priority (database-level filtering)
    fun findByUserIdAndPriorityOrderByCreatedAtDesc(userId: Long, priority: Priority): List<Todo>

    // Search todos by user and title containing (database-level filtering)
    fun findByUserIdAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(userId: Long, title: String): List<Todo>
}
