package com.backend.todo_api.data.repository

import com.backend.todo_api.data.entity.CompanySettingsEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CompanySettingsRepository : JpaRepository<CompanySettingsEntity, String> {
    fun findTopByOrderByIdAsc(): CompanySettingsEntity?
}