package org.example.todoapp.controller

import org.example.todoapp.dto.UserResponse
import org.example.todoapp.dto.UserUpdateRequest
import org.example.todoapp.service.UserService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/user")
class UserController(
    private val userService: UserService
) {

    // Get current user's profile
    @GetMapping("/me")
    fun getCurrentUser(authentication: Authentication): ResponseEntity<UserResponse> {
        val userId = getUserIdFromAuth(authentication)
        val user = userService.getUserById(userId)
        return ResponseEntity.ok(user)
    }

    // Update current user's profile
    @PutMapping("/me")
    fun updateCurrentUser(
        authentication: Authentication,
        @Valid @RequestBody request: UserUpdateRequest
    ): ResponseEntity<UserResponse> {
        val userId = getUserIdFromAuth(authentication)
        val updatedUser = userService.updateUser(userId, request)
        return ResponseEntity.ok(updatedUser)
    }

    // Delete current user's account
    @DeleteMapping("/me")
    fun deleteCurrentUser(authentication: Authentication): ResponseEntity<Void> {
        val userId = getUserIdFromAuth(authentication)
        userService.deleteUser(userId)
        return ResponseEntity.noContent().build()
    }

    // Helper function to extract userId from authentication
    private fun getUserIdFromAuth(authentication: Authentication): Long {
        return authentication.principal as Long
    }
}
