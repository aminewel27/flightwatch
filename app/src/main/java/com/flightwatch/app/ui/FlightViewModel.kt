package com.flightwatch.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flightwatch.app.data.local.ApiKeyStore
import com.flightwatch.app.data.local.AppDatabase
import com.flightwatch.app.data.local.FlightEntity
import com.flightwatch.app.data.remote.StateVector
import com.flightwatch.app.data.repo.FlightRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class FlightViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = FlightRepository(app, AppDatabase.get(app))

    val activeFlights: StateFlow<List<FlightEntity>> =
        repo.observeActiveFlights().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<FlightEntity>> =
        repo.observeHistory().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _trackError = MutableStateFlow<String?>(null)
    val trackError: StateFlow<String?> = _trackError

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _livePosition = MutableStateFlow<StateVector?>(null)
    val livePosition: StateFlow<StateVector?> = _livePosition

    fun trackFlight(flightIata: String, flightDate: String, onSuccess: () -> Unit) {
        if (flightIata.isBlank() || flightDate.isBlank()) {
            _trackError.value = "Inserisci numero volo e data"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _trackError.value = null
            repo.trackFlight(flightIata, flightDate)
                .onSuccess { onSuccess() }
                .onFailure { _trackError.value = it.message ?: "Errore nella ricerca del volo" }
            _isLoading.value = false
        }
    }

    fun refreshFlight(flight: FlightEntity) {
        viewModelScope.launch {
            runCatching { repo.refreshFlight(flight) }
        }
    }

    fun deleteFlight(flight: FlightEntity) {
        viewModelScope.launch { repo.deleteFlight(flight) }
    }

    fun loadLivePosition(flight: FlightEntity) {
        viewModelScope.launch {
            _livePosition.value = repo.findLivePosition(flight.icao24)
        }
    }

    fun clearError() {
        _trackError.value = null
    }

    fun hasApiKey(): Boolean = repo.hasApiKey()

    fun currentApiKey(): String = ApiKeyStore.get(getApplication())

    fun saveApiKey(key: String) {
        ApiKeyStore.save(getApplication(), key)
    }
}

data class TravelStats(
    val totalFlights: Int,
    val totalHoursFlown: Double,
    val airlinesUsed: List<String>,
    val airportsVisited: Int
)

fun List<FlightEntity>.toStats(): TravelStats {
    val totalMinutes = sumOf { it.durationMinutes ?: 0 }
    val airlines = mapNotNull { it.airlineName }.distinct()
    val airports = (mapNotNull { it.depIata } + mapNotNull { it.arrIata }).distinct()
    return TravelStats(
        totalFlights = size,
        totalHoursFlown = totalMinutes / 60.0,
        airlinesUsed = airlines,
        airportsVisited = airports.size
    )
}
