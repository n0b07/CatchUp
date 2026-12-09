package com.nob.catchup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun RadarScreen(radarViewModel: RadarViewModel = viewModel()) {
    val location by radarViewModel.location.collectAsStateWithLifecycle()
    val heading by radarViewModel.heading.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val here = location
        if (here == null) {
            Text("Waiting for GPS…")
        } else {
            val distance = GeoMath.distanceMeters(here.latitude, here.longitude, Prey.LATITUDE, Prey.LONGITUDE)
            val bearing = GeoMath.bearingDegrees(here.latitude, here.longitude, Prey.LATITUDE, Prey.LONGITUDE)

            Text("Hunting: ${Prey.NAME}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))

            val zone = Zone.forDistance(distance)
            val color = zoneColor(zone)

            RadarView(distance, bearing, heading, color, Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))

            Text(zone.label, style = MaterialTheme.typography.headlineLarge, color = color, fontWeight = FontWeight.Bold)
            Text(formatDistance(distance), style = MaterialTheme.typography.displaySmall)
            Text(
                "${GeoMath.compassDirection(bearing)} (%.0f°)".format(bearing),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(16.dp))

            HuntButton()
            Spacer(Modifier.height(16.dp))

            val small = MaterialTheme.typography.bodySmall
            val quiet = MaterialTheme.colorScheme.onSurfaceVariant
            Text("You: %.6f, %.6f".format(here.latitude, here.longitude), style = small, color = quiet)
            Text("GPS accuracy ±%.0f m".format(here.accuracy), style = small, color = quiet)
            Text(
                heading?.let { "Phone facing %.0f°".format(it) } ?: "No compass: north is up",
                style = small,
                color = quiet
            )
        }
    }
}

fun zoneColor(zone: Zone): Color = when (zone) {
    Zone.Hot -> Color(0xFFE53935)
    Zone.Warm -> Color(0xFFFB8C00)
    Zone.Cold -> Color(0xFF1E88E5)
}

fun formatDistance(meters: Double): String =
    if (meters < 1000) "%.0f m".format(meters) else "%.2f km".format(meters / 1000)
