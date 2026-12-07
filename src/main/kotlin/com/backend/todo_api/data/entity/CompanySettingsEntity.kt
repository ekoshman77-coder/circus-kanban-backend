package com.backend.todo_api.data.entity

import jakarta.persistence.*

@Entity
@Table(name = "company_settings")
class CompanySettingsEntity(
    @Id
    var id: String = "DEFAULT_COMPANY_SETTINGS",

    @Column(name = "minutes_per_effort_point", nullable = false)
    var minutesPerEffortPoint: Int = 240 // Standard: 4 Stunden = 240 Minuten
)