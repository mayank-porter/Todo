package org.example.todoapp.repository

import org.example.todoapp.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<User, Long> {

    // Find user by email (for authentication)
    fun findByEmail(email: String): User?

    // Check if email exists (for registration validation)
    fun existsByEmail(email: String): Boolean
}
