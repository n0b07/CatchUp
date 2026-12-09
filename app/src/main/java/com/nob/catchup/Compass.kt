package com.nob.catchup

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

fun headingUpdates(context: Context): Flow<Float> = callbackFlow {
    val sensorManager = context.getSystemService(SensorManager::class.java)
    val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    if (sensor == null) {
        close()
        return@callbackFlow
    }

    val rotation = FloatArray(9)
    val orientation = FloatArray(3)
    val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            SensorManager.getRotationMatrixFromVector(rotation, event.values)
            SensorManager.getOrientation(rotation, orientation)
            val degrees = Math.toDegrees(orientation[0].toDouble()).toFloat()
            trySend((degrees + 360) % 360)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
    awaitClose { sensorManager.unregisterListener(listener) }
}

class HeadingSmoother(private val alpha: Double) {
    private var x: Double? = null
    private var y: Double? = null

    fun add(degrees: Float): Float {
        val angle = Math.toRadians(degrees.toDouble())
        val newX = cos(angle)
        val newY = sin(angle)
        val smoothX = x?.let { it + alpha * (newX - it) } ?: newX
        val smoothY = y?.let { it + alpha * (newY - it) } ?: newY
        x = smoothX
        y = smoothY
        return ((Math.toDegrees(atan2(smoothY, smoothX)) + 360) % 360).toFloat()
    }
}

fun angleDifference(a: Float, b: Float): Float {
    val difference = abs(a - b) % 360
    return if (difference > 180) 360 - difference else difference
}

fun Flow<Float>.smoothedHeading(alpha: Double, deadZoneDeg: Float): Flow<Float> = flow {
    val smoother = HeadingSmoother(alpha)
    var shown: Float? = null
    collect { reading ->
        val next = smoother.add(reading)
        val last = shown
        if (last == null || angleDifference(last, next) >= deadZoneDeg) {
            shown = next
            emit(next)
        }
    }
}
