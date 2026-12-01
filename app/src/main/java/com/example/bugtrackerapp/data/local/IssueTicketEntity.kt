package com.example.bugtrackerapp.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class Priority { LOW, MEDIUM, HIGH, CRITICAL }
enum class TicketStatus { OPEN, IN_PROGRESS, RESOLVED, CLOSED }
enum class SyncFlag { PENDING, SYNCED, CONFLICTED }

@Entity(
    tableName = "issue_tickets",
    indices = [
        Index("status"),
        Index("priority"),
        Index("syncFlag"),
        // serverId is null until the first upload; SQLite permits many NULLs
        // in a unique index, so this is safe.
        Index(value = ["serverId"], unique = true)
    ]
)
data class IssueTicketEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val priority: Priority,
    val status: TicketStatus = TicketStatus.OPEN,
    val creationDate: Long = System.currentTimeMillis(),
    val syncFlag: SyncFlag = SyncFlag.PENDING,
    val retryCount: Int = 0,
    val serverId: String? = null     // ← the missing field
)