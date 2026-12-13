package de.gebetszeiten.hamburg

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.gebetszeiten.hamburg.data.AppSettings
import de.gebetszeiten.hamburg.navigation.AppNavHost
import de.gebetszeiten.hamburg.ui.theme.GebetszeitenTheme
import kotlinx.coroutines.flow.first

class MainActivity : AppCompatActivity() {

    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appContainer = AppContainer(applicationContext)

        setContent {
            val settings by appContainer.settingsRepository.settingsFlow
                .collectAsStateWithLifecycle(initialValue = AppSettings())

            var initialLocationLoaded by rememberSaveable { mutableStateOf(false) }
            var hasInitialLocation by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                hasInitialLocation = appContainer.locationRepository.locationFlow.first() != null
                initialLocationLoaded = true
            }

            GebetszeitenTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (!initialLocationLoaded) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        AppNavHost(
                            container = appContainer,
                            hasSavedLocation = hasInitialLocation
                        )
                    }
                }
            }
        }
    }
}
