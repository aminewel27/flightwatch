package com.flightwatch.app.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.flightwatch.app.data.local.AppDatabase
import com.flightwatch.app.data.repo.FlightRepository

/**
 * Periodic background check: re-fetches status for every actively tracked flight and
 * fires a local notification for any flight whose status, gate or delay changed since
 * the last check. No server-side push is involved — this is purely local polling.
 */
class FlightStatusWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = FlightRepository(applicationContext, AppDatabase.get(applicationContext))
        val active = repo.getActiveOnce()
        if (active.isEmpty()) return Result.success()

        for (flight in active) {
            runCatching { repo.refreshFlight(flight) }
                .onSuccess { change -> change?.let { notifyFlightChange(applicationContext, it) } }
        }
        return Result.success()
    }
}
