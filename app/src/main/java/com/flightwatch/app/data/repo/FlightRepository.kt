package com.flightwatch.app.data.repo

import android.content.Context
import com.flightwatch.app.data.local.ApiKeyStore
import com.flightwatch.app.data.local.AppDatabase
import com.flightwatch.app.data.local.FlightEntity
import com.flightwatch.app.data.remote.FlightData
import com.flightwatch.app.data.remote.NetworkModule
import com.flightwatch.app.data.remote.StateVector
import kotlinx.coroutines.flow.Flow
import java.time.Duration
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

/**
 * Single source of truth for flight data: talks to AviationStack for status/schedule,
 * to OpenSky for live position, and persists everything tracked (and its history) in Room.
 */
class FlightRepository(private val appContext: Context, private val db: AppDatabase) {

    private val dao = db.flightDao()

    fun observeActiveFlights(): Flow<List<FlightEntity>> = dao.observeActive()
    fun observeHistory(): Flow<List<FlightEntity>> = dao.observeHistory()

    fun hasApiKey(): Boolean = ApiKeyStore.isSet(appContext)

    /** Looks up a flight by IATA number (e.g. "AZ1234") and starts tracking it locally. */
    suspend fun trackFlight(flightIata: String, flightDate: String): Result<FlightEntity> {
        val apiKey = ApiKeyStore.get(appContext)
        if (apiKey.isBlank()) {
            return Result.failure(IllegalStateException("Imposta prima la tua chiave AviationStack nelle Impostazioni"))
        }
        return try {
            val response = NetworkModule.aviationStackApi.getFlightByNumber(
                accessKey = apiKey,
                flightIata = flightIata.uppercase()
            )
            val match = response.data?.firstOrNull()
                ?: return Result.failure(IllegalStateException("Nessun volo trovato per $flightIata"))

            val entity = match.toEntity(flightIata.uppercase(), flightDate)
            val id = dao.upsert(entity)
            Result.success(entity.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Re-fetches status for one tracked flight, updates it, and returns what (if anything) changed. */
    suspend fun refreshFlight(flight: FlightEntity): FlightChange? {
        val apiKey = ApiKeyStore.get(appContext)
        if (apiKey.isBlank()) return null
        val response = NetworkModule.aviationStackApi.getFlightByNumber(
            accessKey = apiKey,
            flightIata = flight.flightIata
        )
        val fresh = response.data?.firstOrNull() ?: return null
        val updated = fresh.toEntity(flight.flightIata, flight.flightDate).copy(
            id = flight.id,
            isArchived = flight.isArchived,
            lastNotifiedStatus = flight.lastNotifiedStatus,
            lastNotifiedGate = flight.lastNotifiedGate,
            lastNotifiedDelay = flight.lastNotifiedDelay,
            createdAt = flight.createdAt
        )

        val change = diff(flight, updated)

        val shouldArchive = updated.status == "landed" || updated.status == "cancelled"
        val withDuration = if (shouldArchive && !flight.isArchived) {
            updated.copy(isArchived = true, durationMinutes = estimateDurationMinutes(updated))
        } else updated

        val finalEntity = if (change != null) {
            withDuration.copy(
                lastNotifiedStatus = withDuration.status,
                lastNotifiedGate = withDuration.depGate ?: withDuration.arrGate,
                lastNotifiedDelay = withDuration.delayMinutes
            )
        } else withDuration

        dao.update(finalEntity)
        return change
    }

    suspend fun getActiveOnce(): List<FlightEntity> = dao.getActiveOnce()

    suspend fun deleteFlight(flight: FlightEntity) = dao.delete(flight)

    /** Best-effort live position lookup via OpenSky, by the aircraft's transponder (icao24). */
    suspend fun findLivePosition(icao24: String?): StateVector? {
        if (icao24.isNullOrBlank()) return null
        return try {
            val resp = NetworkModule.openSkyApi.getAllStates(icao24 = icao24.lowercase())
            resp.states?.firstOrNull()?.let { StateVector.from(it) }
        } catch (e: Exception) {
            null
        }
    }

    private fun estimateDurationMinutes(f: FlightEntity): Int? {
        val dep = parseIso(f.depEstimated ?: f.depScheduled) ?: return null
        val arr = parseIso(f.arrEstimated ?: f.arrScheduled) ?: return null
        return Duration.between(dep, arr).toMinutes().toInt().takeIf { it > 0 }
    }

    private fun parseIso(s: String?): OffsetDateTime? = try {
        s?.let { OffsetDateTime.parse(it) }
    } catch (e: DateTimeParseException) {
        null
    }

    private fun diff(old: FlightEntity, new: FlightEntity): FlightChange? {
        val statusChanged = old.lastNotifiedStatus != null && old.lastNotifiedStatus != new.status
        val gateChanged = old.lastNotifiedGate != null &&
            old.lastNotifiedGate != (new.depGate ?: new.arrGate) && (new.depGate ?: new.arrGate) != null
        val delayChanged = old.lastNotifiedDelay != null &&
            new.delayMinutes > 0 && old.lastNotifiedDelay != new.delayMinutes

        if (!statusChanged && !gateChanged && !delayChanged) return null
        return FlightChange(
            flight = new,
            statusChanged = statusChanged,
            gateChanged = gateChanged,
            delayChanged = delayChanged
        )
    }
}

data class FlightChange(
    val flight: FlightEntity,
    val statusChanged: Boolean,
    val gateChanged: Boolean,
    val delayChanged: Boolean
)

private fun FlightData.toEntity(flightIataFallback: String, flightDateFallback: String): FlightEntity {
    val dep = departure
    val arr = arrival
    return FlightEntity(
        flightIata = flight?.iata ?: flightIataFallback,
        flightDate = flightDate ?: flightDateFallback,
        airlineName = airline?.name,
        depIata = dep?.iata,
        depAirport = dep?.airport,
        depScheduled = dep?.scheduled,
        depEstimated = dep?.estimated,
        depTerminal = dep?.terminal,
        depGate = dep?.gate,
        arrIata = arr?.iata,
        arrAirport = arr?.airport,
        arrScheduled = arr?.scheduled,
        arrEstimated = arr?.estimated,
        arrTerminal = arr?.terminal,
        arrGate = arr?.gate,
        arrBaggage = arr?.baggage,
        status = flightStatus ?: "unknown",
        delayMinutes = (dep?.delay ?: arr?.delay ?: 0),
        icao24 = aircraft?.icao24
    )
}
