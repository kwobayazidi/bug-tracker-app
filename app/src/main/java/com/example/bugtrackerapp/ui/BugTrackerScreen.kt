package com.example.bugtrackerapp.ui


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bugtrackerapp.data.local.IssueTicketEntity
import com.example.bugtrackerapp.data.local.Priority
import com.example.bugtrackerapp.data.repository.IssueTicketRepository

@Composable
fun BugTrackerScreen(
    repository: IssueTicketRepository,
    onTriggerSync: () -> Unit
) {
    // --- Ticket list ViewModel ---
    val listVm: TicketListViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TicketListViewModel(repository) as T
        }
    )
    val tickets by listVm.tickets.collectAsStateWithLifecycle()

    // --- Create-ticket ViewModel ---
    // extras.createSavedStateHandle() is what wires SavedStateHandle to the
    // SavedStateRegistry, so drafts survive process death.
    val createVm: CreateTicketViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                CreateTicketViewModel(extras.createSavedStateHandle(), repository) as T
        }
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Bug Tracker") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onTriggerSync,
                content = { Text("Sync") }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title field — calls updateTitle, not the private setter
            OutlinedTextField(
                value = createVm.title,
                onValueChange = createVm::updateTitle,
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )

            // Description field — calls updateDescription
            OutlinedTextField(
                value = createVm.description,
                onValueChange = createVm::updateDescription,
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )

            // Priority chips — calls updatePriority
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Priority.entries.forEach { p ->
                    FilterChip(
                        selected = createVm.priority == p,
                        onClick = { createVm.updatePriority(p) },
                        label = { Text(p.name) }
                    )
                }
            }

            Button(
                onClick = { createVm.submit { } },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Create Ticket") }

            HorizontalDivider()

            // Ticket list — driven by Room's Flow through the ViewModel
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tickets, key = { it.id }) { ticket ->
                    TicketRow(ticket, onDelete = { listVm.delete(ticket) })
                }
            }
        }
    }
}

@Composable
private fun TicketRow(ticket: IssueTicketEntity, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(ticket.title, style = MaterialTheme.typography.titleMedium)
            Text(ticket.description, style = MaterialTheme.typography.bodySmall)
            Text(
                "[${ticket.priority}] [${ticket.status}] [sync=${ticket.syncFlag}]",
                style = MaterialTheme.typography.labelSmall
            )
            TextButton(onClick = onDelete) { Text("Delete") }
        }
    }
}
