package com.example.bugtrackerapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bugtrackerapp.data.local.IssueTicketEntity
import com.example.bugtrackerapp.data.repository.IssueTicketRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TicketListViewModel(
    private val repository: IssueTicketRepository
) : ViewModel() {

    val tickets = repository.observeTickets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun delete(ticket: IssueTicketEntity) = viewModelScope.launch {
        repository.deleteTicket(ticket)
    }
}