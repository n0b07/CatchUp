package com.nob.catchup

import android.location.Location
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class LatLon(val latitude: Double, val longitude: Double)

class MovingAverage(private val size: Int) {
    private val window = ArrayDeque<LatLon>()

    fun add(point: LatLon): LatLon {
        window.addLast(point)
        if (window.size > size) window.removeFirst()
        return LatLon(
            window.map { it.latitude }.average(),
            window.map { it.longitude }.average()
        )
    }
}

fun Flow<Location>.smoothed(size: Int): Flow<Location> = flow {
    val average = MovingAverage(size)
    collect { raw ->
        val point = average.add(LatLon(raw.latitude, raw.longitude))
        emit(Location(raw).apply {
            latitude = point.latitude
            longitude = point.longitude
        })
    }
}
