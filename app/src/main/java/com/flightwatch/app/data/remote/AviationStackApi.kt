package com.flightwatch.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface AviationStackApi {

    /**
     * Look up a flight by its IATA flight number (e.g. "AZ1234").
     * Free tier: ~100 requests/month, no HTTPS on free plan (hence the http:// base url
     * configured in NetworkModule) and no live flight_date filtering.
     */
    @GET("v1/flights")
    suspend fun getFlightByNumber(
        @Query("access_key") accessKey: String,
        @Query("flight_iata") flightIata: String
    ): FlightStatusResponse
}
