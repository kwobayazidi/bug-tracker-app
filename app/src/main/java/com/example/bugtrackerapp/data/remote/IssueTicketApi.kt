package com.example.bugtrackerapp.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.DELETE
import retrofit2.http.POST


interface IssueTicketApi {

    // Full URL: GET https://6b0d1231895470b8a15f8f2a.mockapi.io/api/v1/tickets
    @GET("tickets")
    suspend fun getTickets(): List<IssueTicketDto>

    // Full URL: POST https://6b0d1231895470b8a15f8f2a.mockapi.io/api/v1/tickets
    // MockAPI assigns the id on success; the returned DTO carries it.
    @POST("tickets")
    suspend fun createTicket(@Body ticket: IssueTicketDto): IssueTicketDto

    // Full URL: PUT https://6b0d1231895470b8a15f8f2a.mockapi.io/api/v1/tickets/{id}
    // Used only after the first upload, when serverId is known.
    @PUT("tickets/{id}")
    suspend fun updateTicket(
        @Path("id") id: String,
        @Body ticket: IssueTicketDto
    ): IssueTicketDto

    // Full URL: DELETE https://6b0d1231895470b8a15f8f2a.mockapi.io/api/v1/tickets/{id}
    @DELETE("tickets/{id}")
    suspend fun deleteTicket(@Path("id") id: String)
}
