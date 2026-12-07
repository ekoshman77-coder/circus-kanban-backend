package com.backend.todo_api.dto

import com.backend.todo_api.model.SensitiveMatch

data class CreateTodoDto(
    val task: String = "",
    val description: String? = null,
    val done: Boolean = false,
    val dueDate: Long = 0,
    val completedAt: Long? = null,
    val effort: Int = 0,
    val usedEffort: Int = 0,
    val createdAt: Long = 0,
    var userId: String = "",
    val category: String = "Allgemein",
    val milestoneId: String? = null,
    val assignedUserId: String? = null,
    val isStarted: Boolean = false,
    val teamStatus: String = "BACKLOG",
)

data class TodoDto(
    val id: String = "",

    // 🎯 JETZT MIT STANDARDWERTEN:
    val task: String = "",
    val description: String? = null,
    val done: Boolean = false,
    val dueDate: Long = 0,
    val completedAt: Long? = null,
    val effort: Int = 0,
    val usedEffort: Int = 0,
    val createdAt: Long = 0,
    val userId: String = "",
    val category: String = "Allgemein",
    val milestoneId: String? = null,
    val assignedUserId: String? = null,
    val isStarted: Boolean = false,
    val effortChangesCount: Int? = 0,
    val teamStatus: String = "BACKLOG",
    // 🎯 NEU: Sensitivitäts-Felder fürs Frontend
    val isSensitive: Boolean = false,
    val sensitiveMatches: List<SensitiveMatch>? = emptyList()
)