package com.flightwatch.app

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.flightwatch.app.work.FlightStatusWorker
import com.flightwatch.app.work.createNotificationChannel
import java.util.concurrent.TimeUnit

class FlightWatchApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel(this)
        scheduleBackgroundChecks()
    }

    private fun scheduleBackgroundChecks() {
        // 15 minutes is WorkManager's minimum interval for periodic work.
        val request = PeriodicWorkRequestBuilder<FlightStatusWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "flight-status-check",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
