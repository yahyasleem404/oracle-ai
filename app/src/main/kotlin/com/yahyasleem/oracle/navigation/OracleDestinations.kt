package com.yahyasleem.oracle.navigation

import androidx.annotation.StringRes
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.yahyasleem.oracle.R

/**
 * Exactly four top-level destinations (D-012). Routes are literal strings so
 * they remain stable across configuration changes and activity recreation.
 */
enum class OracleDestination(
    val route: String,
    @StringRes val labelRes: Int,
) {
    HOME("home", R.string.nav_home),
    CORE("core", R.string.nav_core),
    TERMINAL("terminal", R.string.nav_terminal),
    SYSTEMS("systems", R.string.nav_systems);

    companion object {
        fun fromRoute(route: String?): OracleDestination? =
            entries.firstOrNull { it.route == route }
    }
}

/**
 * The single top-level navigation operation used by both adaptive navigation
 * controls. Relies entirely on Navigation Compose:
 *
 * - `popUpTo(startDestination) { saveState = true }` keeps one top-level entry
 *   and saves the popped destination's back stack/state.
 * - `launchSingleTop = true` prevents duplicate entries on repeated selection.
 * - `restoreState = true` restores that destination's previously saved state.
 *
 * Back from any non-Home destination returns to Home; Back from Home exits.
 */
fun NavHostController.navigateToTopLevel(destination: OracleDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
