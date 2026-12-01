package com.example.bugtrackerapp.data.remote

import com.example.bugtrackerapp.data.local.IssueTicketEntity
import com.example.bugtrackerapp.data.local.Priority
import com.example.bugtrackerapp.data.local.TicketStatus

data class IssueTicketDto(
    val id: String? = null,         // nullable — server assigns it on POST
    val title: String,
    val description: String,
    val priority: String,
    val status: String,
    val creationDate: Long
)

fun IssueTicketEntity.toDto() = IssueTicketDto(
    id = serverId,                  // ← reads the field you just added
    title = title,
    description = description,
    priority = priority.name,
    status = status.name,
    creationDate = creationDate
)

fun IssueTicketDto.toEntity(localId: String = java.util.UUID.randomUUID().toString()) =
    IssueTicketEntity(
        id = localId,
        title = title,
        description = description,
        priority = safePriority(priority),
        status = safeStatus(status),
        creationDate = creationDate,
        serverId = id,              // ← stores the server id
        syncFlag = com.example.bugtrackerapp.data.local.SyncFlag.SYNCED
    )

private fun safePriority(s: String?): Priority =
    runCatching { Priority.valueOf(s.orEmpty()) }.getOrDefault(Priority.MEDIUM)

private fun safeStatus(s: String?): TicketStatus =
    runCatching { TicketStatus.valueOf(s.orEmpty()) }.getOrDefault(TicketStatus.OPEN)