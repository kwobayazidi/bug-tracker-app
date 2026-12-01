package com.example.bugtrackerapp.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface IssueTicketDao {

    @Query("SELECT * FROM issue_tickets ORDER BY creationDate DESC")
    fun observeAll(): Flow<List<IssueTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(ticket: IssueTicketEntity)

    @Delete
    suspend fun delete(ticket: IssueTicketEntity)

    @Query("SELECT * FROM issue_tickets WHERE syncFlag = 'PENDING'")
    suspend fun getPendingTickets(): List<IssueTicketEntity>

    @Query("SELECT * FROM issue_tickets WHERE serverId = :serverId LIMIT 1")
    suspend fun getByServerId(serverId: String): IssueTicketEntity?
}
