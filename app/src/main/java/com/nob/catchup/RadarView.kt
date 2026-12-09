package com.nob.catchup

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

const val RADAR_RANGE_M = 1000.0
val RADAR_RINGS_M = listOf(100.0, 500.0, 1000.0)

fun radarFraction(meters: Double): Float =
    sqrt(meters.coerceIn(0.0, RADAR_RANGE_M) / RADAR_RANGE_M).toFloat()

@Composable
fun RadarView(
    preyDistanceM: Double,
    preyBearingDeg: Double,
    headingDeg: Float?,
    preyColor: Color,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val meColor = MaterialTheme.colorScheme.onSurface

    Canvas(modifier = modifier.aspectRatio(1f)) {
        val radius = size.minDimension / 2
        val stroke = Stroke(width = 2.dp.toPx())

        RADAR_RINGS_M.forEach { ring ->
            drawCircle(lineColor.copy(alpha = 0.5f), radius * radarFraction(ring), center, style = stroke)
        }

        drawLine(lineColor.copy(alpha = 0.25f), Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), 1.dp.toPx())
        drawLine(lineColor.copy(alpha = 0.25f), Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 1.dp.toPx())

        drawCircle(meColor, 7.dp.toPx(), center)

        val turn = (headingDeg ?: 0f).toDouble()

        val north = Math.toRadians(-turn)
        val northPosition = Offset(
            x = center.x + radius * sin(north).toFloat(),
            y = center.y - radius * cos(north).toFloat()
        )
        drawCircle(lineColor, 6.dp.toPx(), northPosition)

        val preyRadius = radius * radarFraction(preyDistanceM)
        val angle = Math.toRadians(preyBearingDeg - turn)
        val preyPosition = Offset(
            x = center.x + preyRadius * sin(angle).toFloat(),
            y = center.y - preyRadius * cos(angle).toFloat()
        )
        drawCircle(preyColor, 9.dp.toPx(), preyPosition)
    }
}
