package org.example.todoapp.repository

import org.example.todoapp.entity.Priority
import org.example.todoapp.entity.Todo
import org.example.todoapp.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TodoRepository : JpaRepository<Todo, Long> {

    // Find all todos for a specific user
    fun findByUserOrderByCreatedAtDesc(user: User): List<Todo>

    // Check if duplicate todo exists (same title and description for same user)
    fun existsByUserAndTitleAndDescription(user: User, title: String, description: String?): Boolean
}
