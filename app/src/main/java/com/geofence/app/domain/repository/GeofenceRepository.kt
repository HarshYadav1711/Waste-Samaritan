package com.geofence.app.domain.repository

import com.geofence.app.domain.model.Geofence
import com.geofence.app.domain.model.Visit
import kotlinx.coroutines.flow.Flow

interface GeofenceRepository {
    fun getAllGeofences(): Flow<List<Geofence>>
    suspend fun getGeofenceById(id: Long): Geofence?
    suspend fun addGeofence(name: String, latitude: Double, longitude: Double, radius: Float): Long
    suspend fun deleteGeofence(id: Long)
    fun getAllVisits(): Flow<List<Visit>>
    suspend fun recordVisit(geofenceId: Long, entryTime: Long, exitTime: Long)
}
