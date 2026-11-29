package com.backend.todo_api.data.entity

import com.backend.todo_api.model.enums.RoleType
import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "work_log_entries")
class WorkLogEntity(
    @Id
    var id: String = UUID.randomUUID().toString(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "todo_id", nullable = false)
    var todo: TodoEntity = TodoEntity(),

    @Column(name = "user_id", nullable = false)
    var userId: String = "",

    @Column(name = "time_spent_minutes", nullable = false)
    var timeSpentMinutes: Int = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    var role: RoleEntity = RoleEntity(),

    @Column(name = "created_at", nullable = false)
    var createdAt: Long = System.currentTimeMillis()
)