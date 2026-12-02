package com.flightwatch.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.flightwatch.app.ui.FlightViewModel
import com.flightwatch.app.ui.toStats
import com.flightwatch.app.work.statusLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: FlightViewModel, onBack: () -> Unit) {
    val history by viewModel.history.collectAsState()
    val stats = history.toStats()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Storico e statistiche") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = null) }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            StatsSummary(
                totalFlights = stats.totalFlights,
                totalHours = stats.totalHoursFlown,
                airlines = stats.airlinesUsed.size,
                airports = stats.airportsVisited
            )
            Divider()
            if (history.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("Nessun volo completato finora")
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(history, key = { it.id }) { flight ->
                        ListItem(
                            headlineContent = { Text("${flight.airlineName ?: ""} ${flight.flightIata}".trim()) },
                            supportingContent = {
                                val route = listOfNotNull(flight.depIata, flight.arrIata).joinToString(" → ")
                                Text("$route · ${flight.flightDate} · ${statusLabel(flight.status)}")
                            }
                        )
                        Divider()
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsSummary(totalFlights: Int, totalHours: Double, airlines: Int, airports: Int) {
    Row(
        Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        StatItem("Voli", totalFlights.toString())
        StatItem("Ore volate", String.format("%.1f", totalHours))
        StatItem("Compagnie", airlines.toString())
        StatItem("Aeroporti", airports.toString())
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
