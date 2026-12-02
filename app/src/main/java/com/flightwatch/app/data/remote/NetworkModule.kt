package com.flightwatch.app.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private fun client(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    // AviationStack's free plan only serves over plain HTTP.
    val aviationStackApi: AviationStackApi by lazy {
        Retrofit.Builder()
            .baseUrl("http://api.aviationstack.com/")
            .client(client())
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AviationStackApi::class.java)
    }

    val openSkyApi: OpenSkyApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://opensky-network.org/")
            .client(client())
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenSkyApi::class.java)
    }
}
