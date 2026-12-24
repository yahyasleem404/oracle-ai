package com.yahyasleem.oracle.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Pure-JVM tests for the production destination model only.
 *
 * Navigation Compose host behavior, NavBackStackEntry ViewModel ownership, and
 * saved-state restoration are not exercised here; see
 * P1-IMPL-10B.1-review-findings-report.md for the outstanding UI-test gap.
 */
class OracleNavigationTest {
    @Test
    fun destinationModel_hasExactlyFourUniqueRoutes() {
        assertEquals(4, OracleDestination.entries.size)
        assertEquals(4, OracleDestination.entries.map { it.route }.toSet().size)
        assertEquals(
            setOf("home", "core", "terminal", "systems"),
            OracleDestination.entries.map { it.route }.toSet(),
        )
        OracleDestination.entries.forEach { destination ->
            assertEquals(destination, OracleDestination.fromRoute(destination.route))
        }
        assertNull(OracleDestination.fromRoute("unknown"))
        assertNull(OracleDestination.fromRoute(null))
    }
}
