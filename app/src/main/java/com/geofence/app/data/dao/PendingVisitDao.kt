package com.geofence.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.geofence.app.data.entity.PendingVisitEntity

@Dao
interface PendingVisitDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pending: PendingVisitEntity)

    @Query("SELECT * FROM pending_visits WHERE geofenceId = :geofenceId")
    suspend fun getByGeofenceId(geofenceId: Long): PendingVisitEntity?

    @Query("DELETE FROM pending_visits WHERE geofenceId = :geofenceId")
    suspend fun deleteByGeofenceId(geofenceId: Long)
}
