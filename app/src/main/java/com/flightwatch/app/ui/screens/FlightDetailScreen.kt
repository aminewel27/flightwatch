package com.flightwatch.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.flightwatch.app.data.local.FlightEntity
import com.flightwatch.app.ui.FlightViewModel
import com.flightwatch.app.work.statusLabel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightDetailScreen(
    flightId: Long,
    viewModel: FlightViewModel,
    onBack: () -> Unit
) {
    val flights by viewModel.activeFlights.collectAsState()
    val history by viewModel.history.collectAsState()
    val flight = (flights + history).firstOrNull { it.id == flightId }
    val livePosition by viewModel.livePosition.collectAsState()

    LaunchedEffect(flightId) {
        flight?.let { viewModel.refreshFlight(it); viewModel.loadLivePosition(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(flight?.flightIata ?: "Volo") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = null) }
                },
                actions = {
                    flight?.let { f ->
                        IconButton(onClick = { viewModel.deleteFlight(f); onBack() }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Elimina")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (flight == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Volo non trovato")
            }
            return@Scaffold
        }

        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("${flight.airlineName ?: ""} ${flight.flightIata}".trim(), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            AssistChip(onClick = {}, label = { Text(statusLabel(flight.status)) })
            Spacer(Modifier.height(16.dp))

            FlightLegInfo("Partenza", flight.depAirport, flight.depIata, flight.depScheduled, flight.depTerminal, flight.depGate, null)
            Spacer(Modifier.height(12.dp))
            FlightLegInfo("Arrivo", flight.arrAirport, flight.arrIata, flight.arrScheduled, flight.arrTerminal, flight.arrGate, flight.arrBaggage)

            if (flight.delayMinutes > 0) {
                Spacer(Modifier.height(12.dp))
                Text("Ritardo stimato: ${flight.delayMinutes} minuti", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(16.dp))
            Text("Posizione in tempo reale", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            if (flight.status == "active" && livePosition?.latitude != null) {
                LiveMap(lat = livePosition!!.latitude!!, lon = livePosition!!.longitude!!)
            } else {
                Box(
                    Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (flight.status == "active") "Posizione non ancora disponibile"
                        else "Disponibile solo mentre il volo è in aria",
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FlightLegInfo(
    label: String,
    airport: String?,
    iata: String?,
    scheduled: String?,
    terminal: String?,
    gate: String?,
    baggage: String?
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("${airport ?: "—"} (${iata ?: "—"})")
        if (scheduled != null) Text("Orario: $scheduled")
        val details = listOfNotNull(
            terminal?.let { "Terminal $it" },
            gate?.let { "Gate $it" },
            baggage?.let { "Nastro $it" }
        ).joinToString(" · ")
        if (details.isNotBlank()) Text(details)
    }
}

@Composable
private fun LiveMap(lat: Double, lon: Double) {
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(220.dp),
        factory = { context ->
            Configuration.getInstance().userAgentValue = context.packageName
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(7.0)
                val point = GeoPoint(lat, lon)
                controller.setCenter(point)
                overlays.add(Marker(this).apply {
                    position = point
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    title = "Aereo"
                })
            }
        },
        update = { mapView ->
            val point = GeoPoint(lat, lon)
            mapView.controller.setCenter(point)
            (mapView.overlays.firstOrNull() as? Marker)?.position = point
            mapView.invalidate()
        }
    )
}
