package com.geofence.app.ui.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.geofence.app.domain.model.Geofence
import com.geofence.app.viewmodel.MapViewModel
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression.*
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.GeoJsonOptions
import org.json.JSONObject
import org.json.JSONArray
import android.graphics.PointF
import android.view.MotionEvent
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val GEOFENCES_SOURCE_ID = "geofences-source"
private const val GEOFENCES_CIRCLE_LAYER_ID = "geofences-circles"
private const val GEOFENCES_SYMBOL_LAYER_ID = "geofences-symbols"
private const val OSM_RASTER_LAYER_ID = "osm-raster-layer"
private const val WORLD_ZOOM = 1.5
private const val GEOFENCE_ZOOM = 14.0
private const val METERS_TO_PIXELS_ZOOM_16 = 2.8

@Composable
fun MapScreen(
    viewModel: MapViewModel,
    modifier: Modifier = Modifier
) {
    val geofences by viewModel.geofences.collectAsState()
    val pendingAdd by viewModel.pendingAdd.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    onCreate(null)
                    onStart()
                    onResume()
                    var lastDownX = 0f
                    var lastDownY = 0f
                    var lastDownTime = 0L
                    getMapAsync { map ->
                        map.addOnMapClickListener { point ->
                            viewModel.onMapTap(point.latitude, point.longitude)
                        }
                        map.setStyle(Style.Builder().fromUri("asset://maplibre_osm_style.json")) { style ->
                            map.addOnMapClickListener { point ->
                                viewModel.onMapTap(point.latitude, point.longitude)
                            }
                            // Fallback: handle tap via touch so taps work even if map click doesn't fire
                            setOnTouchListener { _, event ->
                                when (event.action) {
                                    MotionEvent.ACTION_DOWN -> {
                                        lastDownX = event.x
                                        lastDownY = event.y
                                        lastDownTime = System.currentTimeMillis()
                                        false
                                    }
                                    MotionEvent.ACTION_UP -> {
                                        if (abs(event.x - lastDownX) < 50 && abs(event.y - lastDownY) < 50 &&
                                            System.currentTimeMillis() - lastDownTime < 400) {
                                            try {
                                                val latLng = map.projection.fromScreenLocation(PointF(event.x, event.y))
                                                viewModel.onMapTap(latLng.latitude, latLng.longitude)
                                            } catch (_: Exception) { }
                                        }
                                        false
                                    }
                                    else -> false
                                }
                            }
                            updateGeofencesLayers(style, geofences)
                        }
                        val target = if (geofences.isNotEmpty()) {
                            val first = geofences.first()
                            LatLng(first.latitude, first.longitude)
                        } else {
                            LatLng(0.0, 0.0)
                        }
                        val zoom = if (geofences.isNotEmpty()) GEOFENCE_ZOOM else WORLD_ZOOM
                        map.cameraPosition = CameraPosition.Builder().target(target).zoom(zoom).build()
                    }
                }
            },
            update = { mapView ->
                mapView.getMapAsync { map ->
                    map.getStyle { style ->
                        if (style != null) {
                            updateGeofencesLayers(style, geofences)
                        }
                    }
                }
            }
        )

        FloatingActionButton(
            onClick = {
                viewModel.startTapToAddMode()
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "Tap on the map where you want to add a geofence",
                        duration = SnackbarDuration.Short
                    )
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add geofence")
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp)
        )
    }

    pendingAdd?.let { add ->
        AddGeofenceDialog(
            latitude = add.latitude,
            longitude = add.longitude,
            onConfirm = { name, radius ->
                viewModel.confirmAddGeofence(name, radius)
            },
            onDismiss = viewModel::dismissAddDialog
        )
    }
}

private fun updateGeofencesLayers(style: Style, geofences: List<Geofence>) {
    style.getLayer(GEOFENCES_SYMBOL_LAYER_ID)?.let { style.removeLayer(it) }
    style.getLayer(GEOFENCES_CIRCLE_LAYER_ID)?.let { style.removeLayer(it) }
    style.getSource(GEOFENCES_SOURCE_ID)?.let { style.removeSource(it) }

    if (geofences.isEmpty()) return

    val features = JSONArray()
    for (g in geofences) {
        val radiusPixels = (g.radius * METERS_TO_PIXELS_ZOOM_16).toFloat()
        val geom = JSONObject().apply {
            put("type", "Point")
            put("coordinates", JSONArray().apply {
                put(g.longitude)
                put(g.latitude)
            })
        }
        val props = JSONObject().apply {
            put("id", g.id)
            put("name", g.name)
            put("radiusPixels", radiusPixels.toDouble())
        }
        val feature = JSONObject().apply {
            put("type", "Feature")
            put("geometry", geom)
            put("properties", props)
        }
        features.put(feature)
    }
    val fc = JSONObject().apply {
        put("type", "FeatureCollection")
        put("features", features)
    }

    val source = GeoJsonSource(GEOFENCES_SOURCE_ID, fc.toString(), GeoJsonOptions())
    style.addSource(source)

    val circleLayer = CircleLayer(GEOFENCES_CIRCLE_LAYER_ID, GEOFENCES_SOURCE_ID).apply {
        setProperties(
            org.maplibre.android.style.layers.PropertyFactory.circleColor(0x440000FF.toInt()),
            org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor(0xFF0000FF.toInt()),
            org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth(2f),
            org.maplibre.android.style.layers.PropertyFactory.circleRadius(get("radiusPixels"))
        )
    }
    style.addLayerAbove(circleLayer, OSM_RASTER_LAYER_ID)

    val symbolLayer = SymbolLayer(GEOFENCES_SYMBOL_LAYER_ID, GEOFENCES_SOURCE_ID).apply {
        setProperties(
            org.maplibre.android.style.layers.PropertyFactory.textField(get("name")),
            org.maplibre.android.style.layers.PropertyFactory.textSize(12f),
            org.maplibre.android.style.layers.PropertyFactory.textOffset(arrayOf(0f, 1.5f))
        )
    }
    style.addLayerAbove(symbolLayer, GEOFENCES_CIRCLE_LAYER_ID)
}
