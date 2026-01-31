package com.geofence.app.ui.visit_history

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
import com.geofence.app.domain.model.Visit
import com.geofence.app.viewmodel.VisitHistoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
private val visitDateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

@Composable
fun VisitHistoryScreen(
    viewModel: VisitHistoryViewModel,
    modifier: Modifier = Modifier
) {
    val visits by viewModel.visits.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
    ) {
        items(visits, key = { it.id }) { visit ->
            VisitItem(visit = visit)
        }
    }
}

@Composable
private fun VisitItem(
    visit: Visit,
    modifier: Modifier = Modifier
) {
    val durationStr = formatDuration(visit.durationMillis)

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
                text = visit.geofenceName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Date: %s".format(visitDateFormat.format(Date(visit.visitDate))),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Entry: %s".format(timeFormat.format(Date(visit.entryTime))),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Exit: %s".format(timeFormat.format(Date(visit.exitTime))),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Duration: %s".format(durationStr),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun formatDuration(millis: Long): String {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(millis)
    val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60
    return if (minutes > 0) {
        "%d min %d sec".format(minutes, seconds)
    } else {
        "%d sec".format(seconds)
    }
}
