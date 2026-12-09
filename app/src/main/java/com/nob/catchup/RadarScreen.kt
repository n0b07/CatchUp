package com.nob.catchup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun RadarScreen(radarViewModel: RadarViewModel = viewModel()) {
    val location by radarViewModel.location.collectAsStateWithLifecycle()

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

            RadarView(distance, bearing, Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))
            Text("Latitude: %.6f".format(here.latitude))
            Text("Longitude: %.6f".format(here.longitude))
            Text("Accuracy: ±%.0f m".format(here.accuracy))

            Spacer(Modifier.height(24.dp))
            Text("Prey: ${Prey.NAME}")
            Text("Distance: ${formatDistance(distance)}")
            Text("Direction: ${GeoMath.compassDirection(bearing)} (%.0f°)".format(bearing))
        }
    }
}

fun formatDistance(meters: Double): String =
    if (meters < 1000) "%.0f m".format(meters) else "%.2f km".format(meters / 1000)
