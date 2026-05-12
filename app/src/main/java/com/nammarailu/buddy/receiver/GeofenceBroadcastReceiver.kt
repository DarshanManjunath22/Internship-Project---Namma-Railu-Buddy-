package com.nammarailu.buddy.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.nammarailu.buddy.service.AlarmForegroundService
import com.nammarailu.buddy.util.Constants

class GeofenceBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent)
        if (event == null || event.hasError()) {
            Log.w(TAG, "Geofence event error: ${event?.errorCode}")
            return
        }
        if (event.geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER) {
            val trainNumber = intent.getStringExtra(Constants.EXTRA_TRAIN_NUMBER) ?: ""
            val destination = intent.getStringExtra(Constants.EXTRA_DESTINATION_CODE) ?: ""
            AlarmForegroundService.trigger(context, trainNumber, destination)
        }
    }

    private companion object { const val TAG = "GeofenceRcv" }
}
