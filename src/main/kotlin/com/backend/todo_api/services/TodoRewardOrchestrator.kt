package com.backend.todo_api.services

import com.backend.todo_api.data.entity.TodoEntity
import com.backend.todo_api.data.repository.CompanySettingsRepository
import com.backend.todo_api.data.repository.TodoRepository
import com.backend.todo_api.data.repository.UserRepository
import com.backend.todo_api.dto.GamificationResult
import com.backend.todo_api.model.RewardUpdateResult
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TodoRewardOrchestrator(
    private val gamificationService: GamificationService,
    private val streakService: StreakService,
    private val userRepository: UserRepository,
    private val todoRepository: TodoRepository,
    private val companySettingsRepository: CompanySettingsRepository
) {

    @Transactional
    fun processTodoCompletionRewards(
        todo: TodoEntity,
        currentUserId: String,
        isDone: Boolean
    ): RewardUpdateResult {
        // 1. Company-Setting für Umrechnung laden (Standard: 240 Minuten = 4 Stunden = 1 Punkt)
        val minutesPerEffortPoint = companySettingsRepository.findTopByOrderByIdAsc()?.minutesPerEffortPoint ?: 240

        // Geplanter Aufwand in Punkten -> in Minuten umrechnen (Multiplikation!)
        val plannedMinutes = todo.effort * minutesPerEffortPoint

        // 2. Arbeitsanteile über die WorkLogs gruppieren (User-ID -> Summe Minuten)
        val userMinutesMap = mutableMapOf<String, Int>()
        if (todo.workLogs.isNotEmpty()) {
            for (log in todo.workLogs) {
                userMinutesMap[log.userId] = userMinutesMap.getOrDefault(log.userId, 0) + log.timeSpentMinutes
            }
        } else {
            // Fallback für Altdaten ohne Logs
            val fallbackUser = todo.assignedUserId?.takeIf { it.isNotBlank() } ?: todo.userId
            if (fallbackUser.isNotBlank()) {
                val fallbackMinutes = if (todo.usedEffort > 0) todo.usedEffort * minutesPerEffortPoint else plannedMinutes
                userMinutesMap[fallbackUser] = fallbackMinutes
            }
        }

        val totalLoggedMinutes = userMinutesMap.values.sum().coerceAtLeast(1)

        // Aktualisiere das usedEffort des Todos direkt in Minuten (oder als Punkte, je nach DB-Feld)
        // Hier speichern wir die Gesamtminuten oder runden zurück auf Punkte: totalLoggedMinutes / minutesPerEffortPoint
        todo.usedEffort = totalLoggedMinutes / minutesPerEffortPoint

        // 3. STREAKS & XP VERARBEITEN
        if (isDone) {
            if (!todo.streakAlreadyRewarded) {
                // A) Projekt-Streak aktualisieren
                if (!todo.milestoneId.isNullOrBlank()) {
                    streakService.updateProjectStreakInfo(todo.milestoneId, todo.effort)
                }

                // B) Proportionalen Streak-Anteil für jeden Contributor gutschreiben (basierend auf Minuten)
                for ((userId, minutes) in userMinutesMap) {
                    val share = minutes.toDouble() / totalLoggedMinutes.toDouble()
                    val userEffortPart = (todo.usedEffort.toDouble() * share)

                    if (userEffortPart > 0.0) {
                        userRepository.findById(userId).ifPresent { user ->
                            streakService.applyStreakEffortToUser(user, userEffortPart)
                        }
                    }
                }

                todo.streakAlreadyRewarded = true
                todoRepository.save(todo)
            }
        } else {
            // 🔄 WIEDERÖFFNEN AUS DONE: Malus für alle beteiligten Contributors abziehen
            if (todo.streakAlreadyRewarded) {
                for (userId in userMinutesMap.keys) {
                    userRepository.findById(userId).ifPresent { user ->
                        streakService.deductPenaltyEffortFromUser(user)
                    }
                }
            }
        }

        // 4. GAMIFICATION (XP) PROPORTIONAL AN ALLE CONTRIBUTORS VERTEILEN
        var lastGamificationResult: GamificationResult? = null

        for ((userId, minutes) in userMinutesMap) {
            val share = minutes.toDouble() / totalLoggedMinutes.toDouble()

            // Aufteilung der Minuten auf den einzelnen User
            val userPlannedMinutes = (plannedMinutes * share).toInt()
            val userUsedMinutes = minutes

            // Rückrechnung in Punkte für den GamificationService
            val userPlannedEffort = userPlannedMinutes / minutesPerEffortPoint
            val userUsedEffortDouble = userUsedMinutes.toDouble() / minutesPerEffortPoint

            if (userUsedEffortDouble > 0.0) {
                userRepository.findById(userId).ifPresent { _ ->
                    val result = gamificationService.processTodoStatusChange(
                        userId = userId,
                        effort = userPlannedEffort,
                        usedEffort = userUsedEffortDouble,
                        isDone = isDone
                    )
                    if (userId == currentUserId) {
                        lastGamificationResult = result
                    }
                }
            }
        }

        val finalGamificationResult = lastGamificationResult ?: gamificationService.getGamificationState(currentUserId)

        val currentUser = userRepository.findById(currentUserId).orElseThrow {
            IllegalArgumentException("User $currentUserId nicht gefunden.")
        }
        val freshStreakInfo = streakService.getCurrentStreakInfo(currentUser)

        return RewardUpdateResult(
            gamificationResult = finalGamificationResult,
            streakInfo = freshStreakInfo
        )
    }

    @Transactional(readOnly = true)
    fun getCombinedRewardState(userId: String): RewardUpdateResult {
        val gamificationState = gamificationService.getGamificationState(userId)

        val user = userRepository.findById(userId).orElseThrow {
            IllegalArgumentException("User $userId nicht gefunden.")
        }
        val streakInfo = streakService.getCurrentStreakInfo(user)

        return RewardUpdateResult(
            gamificationResult = gamificationState,
            streakInfo = streakInfo
        )
    }
}