package de.gebetszeiten.hamburg.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.gebetszeiten.hamburg.BuildConfig
import de.gebetszeiten.hamburg.R
import de.gebetszeiten.hamburg.calculation.HamburgPrayerCalculator
import de.gebetszeiten.hamburg.ui.components.highLatitudeRuleNameRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val calc = state.settings.calculation
    val ruleLabel = stringResource(highLatitudeRuleNameRes(calc.highLatitudeRule))
    val zoneLabel = state.location?.zoneId ?: "—"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.settings_about)) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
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
                AboutInfoCard(
                    title = stringResource(R.string.app_name),
                    body = stringResource(R.string.about_general_body)
                )

                TextButton(
                    onClick = { uriHandler.openUri("https://github.com/ch7amada") },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(R.string.about_open_github))
                }

                AboutInfoCard(
                    title = stringResource(R.string.about_method_card_title),
                    body = stringResource(
                        R.string.about_method_card_body,
                        HamburgPrayerCalculator.FAJR,
                        HamburgPrayerCalculator.MAGHRIB,
                        HamburgPrayerCalculator.ISHA,
                        HamburgPrayerCalculator.HORIZON,
                        HamburgPrayerCalculator.VERSION,
                        ruleLabel,
                        zoneLabel
                    )
                )

                AboutInfoCard(
                    title = stringResource(R.string.about_disclaimer_title),
                    body = stringResource(R.string.about_disclaimer_body)
                )

                AboutInfoCard(
                    title = stringResource(R.string.about_privacy_title),
                    body = stringResource(R.string.about_privacy_body)
                )

                AboutInfoCard(
                    title = stringResource(R.string.about_version_title),
                    body = stringResource(
                        R.string.about_version_body,
                        BuildConfig.VERSION_NAME,
                        HamburgPrayerCalculator.VERSION
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AboutInfoCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
