package com.geofence.app.location

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.geofence.app.data.database.DatabaseProvider
import com.geofence.app.data.entity.PendingVisitEntity
import com.geofence.app.data.entity.VisitEntity
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) {
            Log.e(TAG, "Geofencing error: ${GeofenceStatusCodes.getStatusCodeString(event.errorCode)}")
            return
        }
        val triggeringGeofences = event.triggeringGeofences ?: return
        val transition = event.geofenceTransition
        val db = DatabaseProvider.get(context)
        val pendingDao = db.pendingVisitDao()
        val visitDao = db.visitDao()
        val pendingResult = goAsync()

        scope.launch {
            try {
                for (geofence in triggeringGeofences) {
                    val geofenceId = geofence.requestId.toLongOrNull() ?: continue
                    when (transition) {
                        Geofence.GEOFENCE_TRANSITION_ENTER -> {
                            pendingDao.insert(
                                PendingVisitEntity(geofenceId = geofenceId, entryTime = System.currentTimeMillis())
                            )
                            NotificationHelper.showEnterNotification(context, geofenceId)
                        }
                        Geofence.GEOFENCE_TRANSITION_EXIT -> {
                            val pending = pendingDao.getByGeofenceId(geofenceId)
                            if (pending != null) {
                                val exitTime = System.currentTimeMillis()
                                val duration = exitTime - pending.entryTime
                                visitDao.insert(
                                    VisitEntity(
                                        geofenceId = geofenceId,
                                        entryTime = pending.entryTime,
                                        exitTime = exitTime,
                                        durationMillis = duration,
                                        visitDate = pending.entryTime
                                    )
                                )
                                pendingDao.deleteByGeofenceId(geofenceId)
                                NotificationHelper.showExitNotification(context, geofenceId, duration)
                            }
                        }
                        else -> { }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "GeofenceReceiver"
    }
}
