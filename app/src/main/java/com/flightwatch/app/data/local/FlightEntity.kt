package com.flightwatch.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single tracked flight, active or archived into history once it has landed
 * (or been cancelled). One table serves both "currently tracked" and "past flights"
 * views — see FlightDao for the two queries.
 */
@Entity(tableName = "flights")
data class FlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,

    val flightIata: String,          // e.g. "AZ1234"
    val flightDate: String,          // yyyy-MM-dd, as entered by the user
    val airlineName: String? = null,

    val depIata: String? = null,
    val depAirport: String? = null,
    val depScheduled: String? = null, // ISO-8601
    val depEstimated: String? = null,
    val depTerminal: String? = null,
    val depGate: String? = null,

    val arrIata: String? = null,
    val arrAirport: String? = null,
    val arrScheduled: String? = null,
    val arrEstimated: String? = null,
    val arrTerminal: String? = null,
    val arrGate: String? = null,
    val arrBaggage: String? = null,

    val status: String = "unknown",  // scheduled, active, landed, cancelled, incident, diverted
    val delayMinutes: Int = 0,
    val icao24: String? = null,      // aircraft transponder id, used to find it on OpenSky

    val isArchived: Boolean = false,
    val durationMinutes: Int? = null, // filled in once archived, for stats

    // last values we already notified about, so we only notify on genuine changes
    val lastNotifiedStatus: String? = null,
    val lastNotifiedGate: String? = null,
    val lastNotifiedDelay: Int? = null,

    val createdAt: Long = System.currentTimeMillis()
)
