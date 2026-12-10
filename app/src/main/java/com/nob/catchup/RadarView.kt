package com.nob.catchup

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val lineColor = MaterialTheme.colorScheme.onSurface
    val meColor = MaterialTheme.colorScheme.onSurface
    val labelColor = MaterialTheme.colorScheme.onSurface
    val northColor = Color(0xFFE53935)
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.aspectRatio(1f)) {
        val outer = size.minDimension / 2
        val radius = outer * 0.64f
        val stroke = Stroke(width = 2.dp.toPx())
        val turn = (headingDeg ?: 0f).toDouble()

        fun at(degrees: Double, distance: Float): Offset {
            val angle = Math.toRadians(degrees - turn)
            return Offset(
                x = center.x + distance * sin(angle).toFloat(),
                y = center.y - distance * cos(angle).toFloat()
            )
        }

        RADAR_RINGS_M.forEach { ring ->
            drawCircle(lineColor.copy(alpha = 0.5f), radius * radarFraction(ring), center, style = stroke)
        }

        drawLine(lineColor.copy(alpha = 0.25f), Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), 1.dp.toPx())
        drawLine(lineColor.copy(alpha = 0.25f), Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 1.dp.toPx())

        for (degrees in 0 until 360 step 10) {
            val long = degrees % 30 == 0
            val start = outer * (if (long) 0.70f else 0.74f)
            val end = outer * 0.80f
            val width = (if (long) 2.5.dp else 1.2.dp).toPx()
            drawLine(labelColor, at(degrees.toDouble(), start), at(degrees.toDouble(), end), width)
        }

        for (degrees in 0 until 360 step 30) {
            val label = when (degrees) {
                0 -> "N"
                90 -> "E"
                180 -> "S"
                270 -> "W"
                else -> degrees.toString()
            }
            val cardinal = degrees % 90 == 0
            val style = TextStyle(
                color = if (degrees == 0) northColor else labelColor,
                fontSize = if (cardinal) 20.sp else 13.sp,
                fontWeight = if (cardinal) FontWeight.Bold else FontWeight.Medium
            )
            val text = textMeasurer.measure(label, style)
            val spot = at(degrees.toDouble(), outer * 0.90f)
            drawText(text, topLeft = Offset(spot.x - text.size.width / 2f, spot.y - text.size.height / 2f))
        }

        val tip = outer * 0.695f
        val base = outer * 0.65f
        val half = 7.dp.toPx()
        val facing = Path().apply {
            moveTo(center.x, center.y - tip)
            lineTo(center.x - half, center.y - base)
            lineTo(center.x + half, center.y - base)
            close()
        }
        drawPath(facing, labelColor)

        drawCircle(meColor, 7.dp.toPx(), center)

        val preyPosition = at(preyBearingDeg, radius * radarFraction(preyDistanceM))
        drawCircle(preyColor, 9.dp.toPx(), preyPosition)
    }
}
