package com.geofence.app.domain.model

data class Geofence(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val radius: Float,
    val createdAt: Long
)
