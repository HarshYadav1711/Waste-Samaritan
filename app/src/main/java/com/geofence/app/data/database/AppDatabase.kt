package com.geofence.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.geofence.app.data.dao.GeofenceDao
import com.geofence.app.data.dao.PendingVisitDao
import com.geofence.app.data.dao.VisitDao
import com.geofence.app.data.entity.GeofenceEntity
import com.geofence.app.data.entity.PendingVisitEntity
import com.geofence.app.data.entity.VisitEntity

@Database(
    entities = [GeofenceEntity::class, VisitEntity::class, PendingVisitEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun geofenceDao(): GeofenceDao
    abstract fun visitDao(): VisitDao
    abstract fun pendingVisitDao(): PendingVisitDao
}

object DatabaseProvider {
    @Volatile
    private var instance: AppDatabase? = null

    fun get(context: Context): AppDatabase {
        return instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "geofence_db"
            ).build().also { instance = it }
        }
    }
}
