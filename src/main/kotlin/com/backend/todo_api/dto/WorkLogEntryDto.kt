package com.backend.todo_api.dto

import com.backend.todo_api.model.enums.RoleType

data class WorkLogRequestDto(
    val timeSpentMinutes: Int,
    val roleType: RoleType, // Z.B. "DEVELOPER", "REVIEWER", "TESTER", "PAIR_PROGRAMMER"
    val userId: String
)

data class WorkLogResponseItemDto(
    val id: String,
    val userId: String,
    val timeSpentMinutes: Int,
    val roleType: RoleType,
    val createdAt: Long? // Oder LocalDateTime, je nach Definition in deiner WorkLogEntity
)

data class WorkLogResponseDto(
    val workLogs: List<WorkLogResponseItemDto>,
    val todoId: String
)

data class WorkLogBatchResponseDto(
    val workLogsByTodoId: Map<String, List<WorkLogResponseItemDto>>
)