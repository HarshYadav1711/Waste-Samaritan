package com.geofence.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.geofence.app.location.LocationPermissionManager
import com.geofence.app.ui.geofence_list.GeofenceListScreen
import com.geofence.app.ui.map.MapScreen
import com.geofence.app.ui.visit_history.VisitHistoryScreen
import com.geofence.app.viewmodel.GeofenceListViewModel
import com.geofence.app.viewmodel.MapViewModel
import com.geofence.app.viewmodel.VisitHistoryViewModel

class MainActivity : ComponentActivity() {

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val fine = result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (fine && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            requestBackgroundLocation()
        }
    }

    private val backgroundLocationLauncher = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    } else null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GeofenceApp(onRequestPermissions = { requestLocationPermissions() })
        }
    }

    private fun requestLocationPermissions() {
        val hasFine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (!hasFine) {
            val perms = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                perms.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            locationPermissionLauncher.launch(perms.toTypedArray())
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            requestBackgroundLocation()
        }
    }

    private fun requestBackgroundLocation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val hasBg = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
            if (!hasBg) {
                backgroundLocationLauncher?.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            }
        }
    }
}

@Composable
private fun GeofenceApp(onRequestPermissions: () -> Unit) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "map"

    LaunchedEffect(Unit) {
        if (!LocationPermissionManager.hasAllLocationPermissions(context)) {
            onRequestPermissions()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == "map",
                    onClick = { navController.navigate("map") { launchSingleTop = true } },
                    icon = { Icon(Icons.Filled.Map, contentDescription = "Map") },
                    label = { Text("Map") }
                )
                NavigationBarItem(
                    selected = currentRoute == "geofence_list",
                    onClick = { navController.navigate("geofence_list") { launchSingleTop = true } },
                    icon = { Icon(Icons.Filled.List, contentDescription = "Geofences") },
                    label = { Text("Geofences") }
                )
                NavigationBarItem(
                    selected = currentRoute == "visit_history",
                    onClick = { navController.navigate("visit_history") { launchSingleTop = true } },
                    icon = { Icon(Icons.Filled.History, contentDescription = "History") },
                    label = { Text("History") }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "map",
            modifier = Modifier.padding(padding)
        ) {
            composable("map") {
                val mapViewModel: MapViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return MapViewModel(context.applicationContext as android.app.Application) as T
                        }
                    }
                )
                MapScreen(viewModel = mapViewModel)
            }
            composable("geofence_list") {
                val listViewModel: GeofenceListViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return GeofenceListViewModel(context.applicationContext as android.app.Application) as T
                        }
                    }
                )
                GeofenceListScreen(viewModel = listViewModel)
            }
            composable("visit_history") {
                val historyViewModel: VisitHistoryViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return VisitHistoryViewModel(context.applicationContext as android.app.Application) as T
                        }
                    }
                )
                VisitHistoryScreen(viewModel = historyViewModel)
            }
        }
    }
}
