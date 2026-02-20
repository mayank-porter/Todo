package org.example.todoapp.repository

import org.example.todoapp.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<User, Long> {

    // Check if username exists
    fun existsByUsername(username: String): Boolean

    // Check if email exists
    fun existsByEmail(email: String): Boolean
}
