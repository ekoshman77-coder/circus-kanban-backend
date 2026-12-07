package com.backend.todo_api.dto

/**
 * Allgemeines Feedback für ein einzelnes Todo.
 * @param todoId Die ID des Todos.
 * @param reason Der Grund für die Entscheidung (z. B. "too_heavy", "too_long" bei Rejection
 *               oder "motivation", "deadline", "energy" bei Acceptance).
 */
enum class FeedbackDecision {
    ACCEPT,
    REJECT
}

data class PlannerFeedbackRequest(
    val roundId: String,
    val todoId: String,
    val decision: FeedbackDecision,
    val reason: String? = null
)