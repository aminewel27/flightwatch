package com.flightwatch.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.flightwatch.app.data.local.FlightEntity
import com.flightwatch.app.ui.FlightViewModel
import com.flightwatch.app.work.statusLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: FlightViewModel,
    onAddFlight: () -> Unit,
    onOpenFlight: (Long) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val flights by viewModel.activeFlights.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("I tuoi voli") },
                actions = {
                    IconButton(onClick = onOpenHistory) {
                        Icon(Icons.Filled.History, contentDescription = "Storico")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Impostazioni")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddFlight) {
                Icon(Icons.Filled.Add, contentDescription = "Aggiungi volo")
            }
        }
    ) { padding ->
        if (flights.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Nessun volo tracciato.\nTocca + per aggiungerne uno.", textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(flights, key = { it.id }) { flight ->
                    FlightRow(flight, onClick = { onOpenFlight(flight.id) })
                    Divider()
                }
            }
        }
    }
}

@Composable
fun FlightRow(flight: FlightEntity, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = { Text("${flight.airlineName ?: ""} ${flight.flightIata}".trim()) },
        supportingContent = {
            val route = listOfNotNull(flight.depIata, flight.arrIata).joinToString(" → ")
            Text(if (flight.delayMinutes > 0) "$route · ritardo ${flight.delayMinutes} min" else route)
        },
        trailingContent = { StatusChip(flight.status) }
    )
}

@Composable
fun StatusChip(status: String) {
    AssistChip(onClick = {}, label = { Text(statusLabel(status)) })
}
