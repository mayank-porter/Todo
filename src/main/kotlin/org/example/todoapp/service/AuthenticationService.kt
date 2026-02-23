package org.example.todoapp.service

import org.example.todoapp.dto.LoginRequest
import org.example.todoapp.dto.LoginResponse
import org.example.todoapp.dto.RegisterRequest
import org.example.todoapp.dto.UserResponse
import org.example.todoapp.entity.User
import org.example.todoapp.repository.UserRepository
import org.example.todoapp.security.JwtUtil
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class AuthenticationService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil,
    private val authenticationManager: AuthenticationManager
) {

    fun register(request: RegisterRequest): LoginResponse {
        // Check if email already exists
        if (userRepository.existsByEmail(request.email)) {
            throw IllegalArgumentException("Email already registered: ${request.email}")
        }

        // Create new user
        val user = User(
            username = request.username,
            email = request.email,
            password = passwordEncoder.encode(request.password)
        )

        val savedUser = userRepository.save(user)

        // Generate JWT token
        val token = jwtUtil.generateToken(savedUser.id!!, savedUser.email)

        return LoginResponse(
            token = token,
            user = mapToUserResponse(savedUser)
        )
    }

    fun login(request: LoginRequest): LoginResponse {
        // Authenticate user
        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(
                request.email,
                request.password
            )
        )

        // Find user by email
        val user = userRepository.findByEmail(request.email)
            ?: throw IllegalArgumentException("User not found with email: ${request.email}")

        // Generate JWT token
        val token = jwtUtil.generateToken(user.id!!, user.email)

        return LoginResponse(
            token = token,
            user = mapToUserResponse(user)
        )
    }

    private fun mapToUserResponse(user: User): UserResponse {
        return UserResponse(
            id = user.id!!,
            username = user.username,
            email = user.email,
            createdAt = user.createdAt!!,
            updatedAt = user.updatedAt!!
        )
    }
}
