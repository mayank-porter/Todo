package org.example.todoapp.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class UserUpdateRequest(

    @field:Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    val username: String? = null,

    @field:Email(message = "Email should be valid")
    val email: String? = null,

    @field:Size(min = 8, message = "Password must be at least 8 characters")
    @field:Pattern(
        regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&]).{8,}$",
        message = "Password must contain at least one uppercase letter, one digit, and one special character (@\$!%*?&)"
    )
    val password: String? = null
)
