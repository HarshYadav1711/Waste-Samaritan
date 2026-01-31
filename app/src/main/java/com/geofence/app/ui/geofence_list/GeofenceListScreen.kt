package com.geofence.app.ui.geofence_list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.geofence.app.domain.model.Geofence
import com.geofence.app.viewmodel.GeofenceListViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dateFormat = SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())

@Composable
fun GeofenceListScreen(
    viewModel: GeofenceListViewModel,
    modifier: Modifier = Modifier
) {
    val geofences by viewModel.geofences.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
    ) {
        items(geofences, key = { it.id }) { geofence ->
            GeofenceItem(geofence = geofence)
        }
    }
}

@Composable
private fun GeofenceItem(
    geofence: Geofence,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = geofence.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Lat: %.5f".format(geofence.latitude),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Lon: %.5f".format(geofence.longitude),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Radius: %d m".format(geofence.radius.toInt()),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Created: %s".format(dateFormat.format(Date(geofence.createdAt))),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}
