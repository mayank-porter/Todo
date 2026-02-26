package org.example.todoapp.service

import org.example.todoapp.dto.UserCreateRequest
import org.example.todoapp.dto.UserResponse
import org.example.todoapp.dto.UserUpdateRequest
import org.example.todoapp.entity.User
import org.example.todoapp.exception.ResourceNotFoundException
import org.example.todoapp.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.transaction.annotation.Isolation
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {

    fun createUser(request: UserCreateRequest): UserResponse {
        val user = User(
            username = request.username,
            email = request.email,
            password = passwordEncoder.encode(request.password)
        )

        return try {
            val savedUser = userRepository.save(user)
            mapToResponse(savedUser)
        } catch (e: DataIntegrityViolationException) {
            // Database constraint violation - duplicate email
            throw IllegalArgumentException("Email '${request.email}' already exists")
        }
    }

    fun getAllUsers(): List<UserResponse> {
        return userRepository.findAll().map { mapToResponse(it) }
    }

    fun getUserById(id: Long): UserResponse {
        val user = findUserEntityById(id)
        return mapToResponse(user)
    }

    fun updateUser(id: Long, request: UserUpdateRequest): UserResponse {
        val user = findUserEntityById(id)

        // Apply update request using helper
        applyUpdateRequest(user, request)

        return try {
            val updatedUser = userRepository.save(user)
            mapToResponse(updatedUser)
        } catch (e: DataIntegrityViolationException) {
            // Database constraint violation - duplicate email
            throw IllegalArgumentException("Email '${request.email}' already exists")
        }
    }

    fun deleteUser(id: Long) {
        if (!userRepository.existsById(id)) {
            throw ResourceNotFoundException("User not found with id: $id")
        }
        userRepository.deleteById(id)
    }

    internal fun findUserEntityById(id: Long): User {
        return userRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("User not found with id: $id") }
    }

    // ===== HELPER: Apply Update Request to Existing User Entity =====
    private fun applyUpdateRequest(user: User, request: UserUpdateRequest) {
        request.username?.let { user.username = it }
        request.email?.let { user.email = it }
        request.password?.let { user.password = passwordEncoder.encode(it) }
    }

    private fun mapToResponse(user: User): UserResponse {
        return UserResponse(
            id = user.id!!,
            username = user.username,
            email = user.email,
            createdAt = user.createdAt!!,
            updatedAt = user.updatedAt!!
        )
    }
}
