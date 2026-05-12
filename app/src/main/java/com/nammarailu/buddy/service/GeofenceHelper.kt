package com.nammarailu.buddy.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.nammarailu.buddy.receiver.GeofenceBroadcastReceiver
import com.nammarailu.buddy.util.Constants

class GeofenceHelper(private val ctx: Context) {

    private val client: GeofencingClient = LocationServices.getGeofencingClient(ctx)

    private val pendingIntent: PendingIntent by lazy {
        val intent = Intent(ctx, GeofenceBroadcastReceiver::class.java).apply {
            action = Constants.ACTION_GEOFENCE_EVENT
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        PendingIntent.getBroadcast(ctx, 0, intent, flags)
    }

    @SuppressLint("MissingPermission")
    fun registerDestination(
        latitude: Double,
        longitude: Double,
        radiusMeters: Float,
        trainNumber: String,
        destinationCode: String,
        onRegistered: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            onError(SecurityException("Fine location permission missing"))
            return
        }

        val geofence = Geofence.Builder()
            .setRequestId(Constants.GEOFENCE_REQUEST_ID)
            .setCircularRegion(latitude, longitude, radiusMeters)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
            .build()

        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()

        // Pass context about the active alarm via sticky extras on the PendingIntent
        val intent = Intent(ctx, GeofenceBroadcastReceiver::class.java).apply {
            action = Constants.ACTION_GEOFENCE_EVENT
            putExtra(Constants.EXTRA_TRAIN_NUMBER, trainNumber)
            putExtra(Constants.EXTRA_DESTINATION_CODE, destinationCode)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        val pi = PendingIntent.getBroadcast(ctx, 0, intent, flags)

        client.addGeofences(request, pi)
            .addOnSuccessListener { onRegistered() }
            .addOnFailureListener { onError(it) }
    }

    fun clear(onDone: () -> Unit = {}) {
        client.removeGeofences(pendingIntent).addOnCompleteListener { onDone() }
    }
}
