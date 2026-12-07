package com.backend.todo_api.controller

import com.backend.todo_api.dto.CreatePatternFromSelectionDto
import com.backend.todo_api.dto.PredictReasonRequestDto
import com.backend.todo_api.dto.SanitizationFeedbackDto
import com.backend.todo_api.dto.SensitivePatternDto
import com.backend.todo_api.dto.TodoDto
import com.backend.todo_api.services.sanitization.SanitizationService
import com.backend.todo_api.services.TodoService
import com.backend.todo_api.services.sanitization.SanitizationOrchestrator
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.security.Principal

@RestController
@CrossOrigin(origins = ["http://localhost:4200"])
@RequestMapping("/api/sanitize")
class SanitizationController(
    val todoService: TodoService,
    val sanitizationOrchestrator: SanitizationOrchestrator,
    val sanitizationService: SanitizationService
) {

    @PostMapping("/apply")
    fun applySanitization(
        @RequestBody feedbackDto: SanitizationFeedbackDto,
        principal: Principal
    ): ResponseEntity<TodoDto> {
        val userId = getUserIdFromPrincipal(principal)
        val updatedTodo = todoService.applySanitizationToTodo(userId, feedbackDto)
        return ResponseEntity.ok(updatedTodo)
    }

    // 🚀 NEUER ENDPUNKT: Pattern aus Textauswahl erstellen & rückwirkend scannen
    @PostMapping("/pattern-from-selection")
    fun createPatternFromSelection(
        @RequestBody dto: CreatePatternFromSelectionDto,
        principal: Principal
    ): ResponseEntity<Void> {
        // Hier könntest du optional noch einen Admin-Check einbauen,
        // falls dein Security-Kontext das erfordert (z.B. über permissionService)
        val userId = getUserIdFromPrincipal(principal)
        sanitizationOrchestrator.createPatternFromSelectionAndRescan(userId, dto)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/patterns")
    fun getPatterns(principal: Principal): ResponseEntity<List<SensitivePatternDto>> {
        val userId = getUserIdFromPrincipal(principal)
        return ResponseEntity.ok(sanitizationOrchestrator.getAllPatterns(userId))
    }

    @DeleteMapping("/patterns/{id}")
    fun deletePattern(
        @PathVariable id: String, // Typ ggf. anpassen
        principal: Principal
    ): ResponseEntity<Void> {
        val userId = getUserIdFromPrincipal(principal)
        sanitizationOrchestrator.deletePatternAndRescan(userId, id)
        return ResponseEntity.noContent().build()
    }
}