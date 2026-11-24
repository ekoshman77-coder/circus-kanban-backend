package com.backend.todo_api.data.entity

import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "todos")
class TodoEntity(
    @Id
    var id: String = UUID.randomUUID().toString(),

    var task: String = "",
    var description: String? = null,
    var done: Boolean = false,
    var dueDate: Long = 0,
    var completedAt: Long? = null,
    var effort: Int = 0,

    @Column(name = "used_effort", nullable = false)
    var usedEffort: Int = 0,

    var createdAt: Long = 0,

    @Column(name = "user_id", nullable = false)
    var userId: String = "",

    @Column(name = "category", nullable = false)
    var category: String = "Allgemein",

    @Column(name = "effort_changes_count", nullable = false)
    var effortChangesCount: Int = 0,
    var milestoneId: String? = "",
    var assignedUserId: String? = "",
    var isStarted: Boolean = false,

    @Column(name = "focus_type", nullable = false)
    var focusType: String = "LOW_FOCUS",

    @Column(name = "team_status", nullable = false)
    var teamStatus: String = "BACKLOG",

    @Column(name = "is_archived", nullable = false)
    var isArchived: Boolean = false,

    @Column(name = "cooldown_turns", nullable = false)
    var cooldownTurns: Int = 0,

    @Column(name = "snoozed_until", nullable = false)
    var snoozedUntil: Long = 0L,

    @Column(name = "streak_already_rewarded")
    var streakAlreadyRewarded: Boolean = false,

    @Column(name = "is_sensitive", nullable = false)
    var isSensitive: Boolean = false,

    @Column(name = "sensitive_matches_json", columnDefinition = "TEXT")
    var sensitiveMatchesJson: String? = null,

    // 🎯 DIE NEUE MULTI-CONTRIBUTOR ZEITERFASSUNG (Standardmäßig LAZY)
    @OneToMany(cascade = [CascadeType.ALL], orphanRemoval = true)
    @JoinColumn(name = "todo_id") // Verknüpft über die todo_id in der work_log_entries Tabelle
    val workLogs: MutableList<WorkLogEntity> = mutableListOf()
)