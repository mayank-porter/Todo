package org.example.todoapp.entity

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.*
import org.hibernate.annotations.Cache
import org.hibernate.annotations.CacheConcurrencyStrategy
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

@Entity
@Table(
    name = "todos",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["user_id", "title"])
    ]
)
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE, region = "org.example.todoapp.entity.Todo")
data class Todo(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, length = 200)
    var title: String,

    @Column(length = 1000)
    var description: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var status: TodoStatus = TodoStatus.PENDING,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var priority: Priority = Priority.MEDIUM,

    @Column(name = "user_id", nullable = false)
    var userId: Long,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime? = null,

    @UpdateTimestamp
    @Column(nullable = false)
    var updatedAt: LocalDateTime? = null
)

enum class Priority {
    LOW,
    MEDIUM,
    HIGH
}

enum class TodoStatus {
    PENDING,
    COMPLETED
}
