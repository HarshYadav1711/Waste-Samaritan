package com.geofence.app.domain.repository

import com.geofence.app.data.dao.GeofenceDao
import com.geofence.app.data.dao.VisitDao
import com.geofence.app.data.entity.GeofenceEntity
import com.geofence.app.data.entity.VisitEntity
import com.geofence.app.domain.model.Geofence
import com.geofence.app.domain.model.Visit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class GeofenceRepositoryImpl(
    private val geofenceDao: GeofenceDao,
    private val visitDao: VisitDao
) : GeofenceRepository {

    override fun getAllGeofences(): Flow<List<Geofence>> {
        return geofenceDao.getAllGeofences().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getGeofenceById(id: Long): Geofence? {
        return geofenceDao.getGeofenceById(id)?.toDomain()
    }

    override suspend fun addGeofence(name: String, latitude: Double, longitude: Double, radius: Float): Long {
        val entity = GeofenceEntity(
            name = name,
            latitude = latitude,
            longitude = longitude,
            radius = radius,
            createdAt = System.currentTimeMillis()
        )
        return geofenceDao.insert(entity)
    }

    override suspend fun deleteGeofence(id: Long) {
        geofenceDao.deleteById(id)
    }

    override fun getAllVisits(): Flow<List<Visit>> {
        return combine(
            visitDao.getAllVisits(),
            geofenceDao.getAllGeofences()
        ) { visits, geofences ->
            val nameMap = geofences.associateBy(
                keySelector = { it.id },
                valueTransform = { it.name }
            )
            visits.map { visit ->
                visit.toVisit("").copy(geofenceName = nameMap[visit.geofenceId] ?: "Unknown")
            }
        }
    }

    override suspend fun recordVisit(geofenceId: Long, entryTime: Long, exitTime: Long) {
        val duration = exitTime - entryTime
        visitDao.insert(
            VisitEntity(
                geofenceId = geofenceId,
                entryTime = entryTime,
                exitTime = exitTime,
                durationMillis = duration,
                visitDate = entryTime
            )
        )
    }
}

private fun GeofenceEntity.toDomain() = Geofence(
    id = id,
    name = name,
    latitude = latitude,
    longitude = longitude,
    radius = radius,
    createdAt = createdAt
)

private fun VisitEntity.toVisit(geofenceName: String) = Visit(
    id = id,
    geofenceId = geofenceId,
    geofenceName = geofenceName,
    entryTime = entryTime,
    exitTime = exitTime,
    durationMillis = durationMillis,
    visitDate = visitDate
)
