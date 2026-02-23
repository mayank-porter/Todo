package org.example.todoapp.controller

import org.example.todoapp.dto.TodoCreateRequest
import org.example.todoapp.dto.TodoResponse
import org.example.todoapp.dto.TodoUpdateRequest
import org.example.todoapp.entity.Priority
import org.example.todoapp.service.TodoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/todos")
class TodoController(
    private val todoService: TodoService
) {

    @PostMapping("/create")
    fun createTodo(
        authentication: Authentication,
        @Valid @RequestBody request: TodoCreateRequest
    ): ResponseEntity<TodoResponse> {
        val userId = getUserIdFromAuth(authentication)
        val newTodo = todoService.createTodo(userId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(newTodo)
    }

    @GetMapping("/{todoId}")
    fun getTodoById(
        authentication: Authentication,
        @PathVariable todoId: Long
    ): ResponseEntity<TodoResponse> {
        val userId = getUserIdFromAuth(authentication)
        val todo = todoService.getTodoById(userId, todoId)
        return ResponseEntity.ok(todo)
    }

    @GetMapping
    fun getAllTodosByUser(
        authentication: Authentication
    ): ResponseEntity<List<TodoResponse>> {
        val userId = getUserIdFromAuth(authentication)
        val todos = todoService.getAllTodosByUser(userId)
        return ResponseEntity.ok(todos)
    }

    @GetMapping("/pending")
    fun getPendingTodos(
        authentication: Authentication
    ): ResponseEntity<List<TodoResponse>> {
        val userId = getUserIdFromAuth(authentication)
        val todos = todoService.getPendingTodosByUser(userId)
        return ResponseEntity.ok(todos)
    }

    @GetMapping("/completed")
    fun getCompletedTodos(
        authentication: Authentication
    ): ResponseEntity<List<TodoResponse>> {
        val userId = getUserIdFromAuth(authentication)
        val todos = todoService.getCompletedTodosByUser(userId)
        return ResponseEntity.ok(todos)
    }

    @GetMapping("/priority/{priority}")
    fun getTodosByPriority(
        authentication: Authentication,
        @PathVariable priority: Priority
    ): ResponseEntity<List<TodoResponse>> {
        val userId = getUserIdFromAuth(authentication)
        val todos = todoService.getTodosByUserAndPriority(userId, priority)
        return ResponseEntity.ok(todos)
    }

    @GetMapping("/search")
    fun searchTodosByTitle(
        authentication: Authentication,
        @RequestParam title: String
    ): ResponseEntity<List<TodoResponse>> {
        val userId = getUserIdFromAuth(authentication)
        val todos = todoService.searchTodosByTitle(userId, title)
        return ResponseEntity.ok(todos)
    }

    @PutMapping("/{todoId}")
    fun updateTodo(
        authentication: Authentication,
        @PathVariable todoId: Long,
        @Valid @RequestBody request: TodoUpdateRequest
    ): ResponseEntity<TodoResponse> {
        val userId = getUserIdFromAuth(authentication)
        val updatedTodo = todoService.updateTodo(userId, todoId, request)
        return ResponseEntity.ok(updatedTodo)
    }

    @PatchMapping("/{todoId}/complete")
    fun markTodoAsComplete(
        authentication: Authentication,
        @PathVariable todoId: Long
    ): ResponseEntity<TodoResponse> {
        val userId = getUserIdFromAuth(authentication)
        val completedTodo = todoService.markTodoAsComplete(userId, todoId)
        return ResponseEntity.ok(completedTodo)
    }

    @DeleteMapping("/{todoId}")
    fun deleteTodo(
        authentication: Authentication,
        @PathVariable todoId: Long
    ): ResponseEntity<Void> {
        val userId = getUserIdFromAuth(authentication)
        todoService.deleteTodo(userId, todoId)
        return ResponseEntity.noContent().build()
    }

    // Helper function to extract userId from authentication
    private fun getUserIdFromAuth(authentication: Authentication): Long {
        return authentication.principal as Long
    }
}
