package org.example.todoapp.controller

import jakarta.validation.Valid
import org.example.todoapp.dto.LoginRequest
import org.example.todoapp.dto.LoginResponse
import org.example.todoapp.dto.RegisterRequest
import org.example.todoapp.service.AuthenticationService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authenticationService: AuthenticationService
) {

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<LoginResponse> {
        val response = authenticationService.register(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<LoginResponse> {
        val response = authenticationService.login(request)
        return ResponseEntity.ok(response)
    }
}
