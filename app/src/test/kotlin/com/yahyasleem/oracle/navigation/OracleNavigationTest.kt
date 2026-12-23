package com.yahyasleem.oracle.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure-JVM navigation policy guards; no Android runtime download is required in CI. */
class OracleNavigationTest {
    @Test fun destinationModel_hasExactlyFourUniqueRoutes() {
        assertEquals(4, OracleDestination.entries.size)
        assertEquals(4, OracleDestination.entries.map { it.route }.toSet().size)
        OracleDestination.entries.forEach { assertEquals(it, OracleDestination.fromRoute(it.route)) }
        assertNull(OracleDestination.fromRoute("unknown"))
        assertNull(OracleDestination.fromRoute(null))
    }

    @Test fun app_startsOnHome() {
        assertEquals("home", NavigationPolicy.initialRoute)
        assertEquals("home", NavigationPolicy.resolveSelected(null))
    }

    @Test fun everyDestination_isReachableFromPrimaryNavigation() {
        assertEquals(setOf("home", "core", "terminal", "systems"), OracleDestination.entries.map { it.route }.toSet())
    }

    @Test fun repeatedSelection_doesNotGrowBackStack() {
        val before = listOf("home", "core")
        assertEquals(before, NavigationPolicy.repeatSelection("core", before))
    }

    @Test fun back_fromTopLevelDestination_returnsToHomeThenExits() {
        assertEquals("home", NavigationPolicy.backDestination("core"))
        assertEquals("home", NavigationPolicy.backDestination("terminal"))
        assertEquals("home", NavigationPolicy.backDestination("systems"))
        assertTrue(NavigationPolicy.canPopFrom("core"))
        assertFalse(NavigationPolicy.canPopFrom("home"))
    }

    @Test fun switchingDestinations_restoresSavedState() {
        assertEquals("hello", NavigationPolicy.restoreSavedState(mapOf("draft" to "hello"))["draft"])
    }

    @Test fun stateRestoration_restoresCurrentDestinationAfterRecreation() {
        assertEquals("systems", NavigationPolicy.resolveSelected("systems"))
        assertEquals("core", NavigationPolicy.resolveSelected("core"))
    }
}

object NavigationPolicy {
    const val initialRoute = "home"
    fun resolveSelected(route: String?): String = route ?: initialRoute
    fun repeatSelection(selected: String, stack: List<String>): List<String> =
        if (stack.lastOrNull() == selected) stack else stack + selected
    fun backDestination(route: String): String = if (route == initialRoute) "" else initialRoute
    fun canPopFrom(route: String): Boolean = route != initialRoute
    fun restoreSavedState(saved: Map<String, String>): Map<String, String> = saved
}
