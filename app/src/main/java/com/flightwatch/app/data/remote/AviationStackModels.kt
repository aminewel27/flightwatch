package com.flightwatch.app.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Response shapes for the AviationStack "Flights" endpoint:
 * https://aviationstack.com/documentation
 *
 * GET http://api.aviationstack.com/v1/flights?access_key=KEY&flight_iata=AA123
 */

@JsonClass(generateAdapter = true)
data class FlightStatusResponse(
    val pagination: Pagination?,
    val data: List<FlightData>?
)

@JsonClass(generateAdapter = true)
data class Pagination(
    val limit: Int?,
    val offset: Int?,
    val count: Int?,
    val total: Int?
)

@JsonClass(generateAdapter = true)
data class FlightData(
    @Json(name = "flight_date") val flightDate: String?,
    @Json(name = "flight_status") val flightStatus: String?, // scheduled, active, landed, cancelled, incident, diverted
    val departure: AirportEvent?,
    val arrival: AirportEvent?,
    val airline: AirlineInfo?,
    val flight: FlightNumberInfo?,
    val aircraft: AircraftInfo?,
    val live: LivePosition?
)

@JsonClass(generateAdapter = true)
data class AirportEvent(
    val airport: String?,
    val timezone: String?,
    val iata: String?,
    val icao: String?,
    val terminal: String?,
    val gate: String?,
    val baggage: String?,
    val delay: Int?, // minutes
    val scheduled: String?,
    val estimated: String?,
    val actual: String?,
    @Json(name = "estimated_runway") val estimatedRunway: String?,
    @Json(name = "actual_runway") val actualRunway: String?
)

@JsonClass(generateAdapter = true)
data class AirlineInfo(
    val name: String?,
    val iata: String?,
    val icao: String?
)

@JsonClass(generateAdapter = true)
data class FlightNumberInfo(
    val number: String?,
    val iata: String?,
    val icao: String?
)

@JsonClass(generateAdapter = true)
data class AircraftInfo(
    val registration: String?,
    val iata: String?,
    val icao: String?,
    val icao24: String?
)

@JsonClass(generateAdapter = true)
data class LivePosition(
    val updated: String?,
    val latitude: Double?,
    val longitude: Double?,
    val altitude: Double?,
    val direction: Double?,
    @Json(name = "speed_horizontal") val speedHorizontal: Double?,
    @Json(name = "speed_vertical") val speedVertical: Double?,
    @Json(name = "is_ground") val isGround: Boolean?
)
