package org.example.todoapp.service

import org.example.todoapp.dto.TodoCreateRequest
import org.example.todoapp.dto.TodoResponse
import org.example.todoapp.dto.TodoUpdateRequest
import org.example.todoapp.entity.Priority
import org.example.todoapp.entity.Todo
import org.example.todoapp.exception.ResourceNotFoundException
import org.example.todoapp.repository.TodoRepository
import org.springframework.cache.annotation.CachePut
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class TodoService(
    private val todoRepository: TodoRepository,
    private val userService: UserService
) {
    // ===== READ: Get All Todos (CACHED - Main Cache) =====
    @Cacheable(value = ["userTodos"], key = "#userId")
    fun getAllTodosByUser(userId: Long): List<TodoResponse> {
        val user = userService.findUserEntityById(userId)
        return todoRepository.findByUserOrderByCreatedAtDesc(user)
            .map { mapToResponse(it) }
    }

    // ===== READ: Get Pending Todos (In-Memory Filter) =====
    fun getPendingTodosByUser(userId: Long): List<TodoResponse> {
        return getAllTodosByUser(userId).filter { !it.completed }
    }

    // ===== READ: Get Completed Todos (In-Memory Filter) =====
    fun getCompletedTodosByUser(userId: Long): List<TodoResponse> {
        return getAllTodosByUser(userId).filter { it.completed }
    }

    // ===== READ: Get Todos by Priority (In-Memory Filter) =====
    fun getTodosByUserAndPriority(userId: Long, priority: Priority): List<TodoResponse> {
        return getAllTodosByUser(userId).filter { it.priority == priority }
    }

    // ===== READ: Search Todos by Title (In-Memory Search) =====
    fun searchTodosByTitle(userId: Long, title: String): List<TodoResponse> {
        return getAllTodosByUser(userId).filter {
            it.title.contains(title, ignoreCase = true)
        }
    }

    fun getTodoById(userId: Long, todoId: Long): TodoResponse {
        val user = userService.findUserEntityById(userId)
        val todo = todoRepository.findById(todoId)
            .orElseThrow { ResourceNotFoundException("Todo not found with id: $todoId") }

        // Verify todo belongs to user
        if (todo.user?.id != user.id) {
            throw IllegalAccessException("Todo does not belong to this user")
        }

        return mapToResponse(todo)
    }

    @CachePut(value = ["userTodos"], key = "#userId")
    fun createTodo(userId: Long, request: TodoCreateRequest): List<TodoResponse> {
        val user = userService.findUserEntityById(userId)

        // Check for duplicate todo
        val duplicateExists = todoRepository.existsByUserAndTitleAndDescription(
            user = user,
            title = request.title,
            description = request.description
        )

        if (duplicateExists) {
            throw IllegalArgumentException("A todo with the same title and description already exists")
        }

        // Create and save new todo
        val todo = Todo(
            title = request.title,
            description = request.description,
            completed = request.completed,
            priority = request.priority,
            user = user
        )
        val savedTodo = todoRepository.save(todo)

        // Get current todos from db (spring aop limitation)
        val currentTodos = try {
            getAllTodosByUser(userId)
        } catch (e: Exception) {
            emptyList()
        }

        // This updated list automatically goes to cache via @CachePut
        return listOf(mapToResponse(savedTodo)) + currentTodos
    }

    @CachePut(value = ["userTodos"], key = "#userId")
    fun updateTodo(userId: Long, todoId: Long, request: TodoUpdateRequest): List<TodoResponse> {
        val user = userService.findUserEntityById(userId)
        val todo = todoRepository.findById(todoId)
            .orElseThrow { ResourceNotFoundException("Todo not found with id: $todoId") }

        // Verify todo belongs to user
        if (todo.user?.id != user.id) {
            throw IllegalAccessException("Todo does not belong to this user")
        }

        // Update fields
        request.title?.let { todo.title = it }
        request.description?.let { todo.description = it }
        request.priority?.let { todo.priority = it }
        request.completed?.let { todo.completed = it }

        val updatedTodo = todoRepository.save(todo)

        // Get current todos from db(spring aop limitation)
        val currentTodos = try {
            getAllTodosByUser(userId)
        } catch (e: Exception) {
            emptyList()
        }

        // This updated list automatically goes to cache via @CachePut
        return currentTodos.map {
            if (it.id == todoId) mapToResponse(updatedTodo) else it
        }
    }

    @CachePut(value = ["userTodos"], key = "#userId")
    fun markTodoAsComplete(userId: Long, todoId: Long): List<TodoResponse> {
        val user = userService.findUserEntityById(userId)
        val todo = todoRepository.findById(todoId)
            .orElseThrow { ResourceNotFoundException("Todo not found with id: $todoId") }

        // Verify todo belongs to user
        if (todo.user?.id != user.id) {
            throw IllegalAccessException("Todo does not belong to this user")
        }

        // Check if already completed
        if (todo.completed) {
            throw IllegalStateException("This todo is already completed")
        }

        todo.completed = true
        val updatedTodo = todoRepository.save(todo)

        // Get current todos from db(spring aop limitation)
        val currentTodos = try {
            getAllTodosByUser(userId)
        } catch (e: Exception) {
            emptyList()
        }

        // This updated list automatically goes to cache via @CachePut
        return currentTodos.map {
            if (it.id == todoId) mapToResponse(updatedTodo) else it
        }
    }

    @CachePut(value = ["userTodos"], key = "#userId")
    fun deleteTodo(userId: Long, todoId: Long): List<TodoResponse> {
        val user = userService.findUserEntityById(userId)
        val todo = todoRepository.findById(todoId)
            .orElseThrow { ResourceNotFoundException("Todo not found with id: $todoId") }

        // Verify todo belongs to user
        if (todo.user?.id != user.id) {
            throw IllegalAccessException("Todo does not belong to this user")
        }

        todoRepository.delete(todo)

        // Get current todos from db(spring aop limitation)
        val currentTodos = try {
            getAllTodosByUser(userId)
        } catch (e: Exception) {
            emptyList()
        }
        // This updated list automatically goes to cache via @CachePut
        return currentTodos.filter { it.id != todoId }
    }

    // ===== HELPER: Map Entity to Response DTO =====
    private fun mapToResponse(todo: Todo): TodoResponse {
        return TodoResponse(
            id = todo.id!!,
            title = todo.title,
            description = todo.description,
            priority = todo.priority,
            completed = todo.completed,
            userId = todo.user?.id!!,
            createdAt = todo.createdAt!!,
            updatedAt = todo.updatedAt!!
        )
    }
}
