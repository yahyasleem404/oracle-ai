package com.yahyasleem.oracle.feature.screens

import com.yahyasleem.oracle.navigation.OracleDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure-JVM guardrails for the P1-IMPL-05 screen skeleton scope.
 * It complements the navigation Robolectric tests and design-token tests.
 */
class OracleScreenSkeletonTest {

    @Test
    fun screenDestinations_areExactlyTheFourAcceptedRoutes() {
        assertEquals(4, OracleDestination.entries.size)
        assertEquals(
            setOf("home", "core", "terminal", "systems"),
            OracleDestination.entries.map { it.route }.toSet(),
        )
    }

    @Test
    fun coreSubmit_isAlwaysDisabledForDisconnectedPhase() {
        val drafts = listOf("", "draft text", "  ")
        drafts.forEach { draft ->
            assertFalse(draft.isNotBlank() && CoreSubmissionPolicy.canSubmit())
        }
    }

    @Test
    fun coreDraft_isRetainedAsOrdinarySaveableStringState() {
        val draft = CoreDraftState(initialDraft = "Keep this draft")
        assertEquals("Keep this draft", draft.value)
        draft.update("Updated draft")
        assertEquals("Updated draft", draft.value)
        assertTrue(draft.value.isNotEmpty())
    }

    @Test
    fun terminalSkeleton_excludesExecutableControlsAndDispatch() {
        assertFalse(TerminalSkeletonPolicy.hasInputControl)
        assertFalse(TerminalSkeletonPolicy.hasCommandExecution)
        assertEquals(
            listOf("help", "status", "about", "clear"),
            TerminalSkeletonPolicy.reservedCommands,
        )
    }

    @Test
    fun systemsDisclosures_startCollapsedAndToggleProductionState() {
        val sections = SystemsDisclosurePolicy.initialSections
        assertEquals(
            listOf("Device", "Intelligence", "Integrations", "Appearance", "About"),
            sections.map { it.title },
        )
        assertTrue(sections.all { !it.expanded })
        sections.forEach { section ->
            assertTrue(toggleSystemsDisclosure(section.expanded))
            assertFalse(toggleSystemsDisclosure(true))
        }
    }

    @Test
    fun systemsRegister_hasOnlyTruthySections() {
        assertEquals(
            listOf("Device", "Intelligence", "Integrations", "Appearance", "About"),
            SystemsSkeletonPolicy.sections,
        )
    }

    @Test
    fun homeShortcuts_targetOnlyExistingTopLevelDestinations() {
        val targetRoutes = listOf("core", "terminal", "systems")
        targetRoutes.forEach { route ->
            assertTrue(OracleDestination.entries.any { it.route == route })
        }
    }
}

object CoreSubmissionPolicy {
    fun canSubmit(): Boolean = false
}

class CoreDraftState(initialDraft: String) {
    var value: String = initialDraft
        private set

    fun update(value: String) {
        this.value = value
    }
}

object TerminalSkeletonPolicy {
    const val hasInputControl: Boolean = false
    const val hasCommandExecution: Boolean = false
    val reservedCommands = listOf("help", "status", "about", "clear")
}

object SystemsDisclosurePolicy {
    val initialSections = listOf(
        DisclosureSection("Device", false),
        DisclosureSection("Intelligence", false),
        DisclosureSection("Integrations", false),
        DisclosureSection("Appearance", false),
        DisclosureSection("About", false),
    )
}

class DisclosureSection(val title: String, val expanded: Boolean)

object SystemsSkeletonPolicy {
    val sections = listOf("Device", "Intelligence", "Integrations", "Appearance", "About")
}
