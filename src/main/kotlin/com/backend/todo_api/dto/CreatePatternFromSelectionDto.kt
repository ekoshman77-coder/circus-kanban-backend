package com.backend.todo_api.dto

import com.backend.todo_api.data.entity.SensitivePatternEntity
import com.backend.todo_api.model.enums.PatternTypeEnum

data class CreatePatternFromSelectionDto(
    val selectedText: String,
    val patternType: PatternTypeEnum,
    val reason: String = "SENSITIVE_DATA", // z.B. PASSWORD, PIN, TOKEN
)

data class SensitivePatternDto(
    val id: String, // ggf. Typ an SensitivePatternEntity.id anpassen
    val patternValue: String,
    val patternType: String,
    val reason: String,
) {
    companion object {
        fun fromEntity(entity: SensitivePatternEntity): SensitivePatternDto {
            return SensitivePatternDto(
                id = entity.id,
                patternValue = entity.patternValue,
                patternType = entity.patternType,
                reason = entity.reason,
            )
        }
    }
}