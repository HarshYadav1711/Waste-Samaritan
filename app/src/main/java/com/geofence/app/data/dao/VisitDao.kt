package com.geofence.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.geofence.app.data.entity.VisitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {

    @Query("SELECT * FROM visits ORDER BY exitTime DESC")
    fun getAllVisits(): Flow<List<VisitEntity>>

    @Insert
    suspend fun insert(visit: VisitEntity): Long
}
