package com.example.bugtrackerapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bugtrackerapp.data.local.IssueTicketEntity
import com.example.bugtrackerapp.data.local.Priority
import com.example.bugtrackerapp.data.repository.IssueTicketRepository
import kotlinx.coroutines.launch

class CreateTicketViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: IssueTicketRepository
) : ViewModel() {

    // mutableStateOf -> Compose observes changes and recomposes.
    // Initial value comes from the SavedStateHandle (survives process death).
    var title by mutableStateOf(savedStateHandle["draft_title"] ?: "")
        private set

    var description by mutableStateOf(savedStateHandle["draft_description"] ?: "")
        private set

    var priority by mutableStateOf(
        Priority.valueOf(savedStateHandle["draft_priority"] ?: Priority.MEDIUM.name)
    )
        private set

    // Every update writes BOTH: to the observable state AND to the SavedStateHandle.
    fun updateTitle(value: String) {
        title = value
        savedStateHandle["draft_title"] = value
    }

    fun updateDescription(value: String) {
        description = value
        savedStateHandle["draft_description"] = value
    }

    fun updatePriority(value: Priority) {
        priority = value
        savedStateHandle["draft_priority"] = value.name
    }

    fun submit(onDone: () -> Unit) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.createTicket(
                IssueTicketEntity(
                    title = title.trim(),
                    description = description.trim(),
                    priority = priority
                )
            )
            savedStateHandle.remove<String>("draft_title")
            savedStateHandle.remove<String>("draft_description")
            savedStateHandle.remove<String>("draft_priority")
            onDone()
        }
    }
}