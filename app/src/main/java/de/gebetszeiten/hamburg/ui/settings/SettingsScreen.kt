package de.gebetszeiten.hamburg.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.gebetszeiten.hamburg.R
import de.gebetszeiten.hamburg.data.AppLanguage
import de.gebetszeiten.hamburg.data.ThemeMode
import de.gebetszeiten.hamburg.ui.components.highLatitudeRuleNameRes
import de.gebetszeiten.hamburg.ui.theme.SegmentedListShapes

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenLocation: () -> Unit,
    onOpenCalculation: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val themeLabel = stringResource(
        when (state.settings.themeMode) {
            ThemeMode.SYSTEM -> R.string.theme_system
            ThemeMode.LIGHT -> R.string.theme_light
            ThemeMode.DARK -> R.string.theme_dark
        }
    )
    val languageLabel = stringResource(
        when (state.settings.language) {
            AppLanguage.SYSTEM -> R.string.language_system
            AppLanguage.GERMAN -> R.string.language_german
            AppLanguage.ENGLISH -> R.string.language_english
            AppLanguage.ARABIC -> R.string.language_arabic
        }
    )
    val ruleLabel = stringResource(highLatitudeRuleNameRes(state.settings.calculation.highLatitudeRule))
    val locationSubtitle = state.location?.let { "${it.displayTitle} · ${it.zoneId}" }
        ?: stringResource(R.string.settings_location_unset)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.nav_settings),
                style = MaterialTheme.typography.headlineMedium
            )

            // Group 1: Location & Calculation
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsMenuRow(
                    icon = Icons.Rounded.LocationOn,
                    title = stringResource(R.string.settings_location),
                    subtitle = locationSubtitle,
                    shape = SegmentedListShapes.Top,
                    onClick = onOpenLocation
                )
                SettingsMenuRow(
                    icon = Icons.Rounded.Calculate,
                    title = stringResource(R.string.settings_calculation),
                    subtitle = stringResource(R.string.settings_calculation_summary, ruleLabel),
                    shape = SegmentedListShapes.Bottom,
                    onClick = onOpenCalculation
                )
            }

            // Group 2: Appearance & Language
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsMenuRow(
                    icon = Icons.Rounded.Palette,
                    title = stringResource(R.string.settings_appearance),
                    subtitle = themeLabel,
                    shape = SegmentedListShapes.Top,
                    onClick = onOpenAppearance
                )
                SettingsMenuRow(
                    icon = Icons.Rounded.Language,
                    title = stringResource(R.string.settings_language),
                    subtitle = languageLabel,
                    shape = SegmentedListShapes.Bottom,
                    onClick = onOpenLanguage
                )
            }

            // Group 3: About & Transparency
            SettingsMenuRow(
                icon = Icons.Rounded.Info,
                title = stringResource(R.string.settings_about),
                subtitle = stringResource(R.string.settings_about_summary),
                shape = SegmentedListShapes.Single,
                onClick = onOpenAbout
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    shape: Shape,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .sizeIn(minHeight = 72.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(44.dp)
                        .padding(11.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
