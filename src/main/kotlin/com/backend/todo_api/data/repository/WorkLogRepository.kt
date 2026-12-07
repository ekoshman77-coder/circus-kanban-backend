package com.backend.todo_api.data.repository

import com.backend.todo_api.data.entity.WorkLogEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface WorkLogRepository : JpaRepository<WorkLogEntity, String> {
    fun findByTodoId(todoId: String): List<WorkLogEntity>
    fun findAllByTodoIdIn(todoIds: List<String>): List<WorkLogEntity>
}