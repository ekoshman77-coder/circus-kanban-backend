package com.backend.todo_api.dto

data class AdminTodosResponseDto(
    val active: List<TodoDto> = emptyList(),
    val deleted: List<TodoDto> = emptyList()
)