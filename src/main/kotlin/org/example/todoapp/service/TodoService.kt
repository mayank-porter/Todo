package org.example.todoapp.service

import org.example.todoapp.dto.TodoCreateRequest
import org.example.todoapp.dto.TodoResponse
import org.example.todoapp.dto.TodoUpdateRequest
import org.example.todoapp.entity.Priority
import org.example.todoapp.entity.Todo
import org.example.todoapp.entity.TodoStatus
import org.example.todoapp.exception.ResourceNotFoundException
import org.example.todoapp.repository.TodoRepository
import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.Cacheable
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Isolation
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
class TodoService(
    private val todoRepository: TodoRepository,
    private val userService: UserService
) {
    // ===== READ: Get All Todos (CACHED - Main Cache) =====
    @Cacheable(value = ["userTodos"], key = "#userId")
    fun getAllTodosByUser(userId: Long): List<TodoResponse> {
        // Verify user exists
        userService.findUserEntityById(userId)
        return todoRepository.findByUserIdOrderByCreatedAtDesc(userId)
            .map { mapToResponse(it) }
    }

    // ===== READ: Get Pending Todos (Database-level Filter) =====
    fun getPendingTodosByUser(userId: Long): List<TodoResponse> {
        // Verify user exists
        userService.findUserEntityById(userId)
        return todoRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, TodoStatus.PENDING)
            .map { mapToResponse(it) }
    }

    // ===== READ: Get Completed Todos (Database-level Filter) =====
    fun getCompletedTodosByUser(userId: Long): List<TodoResponse> {
        // Verify user exists
        userService.findUserEntityById(userId)
        return todoRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, TodoStatus.COMPLETED)
            .map { mapToResponse(it) }
    }

    // ===== READ: Get Todos by Priority (Database-level Filter) =====
    fun getTodosByUserAndPriority(userId: Long, priority: Priority): List<TodoResponse> {
        // Verify user exists
        userService.findUserEntityById(userId)
        return todoRepository.findByUserIdAndPriorityOrderByCreatedAtDesc(userId, priority)
            .map { mapToResponse(it) }
    }

    // ===== READ: Search Todos by Title (Database-level Search) =====
    fun searchTodosByTitle(userId: Long, title: String): List<TodoResponse> {
        // Verify user exists
        userService.findUserEntityById(userId)
        return todoRepository.findByUserIdAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(userId, title)
            .map { mapToResponse(it) }
    }

    fun getTodoById(userId: Long, todoId: Long): TodoResponse {
        // Verify user exists
        userService.findUserEntityById(userId)

        // Fetch todo by ID (uses L2 cache!)
        val todo = todoRepository.findById(todoId)
            .orElseThrow { ResourceNotFoundException("Todo not found with id: $todoId") }

        // Verify todo belongs to the authenticated user
        if (todo.userId != userId) {
            throw ResourceNotFoundException("Todo not found with id: $todoId for user: $userId")
        }

        return mapToResponse(todo)
    }

    @CacheEvict(value = ["userTodos"], key = "#userId", beforeInvocation = false)
    fun createTodo(userId: Long, request: TodoCreateRequest): TodoResponse {
        // Verify user exists
        userService.findUserEntityById(userId)

        // Create and save new todo using mapper
        val todo = mapRequestToEntity(request, userId)

        return try {
            val savedTodo = todoRepository.save(todo)
            mapToResponse(savedTodo)
        } catch (e: DataIntegrityViolationException) {
            // Database constraint violation - duplicate title for this user
            throw IllegalArgumentException("A todo with the title '${request.title}' already exists for this user")
        }
    }

    @CacheEvict(value = ["userTodos"], key = "#userId", beforeInvocation = false)
    fun updateTodo(userId: Long, todoId: Long, request: TodoUpdateRequest): TodoResponse {
        // Verify user exists
        userService.findUserEntityById(userId)

        // Fetch todo by ID (uses L2 cache!)
        val todo = todoRepository.findById(todoId)
            .orElseThrow { ResourceNotFoundException("Todo not found with id: $todoId") }

        // Verify todo belongs to the authenticated user
        if (todo.userId != userId) {
            throw ResourceNotFoundException("Todo not found with id: $todoId for user: $userId")
        }

        // Apply update request using mapper
        applyUpdateRequest(todo, request)

        val updatedTodo = todoRepository.save(todo)

        return mapToResponse(updatedTodo)
    }

    @CacheEvict(value = ["userTodos"], key = "#userId", beforeInvocation = false)
    fun markTodoAsComplete(userId: Long, todoId: Long): TodoResponse {
        // Verify user exists
        userService.findUserEntityById(userId)

        // Fetch todo by ID (uses L2 cache!)
        val todo = todoRepository.findById(todoId)
            .orElseThrow { ResourceNotFoundException("Todo not found with id: $todoId") }

        // Verify todo belongs to the authenticated user
        if (todo.userId != userId) {
            throw ResourceNotFoundException("Todo not found with id: $todoId for user: $userId")
        }

        // Check if already completed
        if (todo.status == TodoStatus.COMPLETED) {
            throw IllegalStateException("This todo is already completed")
        }

        todo.status = TodoStatus.COMPLETED
        val updatedTodo = todoRepository.save(todo)

        return mapToResponse(updatedTodo)
    }

    @CacheEvict(value = ["userTodos"], key = "#userId", beforeInvocation = false)
    fun deleteTodo(userId: Long, todoId: Long) {
        // Verify user exists
        userService.findUserEntityById(userId)

        // Fetch todo by ID (uses L2 cache!)
        val todo = todoRepository.findById(todoId)
            .orElseThrow { ResourceNotFoundException("Todo not found with id: $todoId") }

        // Verify todo belongs to the authenticated user
        if (todo.userId != userId) {
            throw ResourceNotFoundException("Todo not found with id: $todoId for user: $userId")
        }

        todoRepository.delete(todo)
    }

    // ===== HELPER: Map Create Request to Entity =====
    private fun mapRequestToEntity(request: TodoCreateRequest, userId: Long): Todo {
        return Todo(
            title = request.title,
            description = request.description,
            status = request.status,
            priority = request.priority,
            userId = userId
        )
    }

    // ===== HELPER: Apply Update Request to Existing Entity =====
    private fun applyUpdateRequest(todo: Todo, request: TodoUpdateRequest) {
        request.title?.let { todo.title = it }
        request.description?.let { todo.description = it }
        request.priority?.let { todo.priority = it }
        request.status?.let { todo.status = it }
    }

    // ===== HELPER: Map Entity to Response DTO =====
    private fun mapToResponse(todo: Todo): TodoResponse {
        return TodoResponse(
            id = todo.id!!,
            title = todo.title,
            description = todo.description,
            status = todo.status,
            priority = todo.priority,
            userId = todo.userId,
            createdAt = todo.createdAt!!,
            updatedAt = todo.updatedAt!!
        )
    }
}
