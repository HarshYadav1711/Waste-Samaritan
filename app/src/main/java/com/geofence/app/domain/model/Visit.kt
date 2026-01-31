package com.geofence.app.domain.model

data class Visit(
    val id: Long,
    val geofenceId: Long,
    val geofenceName: String,
    val entryTime: Long,
    val exitTime: Long,
    val durationMillis: Long,
    val visitDate: Long
)
