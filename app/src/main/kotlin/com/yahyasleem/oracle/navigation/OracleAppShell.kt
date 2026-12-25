package com.yahyasleem.oracle.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yahyasleem.oracle.app.OracleAppContainer
import com.yahyasleem.oracle.feature.screens.CoreScreen
import com.yahyasleem.oracle.feature.screens.CoreViewModel
import com.yahyasleem.oracle.feature.screens.HomeScreen
import com.yahyasleem.oracle.feature.screens.SystemsScreen
import com.yahyasleem.oracle.feature.screens.SystemsViewModel
import com.yahyasleem.oracle.feature.screens.TerminalScreen
import com.yahyasleem.oracle.feature.screens.TerminalViewModel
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
    container: OracleAppContainer,
    widthSizeClass: WindowWidthSizeClass,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val colors = OracleTheme.colors
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selected = OracleDestination.fromRoute(backStackEntry?.destination?.route)
        ?: OracleDestination.HOME
    val compact = widthSizeClass == WindowWidthSizeClass.Compact
    val onDestinationSelected: (OracleDestination) -> Unit = { destination ->
        // Selecting the current destination is a no-op; navigateToTopLevel is
        // itself single-top so repeated selection can never grow the stack.
        if (destination != selected) {
            navController.navigateToTopLevel(destination)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (!compact) {
                OracleNavigationRail(
                    selected = selected,
                    onDestinationSelected = onDestinationSelected,
                )
            }

            // Keep the NavHost at one stable composition call site across the
            // compact/wide layout switch so destination rememberSaveable state
            // retains the same owner path when rotation changes window class.
            OracleNavHost(
                navController = navController,
                container = container,
                modifier = Modifier.weight(1f),
            )
        }

        if (compact) {
            OracleBottomNavigation(
                selected = selected,
                onDestinationSelected = onDestinationSelected,
            )
        }
    }
}

/** The single production NavHost for all four top-level destinations. */
@Composable
fun OracleNavHost(
    navController: NavHostController,
    container: OracleAppContainer,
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
            val viewModel: CoreViewModel = viewModel(factory = container.coreViewModelFactory)
            CoreScreen(viewModel = viewModel)
        }
        composable(route = OracleDestination.TERMINAL.route) {
            val viewModel: TerminalViewModel = viewModel(factory = container.terminalViewModelFactory)
            TerminalScreen(viewModel = viewModel)
        }
        composable(route = OracleDestination.SYSTEMS.route) {
            val viewModel: SystemsViewModel = viewModel(factory = container.systemsViewModelFactory)
            SystemsScreen(viewModel = viewModel)
        }
    }
}

/** Shared graph definition: exactly the four destinations, nothing nested. */
fun NavGraphBuilder.oracleDestinations() {
    OracleDestination.entries.forEach { destination ->
        composable(route = destination.route) { }
    }
}
