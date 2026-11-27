package com.backend.todo_api.controller

import com.backend.todo_api.dto.WorkLogBatchResponseDto
import com.backend.todo_api.dto.WorkLogRequestDto
import com.backend.todo_api.dto.WorkLogResponseDto
import com.backend.todo_api.dto.WorkLogResponseItemDto
import com.backend.todo_api.services.WorkLogService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.security.Principal

@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = ["http://localhost:4200"])
class WorkLogController(
    private val workLogService: WorkLogService
) {

    /** 1. Einen neuen Arbeitszeit-Eintrag (in Minuten) für ein Todo erfassen */
    @PostMapping("/{todoId}/worklogs")
    fun addWorkLog(
        @PathVariable todoId: String,
        principal: Principal,
        @RequestBody request: WorkLogRequestDto
    ): ResponseEntity<WorkLogResponseItemDto> {
        val userId = getUserIdFromPrincipal(principal) // Holt die aktuelle User-ID aus dem Security Context
        val response = workLogService.addWorkLog(todoId, request.userId, request)
        return ResponseEntity.ok(response)
    }

    /** 2. Alle Zeit-Einträge (Historie) für ein Todo laden */
    @GetMapping("/{todoId}/worklogs")
    fun getWorkLogs(
        @PathVariable todoId: String,
        principal: Principal,
        ): ResponseEntity<WorkLogResponseDto> {
        getUserIdFromPrincipal(principal)
        val logs = workLogService.getWorkLogsForTodo(todoId)
        return ResponseEntity.ok(logs)
    }

    @GetMapping("/worklogs/batch")
    fun getWorkLogsBatch(
        @RequestParam todoIds: List<String>,
        principal: Principal
    ): ResponseEntity<WorkLogBatchResponseDto> {
        getUserIdFromPrincipal(principal)
        val result = workLogService.getWorkLogsForTodos(todoIds)
        return ResponseEntity.ok(result)
    }

    /** 4. Alle Team-Work-Logs im angegebenen Zeitraum (Epoch-Millis) laden */
    @GetMapping("/worklogs/team")
    fun getTeamWorkLogs(
        @RequestParam(required = false) from: Long?,
        @RequestParam(required = false) to: Long?,
        principal: Principal
    ): ResponseEntity<WorkLogBatchResponseDto> {
        val currentUserId = getUserIdFromPrincipal(principal)
        val effectiveTo = to ?: System.currentTimeMillis()
        val effectiveFrom = from ?: (effectiveTo - 60L * 24 * 60 * 60 * 1000)

        val logs = workLogService.getTeamWorkLogs(currentUserId, effectiveFrom, effectiveTo)
        return ResponseEntity.ok(logs)
    }
}