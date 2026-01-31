package com.geofence.app.location

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.geofence.app.domain.model.Geofence as GeofenceModel
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await

class GeofenceManager(private val context: Context) {

    private val geofencingClient: GeofencingClient =
        LocationServices.getGeofencingClient(context)

    private fun pendingIntent(): PendingIntent {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            GEOFENCE_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    suspend fun registerGeofences(geofences: List<GeofenceModel>) {
        if (geofences.isEmpty()) return
        val gmsGeofences = geofences.map { g ->
            Geofence.Builder()
                .setRequestId(g.id.toString())
                .setCircularRegion(g.latitude, g.longitude, g.radius)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(
                    Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT
                )
                .build()
        }
        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofences(gmsGeofences)
            .build()
        geofencingClient.addGeofences(request, pendingIntent()).await()
    }

    suspend fun registerSingleGeofence(geofence: GeofenceModel) {
        val gmsGeofence = Geofence.Builder()
            .setRequestId(geofence.id.toString())
            .setCircularRegion(geofence.latitude, geofence.longitude, geofence.radius)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(
                Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT
            )
            .build()
        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofences(listOf(gmsGeofence))
            .build()
        geofencingClient.addGeofences(request, pendingIntent()).await()
    }

    suspend fun removeGeofence(geofenceId: Long) {
        geofencingClient.removeGeofences(listOf(geofenceId.toString())).await()
    }

    companion object {
        private const val GEOFENCE_REQUEST_CODE = 1001
    }
}
