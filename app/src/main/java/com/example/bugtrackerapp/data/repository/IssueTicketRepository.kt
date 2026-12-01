package com.example.bugtrackerapp.data.repository

import com.example.bugtrackerapp.data.local.IssueTicketDao
import com.example.bugtrackerapp.data.local.IssueTicketEntity
import com.example.bugtrackerapp.data.local.Priority
import com.example.bugtrackerapp.data.local.SyncFlag
import com.example.bugtrackerapp.data.local.TicketStatus
import com.example.bugtrackerapp.data.remote.IssueTicketApi
import com.example.bugtrackerapp.data.remote.toDto
import com.example.bugtrackerapp.data.remote.toEntity
import kotlinx.coroutines.flow.Flow

class IssueTicketRepository(
    private val dao: IssueTicketDao,
    private val api: IssueTicketApi
) {

    fun observeTickets(): Flow<List<IssueTicketEntity>> = dao.observeAll()

    suspend fun createTicket(ticket: IssueTicketEntity) {
        dao.upsert(ticket.copy(syncFlag = SyncFlag.PENDING, serverId = null))
    }

    suspend fun updateTicket(ticket: IssueTicketEntity) {
        dao.upsert(ticket.copy(syncFlag = SyncFlag.PENDING))
    }

    suspend fun deleteTicket(ticket: IssueTicketEntity) {
        // Best-effort remote delete; local delete always succeeds.
        ticket.serverId?.let { id ->
            try { api.deleteTicket(id) } catch (_: Exception) { /* offline */ }
        }
        dao.delete(ticket)
    }

    suspend fun getPendingTickets(): List<IssueTicketEntity> = dao.getPendingTickets()

    /**
     * Push one ticket to MockAPI:
     *  - serverId == null  → POST  /tickets        (MockAPI assigns id)
     *  - serverId != null  → PUT   /tickets/{id}
     * On success the row is re-saved with SYNCED and the server's id stored.
     */
    suspend fun pushTicket(ticket: IssueTicketEntity) {
        val response = if (ticket.serverId == null) {
            api.createTicket(ticket.toDto())
        } else {
            api.updateTicket(ticket.serverId, ticket.toDto())
        }
        dao.upsert(
            ticket.copy(
                serverId = response.id ?: ticket.serverId,
                syncFlag = SyncFlag.SYNCED,
                retryCount = 0
            )
        )
    }

    /**
     * Pull the server's list and merge into Room:
     *  - existing local row (same serverId) → update fields
     *  - otherwise                          → insert new local row
     */
    suspend fun pullTickets() {
        val remote = api.getTickets()              // ← renamed from getIssues()
        for (dto in remote) {
            val existing = dto.id?.let { dao.getByServerId(it) }
            if (existing != null) {
                dao.upsert(
                    existing.copy(
                        title = dto.title,
                        description = dto.description,
                        priority = Priority.valueOf(dto.priority),
                        status = TicketStatus.valueOf(dto.status),
                        syncFlag = SyncFlag.SYNCED
                    )
                )
            } else {
                dao.upsert(dto.toEntity())
            }
        }
    }
}