package com.nob.catchup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
            Text("Latitude: %.6f".format(here.latitude))
            Text("Longitude: %.6f".format(here.longitude))
            Text("Accuracy: ±%.0f m".format(here.accuracy))
        }
    }
}
