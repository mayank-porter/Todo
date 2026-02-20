package org.example.todoapp.controller

import org.example.todoapp.dto.TodoCreateRequest
import org.example.todoapp.dto.TodoResponse
import org.example.todoapp.dto.TodoUpdateRequest
import org.example.todoapp.entity.Priority
import org.example.todoapp.service.TodoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/users/{userId}/todos")
class TodoController(
    private val todoService: TodoService
) {

    @PostMapping
    fun createTodo(
        @PathVariable userId: Long,
        @Valid @RequestBody request: TodoCreateRequest
    ): ResponseEntity<TodoResponse> {
        val todos = todoService.createTodo(userId, request)
        val newTodo = todos.first() // Newly created todo is first in the list
        return ResponseEntity.status(HttpStatus.CREATED).body(newTodo)
    }

    @GetMapping("/{todoId}")
    fun getTodoById(
        @PathVariable userId: Long,
        @PathVariable todoId: Long
    ): ResponseEntity<TodoResponse> {
        val todo = todoService.getTodoById(userId, todoId)
        return ResponseEntity.ok(todo)
    }

    @GetMapping
    fun getAllTodosByUser(
        @PathVariable userId: Long
    ): ResponseEntity<List<TodoResponse>> {
        val todos = todoService.getAllTodosByUser(userId)
        return ResponseEntity.ok(todos)
    }

    @GetMapping("/pending")
    fun getPendingTodos(
        @PathVariable userId: Long
    ): ResponseEntity<List<TodoResponse>> {
        val todos = todoService.getPendingTodosByUser(userId)
        return ResponseEntity.ok(todos)
    }

    @GetMapping("/completed")
    fun getCompletedTodos(
        @PathVariable userId: Long
    ): ResponseEntity<List<TodoResponse>> {
        val todos = todoService.getCompletedTodosByUser(userId)
        return ResponseEntity.ok(todos)
    }

    @GetMapping("/priority/{priority}")
    fun getTodosByPriority(
        @PathVariable userId: Long,
        @PathVariable priority: Priority
    ): ResponseEntity<List<TodoResponse>> {
        val todos = todoService.getTodosByUserAndPriority(userId, priority)
        return ResponseEntity.ok(todos)
    }

    @GetMapping("/search")
    fun searchTodosByTitle(
        @PathVariable userId: Long,
        @RequestParam title: String
    ): ResponseEntity<List<TodoResponse>> {
        val todos = todoService.searchTodosByTitle(userId, title)
        return ResponseEntity.ok(todos)
    }

    @PutMapping("/{todoId}")
    fun updateTodo(
        @PathVariable userId: Long,
        @PathVariable todoId: Long,
        @Valid @RequestBody request: TodoUpdateRequest
    ): ResponseEntity<TodoResponse> {
        val todos = todoService.updateTodo(userId, todoId, request)
        val updatedTodo = todos.find { it.id == todoId }!!
        return ResponseEntity.ok(updatedTodo)
    }

    @PatchMapping("/{todoId}/complete")
    fun markTodoAsComplete(
        @PathVariable userId: Long,
        @PathVariable todoId: Long
    ): ResponseEntity<TodoResponse> {
        val todos = todoService.markTodoAsComplete(userId, todoId)
        val completedTodo = todos.find { it.id == todoId }!!
        return ResponseEntity.ok(completedTodo)
    }

    @DeleteMapping("/{todoId}")
    fun deleteTodo(
        @PathVariable userId: Long,
        @PathVariable todoId: Long
    ): ResponseEntity<Void> {
        todoService.deleteTodo(userId, todoId)
        return ResponseEntity.noContent().build()
    }
}

