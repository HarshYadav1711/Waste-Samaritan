package com.geofence.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.geofence.app.data.database.DatabaseProvider
import com.geofence.app.domain.model.Geofence
import com.geofence.app.domain.repository.GeofenceRepositoryImpl
import com.geofence.app.location.GeofenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MapViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DatabaseProvider.get(application)
    private val repository = GeofenceRepositoryImpl(db.geofenceDao(), db.visitDao())
    private val geofenceManager = GeofenceManager(application)

    private val _geofences = MutableStateFlow<List<Geofence>>(emptyList())
    val geofences: StateFlow<List<Geofence>> = _geofences.asStateFlow()

    private val _pendingAdd = MutableStateFlow<PendingAdd?>(null)
    val pendingAdd: StateFlow<PendingAdd?> = _pendingAdd.asStateFlow()

    private val _tapToAddMode = MutableStateFlow(false)
    val tapToAddMode: StateFlow<Boolean> = _tapToAddMode.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllGeofences().collect { list ->
                _geofences.update { list }
                withContext(Dispatchers.IO) {
                    try {
                        geofenceManager.registerGeofences(list)
                    } catch (_: Exception) { }
                }
            }
        }
    }

    /** Call when user taps the map. Returns true if the tap was consumed (dialog shown). */
    fun onMapTap(latitude: Double, longitude: Double): Boolean {
        if (_tapToAddMode.value) {
            _tapToAddMode.update { false }
            _pendingAdd.update { PendingAdd(latitude, longitude) }
            return true
        }
        return false
    }

    fun startTapToAddMode() {
        _tapToAddMode.update { true }
    }

    fun cancelTapToAddMode() {
        _tapToAddMode.update { false }
    }

    fun confirmAddGeofence(name: String, radius: Float) {
        val pending = _pendingAdd.value ?: return
        viewModelScope.launch {
            try {
                val id = repository.addGeofence(name, pending.latitude, pending.longitude, radius)
                val geofence = repository.getGeofenceById(id) ?: return@launch
                geofenceManager.registerSingleGeofence(geofence)
                _pendingAdd.update { null }
            } catch (e: Exception) {
                _error.update { e.message ?: "Failed to add geofence" }
            }
        }
    }

    fun dismissAddDialog() {
        _pendingAdd.update { null }
        _tapToAddMode.update { false }
    }

    fun clearError() {
        _error.update { null }
    }

    data class PendingAdd(val latitude: Double, val longitude: Double)
}
