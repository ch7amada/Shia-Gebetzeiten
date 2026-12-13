package de.gebetszeiten.hamburg.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import de.gebetszeiten.hamburg.ui.theme.LocalReducedMotion

/**
 * Calm Material 3 Expressive wavy progress indicator for the current prayer interval.
 * Uses zero continuous wave drift (no permanent decorative animation) and flattens amplitude
 * completely when system reduced-motion is enabled.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PrayerProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    trackColor: Color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.22f)
) {
    val reducedMotion = LocalReducedMotion.current
    val clamped = progress.coerceIn(0f, 1f)

    LinearWavyProgressIndicator(
        progress = { clamped },
        modifier = modifier.fillMaxWidth(),
        color = color,
        trackColor = trackColor,
        amplitude = { if (reducedMotion) 0f else 1f },
        waveSpeed = 0.dp
    )
}
