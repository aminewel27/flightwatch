package com.flightwatch.app.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * OpenSky Network REST API — https://openskynetwork.github.io/opensky-api/rest.html
 * No API key required for anonymous, rate-limited access. Used only for the live
 * in-flight position (lat/lon/altitude/heading) shown on the map, since AviationStack's
 * free tier live position data is unreliable.
 */
interface OpenSkyApi {

    @GET("api/states/all")
    suspend fun getAllStates(
        @Query("icao24") icao24: String? = null
    ): OpenSkyStatesResponse
}

@JsonClass(generateAdapter = true)
data class OpenSkyStatesResponse(
    val time: Long?,
    // Each state vector is a heterogeneous JSON array; parsed manually, see StateVector.from()
    val states: List<List<Any?>>?
)

/**
 * Typed view over one raw OpenSky state-vector array.
 * Index reference: https://openskynetwork.github.io/opensky-api/rest.html#response
 */
data class StateVector(
    val icao24: String,
    val callsign: String?,
    val originCountry: String?,
    val longitude: Double?,
    val latitude: Double?,
    val baroAltitudeM: Double?,
    val onGround: Boolean,
    val velocityMs: Double?,
    val trueTrackDeg: Double?,
    val verticalRateMs: Double?
) {
    companion object {
        fun from(raw: List<Any?>): StateVector? {
            if (raw.size < 11) return null
            fun d(i: Int) = (raw.getOrNull(i) as? Number)?.toDouble()
            return StateVector(
                icao24 = (raw.getOrNull(0) as? String)?.trim() ?: return null,
                callsign = (raw.getOrNull(1) as? String)?.trim(),
                originCountry = raw.getOrNull(2) as? String,
                longitude = d(5),
                latitude = d(6),
                baroAltitudeM = d(7),
                onGround = raw.getOrNull(8) as? Boolean ?: false,
                velocityMs = d(9),
                trueTrackDeg = d(10),
                verticalRateMs = d(11)
            )
        }
    }
}
