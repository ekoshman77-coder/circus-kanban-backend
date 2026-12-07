package com.backend.todo_api.services

import com.backend.todo_api.data.entity.WorkLogEntity
import com.backend.todo_api.data.repository.CompanySettingsRepository
import com.backend.todo_api.data.repository.RoleRepository
import com.backend.todo_api.data.repository.TodoRepository
import com.backend.todo_api.data.repository.WorkLogRepository
import com.backend.todo_api.dto.WorkLogBatchResponseDto
import com.backend.todo_api.dto.WorkLogRequestDto
import com.backend.todo_api.dto.WorkLogResponseDto
import com.backend.todo_api.dto.WorkLogResponseItemDto
import com.backend.todo_api.exceptions.InvalidInputException
import com.backend.todo_api.exceptions.TodoNotFoundException
import com.backend.todo_api.model.enums.toEntity
import org.hibernate.ObjectNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class WorkLogService(
    private val todoRepository: TodoRepository,
    private val workLogRepository: WorkLogRepository,
    private val roleRepository: RoleRepository,
    private val companySettingsRepository: CompanySettingsRepository,
    private val todoService: TodoService
) {

    @Transactional
    fun addWorkLog(todoId: String, userId: String, request: WorkLogRequestDto): WorkLogResponseItemDto {
        val todo = todoRepository.findById(todoId)
            .orElseThrow { TodoNotFoundException("Todo mit ID $todoId nicht gefunden.") }

        if (todo.done || todo.teamStatus.equals("DONE", ignoreCase = true)) {
            throw InvalidInputException("Für das geschlossene Todo '$todoId' können keine Work-Logs mehr erfasst werden.")
        }

         // RoleEntity passend zum RoleType laden (z.B. DEVELOPER, REVIEWER, etc.)
        val roleTypeEnum = request.roleType
        val roleEntity = roleTypeEnum.toEntity(roleRepository)

        // 1. Neuen WorkLog erstellen
        val workLog = WorkLogEntity(
            todo = todo,
            userId = userId,
            timeSpentMinutes = request.timeSpentMinutes,
            role = roleEntity,
            createdAt = System.currentTimeMillis()
        )

        val savedLog = workLogRepository.save(workLog)
        todo.workLogs.add(savedLog)

        // 2. Gesamt-UsedEffort des Todos im Minuten-First Stil aktualisieren
        val totalMinutes = todo.workLogs.sumOf { it.timeSpentMinutes }
        val minutesPerEffortPoint = companySettingsRepository.findTopByOrderByIdAsc()?.minutesPerEffortPoint ?: 240
        todo.usedEffort = totalMinutes / minutesPerEffortPoint

        val saved = todoRepository.save(todo)

        return convertToDto(workLog)
    }

    @Transactional(readOnly = true)
    fun getWorkLogsForTodo(todoId: String): WorkLogResponseDto {
        val logs = workLogRepository.findByTodoId(todoId)

        val workLogs: List<WorkLogResponseItemDto> = logs.map { log ->
            convertToDto(log)
        }

        return WorkLogResponseDto(
            workLogs = workLogs,
            todoId = todoId
        )
    }

    @Transactional(readOnly = true)
    fun getTeamWorkLogs(currentUserId: String, effectiveFrom: Long, effectiveTo: Long): WorkLogBatchResponseDto {
        val todoIds = todoService.getRelevanteEntities(currentUserId, true, effectiveFrom, effectiveTo)
            .map { it.id }
        return getWorkLogsForTodos(todoIds)
    }

    @Transactional(readOnly = true)
    fun getWorkLogsForTodos(todoIds: List<String>): WorkLogBatchResponseDto {
        val  logs = workLogRepository.findAllByTodoIdIn(todoIds)

        val dto = logs.groupBy (
            { it -> it.todo.id },
            {it -> convertToDto(it)}
        )

        return WorkLogBatchResponseDto(dto)
    }

    fun convertToDto(entity: WorkLogEntity): WorkLogResponseItemDto {
        return WorkLogResponseItemDto(
                id = entity.id,
                userId = entity.userId,
                timeSpentMinutes = entity.timeSpentMinutes,
                roleType = entity.role.name,
                createdAt = entity.createdAt
            )
    }
}