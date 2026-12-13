package de.gebetszeiten.hamburg.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import de.gebetszeiten.hamburg.AppContainer
import de.gebetszeiten.hamburg.R
import de.gebetszeiten.hamburg.ui.calendar.CalendarScreen
import de.gebetszeiten.hamburg.ui.calendar.CalendarViewModel
import de.gebetszeiten.hamburg.ui.location.LocationScreen
import de.gebetszeiten.hamburg.ui.location.LocationViewModel
import de.gebetszeiten.hamburg.ui.qibla.QiblaScreen
import de.gebetszeiten.hamburg.ui.qibla.QiblaViewModel
import de.gebetszeiten.hamburg.ui.settings.AboutScreen
import de.gebetszeiten.hamburg.ui.settings.AppearanceScreen
import de.gebetszeiten.hamburg.ui.settings.CalculationSettingsScreen
import de.gebetszeiten.hamburg.ui.settings.LanguageScreen
import de.gebetszeiten.hamburg.ui.settings.SettingsScreen
import de.gebetszeiten.hamburg.ui.settings.SettingsViewModel
import de.gebetszeiten.hamburg.ui.today.TodayScreen
import de.gebetszeiten.hamburg.ui.today.TodayViewModel
import kotlinx.serialization.Serializable

// Typed top-level navigation routes (strictly 4 main destinations)
@Serializable
data object TodayRoute

@Serializable
data object CalendarRoute

@Serializable
data object QiblaRoute

@Serializable
data object SettingsRoute

// Typed sub-page routes
@Serializable
data class LocationRoute(val isInitialSetup: Boolean = false)

@Serializable
data object CalculationSettingsRoute

@Serializable
data object AppearanceRoute

@Serializable
data object LanguageRoute

@Serializable
data object AboutRoute

private data class TopLevelDestination(
    val route: Any,
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TopLevelDestinations = listOf(
    TopLevelDestination(
        route = TodayRoute,
        labelRes = R.string.nav_today,
        selectedIcon = Icons.Rounded.Schedule,
        unselectedIcon = Icons.Outlined.Schedule
    ),
    TopLevelDestination(
        route = CalendarRoute,
        labelRes = R.string.nav_calendar,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth
    ),
    TopLevelDestination(
        route = QiblaRoute,
        labelRes = R.string.nav_qibla,
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore
    ),
    TopLevelDestination(
        route = SettingsRoute,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)

private fun NavDestination?.isTopLevel(): Boolean {
    if (this == null) return false
    return TopLevelDestinations.any { dest ->
        hierarchy.any { it.hasRoute(dest.route::class) }
    }
}

@Composable
fun AppNavHost(
    container: AppContainer,
    hasSavedLocation: Boolean,
    modifier: Modifier = Modifier
) {
    var needsInitialSetup by rememberSaveable { mutableStateOf(!hasSavedLocation) }
    if (hasSavedLocation && needsInitialSetup) {
        needsInitialSetup = false
    }

    if (needsInitialSetup) {
        val locationViewModel: LocationViewModel = viewModel(factory = container.viewModelFactory)
        LocationScreen(
            viewModel = locationViewModel,
            isInitialSetup = true,
            onNavigateBack = {},
            onLocationSaved = { needsInitialSetup = false },
            modifier = modifier
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showMainNavigation = currentDestination.isTopLevel()

    val windowWidthDp = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp()
    }
    val useNavigationRail = windowWidthDp >= 600.dp

    // Shared activity-scoped ViewModels so tab state survives switching & date jump from Calendar
    val todayViewModel: TodayViewModel = viewModel(factory = container.viewModelFactory)
    val calendarViewModel: CalendarViewModel = viewModel(factory = container.viewModelFactory)
    val qiblaViewModel: QiblaViewModel = viewModel(factory = container.viewModelFactory)
    val settingsViewModel: SettingsViewModel = viewModel(factory = container.viewModelFactory)

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = route != TodayRoute
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showMainNavigation && !useNavigationRail) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 0.dp
                ) {
                    TopLevelDestinations.forEach { dest ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.hasRoute(dest.route::class)
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = {
                                Text(text = stringResource(dest.labelRes), maxLines = 1)
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showMainNavigation && useNavigationRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    TopLevelDestinations.forEach { dest ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.hasRoute(dest.route::class)
                        } == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = {
                                Text(text = stringResource(dest.labelRes), maxLines = 1)
                            }
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                NavHost(
                    navController = navController,
                    startDestination = TodayRoute,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable<TodayRoute> {
                        TodayScreen(
                            viewModel = todayViewModel,
                            onOpenLocation = {
                                navController.navigate(LocationRoute(isInitialSetup = false))
                            }
                        )
                    }

                    composable<CalendarRoute> {
                        CalendarScreen(
                            viewModel = calendarViewModel,
                            onOpenDateInToday = { date ->
                                todayViewModel.selectDate(date)
                                navigateTopLevel(TodayRoute)
                            },
                            onOpenLocation = {
                                navController.navigate(LocationRoute(isInitialSetup = false))
                            }
                        )
                    }

                    composable<QiblaRoute> {
                        QiblaScreen(
                            viewModel = qiblaViewModel,
                            onOpenLocation = {
                                navController.navigate(LocationRoute(isInitialSetup = false))
                            }
                        )
                    }

                    composable<SettingsRoute> {
                        SettingsScreen(
                            viewModel = settingsViewModel,
                            onOpenLocation = {
                                navController.navigate(LocationRoute(isInitialSetup = false))
                            },
                            onOpenCalculation = {
                                navController.navigate(CalculationSettingsRoute)
                            },
                            onOpenAppearance = {
                                navController.navigate(AppearanceRoute)
                            },
                            onOpenLanguage = {
                                navController.navigate(LanguageRoute)
                            },
                            onOpenAbout = {
                                navController.navigate(AboutRoute)
                            }
                        )
                    }

                    composable<LocationRoute> { entry ->
                        val route = entry.toRoute<LocationRoute>()
                        val locationViewModel: LocationViewModel = viewModel(
                            factory = container.viewModelFactory
                        )
                        LocationScreen(
                            viewModel = locationViewModel,
                            isInitialSetup = route.isInitialSetup,
                            onNavigateBack = { navController.popBackStack() },
                            onLocationSaved = {
                                if (route.isInitialSetup) {
                                    navController.navigate(TodayRoute) {
                                        popUpTo<LocationRoute> { inclusive = true }
                                        launchSingleTop = true
                                    }
                                } else {
                                    navController.popBackStack()
                                }
                            }
                        )
                    }

                    composable<CalculationSettingsRoute> {
                        CalculationSettingsScreen(
                            viewModel = settingsViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable<AppearanceRoute> {
                        AppearanceScreen(
                            viewModel = settingsViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable<LanguageRoute> {
                        LanguageScreen(
                            viewModel = settingsViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable<AboutRoute> {
                        AboutScreen(
                            viewModel = settingsViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
