package com.geofence.app

import android.app.Application
import com.geofence.app.location.NotificationHelper
import org.maplibre.android.MapLibre

class GeofenceApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        MapLibre.getInstance(this)
        NotificationHelper.ensureChannel(this)
    }
}
