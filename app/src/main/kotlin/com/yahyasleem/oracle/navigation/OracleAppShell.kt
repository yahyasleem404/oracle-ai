package com.yahyasleem.oracle.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yahyasleem.oracle.feature.screens.CoreScreen
import com.yahyasleem.oracle.feature.screens.HomeScreen
import com.yahyasleem.oracle.feature.screens.SystemsScreen
import com.yahyasleem.oracle.feature.screens.TerminalScreen
import com.yahyasleem.oracle.ui.designsystem.OracleTheme

/** Short, restrained cross-fade; navigation never waits on animation. */
private const val NavigationFadeMillis = 150

/**
 * Single navigation host for all four top-level destinations.
 *
 * The selected destination is derived from the NavController's current back
 * stack entry, so the host is the only source of truth for both adaptive
 * navigation controls.
 */
@Composable
fun OracleAppShell(
    widthSizeClass: WindowWidthSizeClass,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val colors = OracleTheme.colors
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selected = OracleDestination.fromRoute(backStackEntry?.destination?.route)
        ?: OracleDestination.HOME
    val onDestinationSelected: (OracleDestination) -> Unit = { destination ->
        // Selecting the current destination is a no-op; navigateToTopLevel is
        // itself single-top so repeated selection can never grow the stack.
        if (destination != selected) {
            navController.navigateToTopLevel(destination)
        }
    }

    if (widthSizeClass == WindowWidthSizeClass.Compact) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(colors.canvas),
        ) {
            OracleNavHost(
                navController = navController,
                modifier = Modifier.weight(1f),
            )
            OracleBottomNavigation(
                selected = selected,
                onDestinationSelected = onDestinationSelected,
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxSize()
                .background(colors.canvas),
        ) {
            OracleNavigationRail(
                selected = selected,
                onDestinationSelected = onDestinationSelected,
            )
            OracleNavHost(
                navController = navController,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** The one NavHost; also used by navigation tests to build the production graph. */
@Composable
fun OracleNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val onNavigate: (OracleDestination) -> Unit = { destination ->
        navController.navigateToTopLevel(destination)
    }
    NavHost(
        navController = navController,
        startDestination = OracleDestination.HOME.route,
        modifier = modifier,
        enterTransition = { fadeIn(tween(NavigationFadeMillis)) },
        exitTransition = { fadeOut(tween(NavigationFadeMillis)) },
        popEnterTransition = { fadeIn(tween(NavigationFadeMillis)) },
        popExitTransition = { fadeOut(tween(NavigationFadeMillis)) },
    ) {
        composable(route = OracleDestination.HOME.route) {
            HomeScreen(onNavigate = onNavigate)
        }
        composable(route = OracleDestination.CORE.route) {
            CoreScreen()
        }
        composable(route = OracleDestination.TERMINAL.route) {
            TerminalScreen()
        }
        composable(route = OracleDestination.SYSTEMS.route) {
            SystemsScreen()
        }
    }
}

/** Shared graph definition: exactly the four destinations, nothing nested. */
fun NavGraphBuilder.oracleDestinations() {
    OracleDestination.entries.forEach { destination ->
        composable(route = destination.route) { }
    }
}
