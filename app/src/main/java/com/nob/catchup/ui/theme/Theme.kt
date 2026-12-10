package com.nob.catchup.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CatchUpColors = darkColorScheme(
    primary = TargetRed,
    onPrimary = Color.White,
    secondary = Chalk,
    onSecondary = Night,
    background = Night,
    onBackground = Chalk,
    surface = Night,
    onSurface = Chalk,
    surfaceVariant = NightRaised,
    onSurfaceVariant = ChalkQuiet,
    outline = Edge,
    error = TargetRed,
    onError = Color.White
)

@Composable
fun CatchUpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CatchUpColors,
        typography = Typography,
        content = content
    )
}
