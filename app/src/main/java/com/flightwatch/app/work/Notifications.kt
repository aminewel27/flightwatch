package com.flightwatch.app.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.flightwatch.app.data.local.FlightEntity
import com.flightwatch.app.data.repo.FlightChange

const val FLIGHT_CHANNEL_ID = "flight_status_updates"

fun createNotificationChannel(context: Context) {
    val channel = NotificationChannel(
        FLIGHT_CHANNEL_ID,
        "Aggiornamenti volo",
        NotificationManager.IMPORTANCE_HIGH
    ).apply {
        description = "Ritardi, cambi gate e stato dei voli tracciati"
    }
    val manager = context.getSystemService(NotificationManager::class.java)
    manager?.createNotificationChannel(channel)
}

/** Builds and posts a single local notification describing what changed on this flight. */
fun notifyFlightChange(context: Context, change: FlightChange) {
    val flight: FlightEntity = change.flight
    val title = "${flight.airlineName ?: flight.flightIata} ${flight.flightIata}"

    val lines = buildList {
        if (change.statusChanged) add("Stato: ${statusLabel(flight.status)}")
        if (change.gateChanged) add("Gate: ${flight.depGate ?: flight.arrGate}")
        if (change.delayChanged) add("Ritardo: ${flight.delayMinutes} min")
    }
    if (lines.isEmpty()) return

    val notification = NotificationCompat.Builder(context, FLIGHT_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_menu_mylocation)
        .setContentTitle(title)
        .setContentText(lines.joinToString(" · "))
        .setStyle(NotificationCompat.BigTextStyle().bigText(lines.joinToString("\n")))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    runCatching {
        NotificationManagerCompat.from(context).notify(flight.id.toInt(), notification)
    }
}

fun statusLabel(status: String): String = when (status) {
    "scheduled" -> "Programmato"
    "active" -> "In volo"
    "landed" -> "Atterrato"
    "cancelled" -> "Cancellato"
    "incident" -> "Incidente"
    "diverted" -> "Dirottato"
    else -> status
}
