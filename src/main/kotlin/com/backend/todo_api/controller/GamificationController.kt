package com.backend.todo_api.controller

import com.backend.todo_api.dto.GamificationResult
import com.backend.todo_api.dto.SinglePomodoroRequest
import com.backend.todo_api.services.GamificationService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.security.Principal

@RestController
@RequestMapping("/api/gamification")
// Erlaubt deinem Angular-Frontend den Zugriff (Pfade ggf. anpassen)
@CrossOrigin(origins = ["http://localhost:4200"])
class GamificationController(
    private val gamificationService: GamificationService
) {
    /**
     * Endpunkt für eine einzelne, live beendete Fokus-Sitzung (Online-Modus)
     */
    @PostMapping("/session")
    fun recordSingleSession(
        @RequestBody request: SinglePomodoroRequest,
        principal: Principal
    ): ResponseEntity<GamificationResult> {
        // Wir übergeben die Daten an den Service, der die XP berechnet,
        // das User-Konto updatet und prüft, ob es ein Level-Up (inklusive neuem KI-Titel) gab!
        var userId = getUserIdFromPrincipal(principal)
        val result = gamificationService.processCompletedPomodoro(
            userId = userId,
            todoId = request.todoId,
            count = request.count
        )
        return ResponseEntity.ok(result)
    }

    @GetMapping
    fun getGamificationState(principal: Principal): ResponseEntity<GamificationResult> {
        println("bin im TodoStatusController getState")
        val userId = getUserIdFromPrincipal(principal)
        val state = gamificationService.getGamificationState(userId)
        return ResponseEntity.ok(state)
    }


//    /**
//     * Hilfs-Endpunkt, um den aktuellen Stand (z.B. für den Header) abzufragen
//     */
//    @GetMapping("/state")
//    fun getGamificationState(principal: Principal): ResponseEntity<GamificationResult> {
//        val userId = getUserIdFromPrincipal(principal = principal)
//        val result = gamificationService.getGamificationState(userId)
//        return ResponseEntity.ok(result)
//    }
}