package com.geofence.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pending_visits",
    foreignKeys = [
        ForeignKey(
            entity = GeofenceEntity::class,
            parentColumns = ["id"],
            childColumns = ["geofenceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("geofenceId")]
)
data class PendingVisitEntity(
    @PrimaryKey
    val geofenceId: Long,
    val entryTime: Long
)
