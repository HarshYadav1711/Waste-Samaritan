package com.geofence.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.geofence.app.data.database.DatabaseProvider
import com.geofence.app.domain.model.Geofence
import com.geofence.app.domain.repository.GeofenceRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GeofenceListViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DatabaseProvider.get(application)
    private val repository = GeofenceRepositoryImpl(db.geofenceDao(), db.visitDao())

    private val _geofences = MutableStateFlow<List<Geofence>>(emptyList())
    val geofences: StateFlow<List<Geofence>> = _geofences.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllGeofences().collect { list ->
                _geofences.update { list }
            }
        }
    }
}
