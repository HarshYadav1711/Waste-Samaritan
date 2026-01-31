package com.geofence.app.ui.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.TextFieldValue

@Composable
fun AddGeofenceDialog(
    latitude: Double,
    longitude: Double,
    onConfirm: (name: String, radius: Float) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(TextFieldValue("")) }
    var radius by remember { mutableFloatStateOf(25f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add geofence") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Location name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text("Radius: ${radius.toInt()} m")
                Slider(
                    value = radius,
                    onValueChange = { radius = it },
                    valueRange = 10f..50f,
                    steps = 39,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Position: %.5f, %.5f".format(latitude, longitude),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val n = name.text.trim()
                    if (n.isNotEmpty()) onConfirm(n, radius)
                },
                enabled = name.text.trim().isNotEmpty()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
