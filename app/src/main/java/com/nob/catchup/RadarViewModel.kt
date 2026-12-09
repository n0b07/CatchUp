package com.nob.catchup

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class RadarViewModel(application: Application) : AndroidViewModel(application) {
    val location: StateFlow<Location?> = locationUpdates(application)
        .smoothed(4)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    //5 seconds otherwise it'll shut off every time we switch to potrait/landscape

    val heading: StateFlow<Float?> = headingUpdates(application)
        .smoothedHeading(alpha = 0.15, deadZoneDeg = 2f)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
