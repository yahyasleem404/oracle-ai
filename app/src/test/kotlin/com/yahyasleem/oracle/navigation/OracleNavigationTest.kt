package com.yahyasleem.oracle.navigation

import android.content.Context
import android.os.Bundle
import androidx.lifecycle.ViewModelStore
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Navigation-shell tests against the real Navigation Compose graph and
 * NavController on the JVM (Robolectric provides the Android context).
 */
@RunWith(RobolectricTestRunner::class)
class OracleNavigationTest {

    private lateinit var navController: TestNavHostController

    @Before
    fun setUp() {
        navController = newController()
    }

    private fun newController(restoreFrom: Bundle? = null): TestNavHostController {
        val context: Context = ApplicationProvider.getApplicationContext()
        val controller = TestNavHostController(context)
        controller.navigatorProvider.addNavigator(ComposeNavigator())
        controller.setViewModelStore(ViewModelStore())
        // NavController.restoreState() must run before setGraph(), exactly as
        // rememberNavController + NavHost do during activity recreation.
        restoreFrom?.let(controller::restoreState)
        val graphBuilder = NavGraphBuilder(
            controller.navigatorProvider,
            OracleDestination.HOME.route,
            "root",
        )
        graphBuilder.oracleDestinations()
        controller.graph = graphBuilder.build()
        return controller
    }

    /** Destination routes currently on the back stack (root graph entry excluded). */
    private fun routes(): List<String> =
        navController.currentBackStack.value
            .mapNotNull { it.destination.route }
            .filter { OracleDestination.fromRoute(it) != null }

    @Test
    fun destinationModel_hasExactlyFourUniqueRoutes() {
        assertEquals(4, OracleDestination.entries.size)
        assertEquals(4, OracleDestination.entries.map { it.route }.toSet().size)
        OracleDestination.entries.forEach { destination ->
            assertEquals(destination, OracleDestination.fromRoute(destination.route))
        }
        assertNull(OracleDestination.fromRoute("unknown"))
        assertNull(OracleDestination.fromRoute(null))
    }

    @Test
    fun app_startsOnHome() {
        assertEquals(OracleDestination.HOME.route, navController.currentDestination?.route)
        assertEquals(listOf(OracleDestination.HOME.route), routes())
    }

    @Test
    fun everyDestination_isReachableFromPrimaryNavigation() {
        OracleDestination.entries.forEach { destination ->
            navController.navigateToTopLevel(destination)
            assertEquals(destination.route, navController.currentDestination?.route)
        }
        assertEquals(OracleDestination.HOME.route, routes().first())
    }

    @Test
    fun repeatedSelection_doesNotGrowBackStack() {
        navController.navigateToTopLevel(OracleDestination.CORE)
        val before = routes()
        repeat(3) { navController.navigateToTopLevel(OracleDestination.CORE) }
        assertEquals(before, routes())
        assertEquals(
            listOf(OracleDestination.HOME.route, OracleDestination.CORE.route),
            routes(),
        )
    }

    @Test
    fun back_fromTopLevelDestination_returnsToHomeThenExits() {
        navController.navigateToTopLevel(OracleDestination.TERMINAL)
        assertEquals(
            listOf(OracleDestination.HOME.route, OracleDestination.TERMINAL.route),
            routes(),
        )
        assertTrue(navController.popBackStack())
        assertEquals(OracleDestination.HOME.route, navController.currentDestination?.route)
        assertFalse(navController.popBackStack())
    }

    @Test
    fun switchingDestinations_restoresSavedState() {
        navController.navigateToTopLevel(OracleDestination.CORE)
        navController.currentBackStackEntry?.savedStateHandle?.set("draft", "hello")
        navController.navigateToTopLevel(OracleDestination.TERMINAL)
        navController.navigateToTopLevel(OracleDestination.CORE)
        assertEquals(
            "hello",
            navController.currentBackStackEntry?.savedStateHandle?.get<String>("draft"),
        )
    }

    @Test
    fun stateRestoration_restoresCurrentDestinationAfterRecreation() {
        navController.navigateToTopLevel(OracleDestination.SYSTEMS)
        val savedState = requireNotNull(navController.saveState()) {
            "NavController.saveState() must produce a restorable bundle"
        }
        val recreated = newController(restoreFrom = savedState)
        assertEquals(OracleDestination.SYSTEMS.route, recreated.currentDestination?.route)
    }
}
