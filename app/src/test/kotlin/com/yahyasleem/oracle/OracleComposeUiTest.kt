package com.yahyasleem.oracle

import androidx.activity.ComponentActivity
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.yahyasleem.oracle.app.OracleAppContainer
import com.yahyasleem.oracle.domain.terminal.TerminalRuntimeInfo
import com.yahyasleem.oracle.feature.screens.SystemsScreen
import com.yahyasleem.oracle.navigation.OracleAppShell
import com.yahyasleem.oracle.navigation.OracleDestination
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Genuine Compose rendering tests hosted by Robolectric.
 *
 * These tests compose production screens and the production app shell
 * (including its NavHost). Navigation is driven through visible UI
 * interactions (Home shortcuts and rail/bottom-bar items) rather than only
 * direct [NavHostController] calls.
 *
 * API notes for the pinned Compose BOM (2024.12.01 / ui-test 1.7.6):
 * `createAndroidComposeRule` lives in `androidx.compose.ui.test.junit4`;
 * `assertExists`/`assertDoesNotExist` are member functions of
 * `SemanticsNodeInteraction` (no import); and there is no
 * `assertStateDescriptionEquals` top-level assertion in 1.7.6, so state
 * descriptions are matched with the `hasStateDescription` semantics matcher
 * through the generic `assert(matcher)` assertion.
 *
 * What this does not prove: computed window size class (tests pass an
 * explicit [WindowWidthSizeClass]), rotation, activity recreation/process
 * death, physical-device rendering, TalkBack, or keyboard/focus behaviour.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w800dp-h1280dp")
class OracleComposeUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun systemsDisclosures_beginCollapsedAndToggleIndependently() {
        composeRule.setContent {
            OracleTheme {
                SystemsScreen(
                    appVersion = "0.1.0-test",
                    packageName = "com.example.oracle",
                )
            }
        }

        val titles = listOf("Device", "Intelligence", "Integrations", "Appearance", "About")
        titles.forEach { title ->
            composeRule.onNodeWithContentDescription(title)
                .assertHasClickAction()
                .assert(isHeading()) { "Disclosure $title should be a heading" }
                .assert(hasStateDescription("Collapsed")) { "Disclosure $title should start collapsed" }
        }
        assertSystemsContentHidden()

        // Expand Device only.
        disclosure("Device").performScrollTo().performClick()
        disclosure("Device").assertDisclosureState("Expanded")
        disclosure("Intelligence").assertDisclosureState("Collapsed")
        composeRule.onNodeWithContentDescription("Package: com.example.oracle").assertExists()
        composeRule.onNodeWithContentDescription("Model: Not configured").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Obsidian: Planned — not available")
            .assertDoesNotExist()

        // Expand Intelligence while Device stays expanded.
        disclosure("Intelligence").performScrollTo().performClick()
        disclosure("Intelligence").assertDisclosureState("Expanded")
        disclosure("Device").assertDisclosureState("Expanded")
        composeRule.onNodeWithContentDescription("Model: Not configured").assertExists()
        composeRule.onNodeWithContentDescription("Package: com.example.oracle").assertExists()

        // Collapse Device only; Intelligence remains expanded.
        disclosure("Device").performScrollTo().performClick()
        disclosure("Device").assertDisclosureState("Collapsed")
        disclosure("Intelligence").assertDisclosureState("Expanded")
        composeRule.onNodeWithContentDescription("Package: com.example.oracle").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Model: Not configured").assertExists()

        // Expand Integrations, then collapse Intelligence under it.
        disclosure("Integrations").performScrollTo().performClick()
        disclosure("Integrations").assertDisclosureState("Expanded")
        disclosure("Intelligence").assertDisclosureState("Expanded")
        composeRule.onNodeWithContentDescription("Obsidian: Planned — not available").assertExists()

        disclosure("Intelligence").performScrollTo().performClick()
        disclosure("Intelligence").assertDisclosureState("Collapsed")
        disclosure("Integrations").assertDisclosureState("Expanded")
        composeRule.onNodeWithContentDescription("Model: Not configured").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Obsidian: Planned — not available").assertExists()

        // Expand Appearance and About; each keeps the other expanded.
        disclosure("Appearance").performScrollTo().performClick()
        disclosure("Appearance").assertDisclosureState("Expanded")
        disclosure("Integrations").assertDisclosureState("Expanded")
        composeRule.onNodeWithContentDescription("Theme selector: Not present").assertExists()

        disclosure("About").performScrollTo().performClick()
        disclosure("About").assertDisclosureState("Expanded")
        disclosure("Appearance").assertDisclosureState("Expanded")
        composeRule.onNodeWithText("local-first personal-computing companion", substring = true)
            .assertExists()

        disclosure("About").performScrollTo().performClick()
        disclosure("About").assertDisclosureState("Collapsed")
        disclosure("Appearance").assertDisclosureState("Expanded")
        composeRule.onNodeWithText("local-first personal-computing companion", substring = true)
            .assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Theme selector: Not present").assertExists()
    }

    @Test
    fun appShellRailNavigation_preservesCoreDraftAndRunsTerminalHelp() {
        val container = testContainer()
        lateinit var navController: NavHostController

        composeRule.setContent {
            navController = rememberNavController()
            OracleTheme {
                OracleAppShell(
                    container = container,
                    widthSizeClass = WindowWidthSizeClass.Medium,
                    navController = navController,
                )
            }
        }

        composeRule.onNodeWithText("Navigation ready").assertExists()

        // Drive Home -> Core through the visible Home shortcut.
        composeRule.onNodeWithText("Conversation workspace — AI not connected").performClick()
        awaitRoute(navController, OracleDestination.CORE)
        composeRule.onNode(hasSetTextAction()).performTextInput("Keep this draft")
        assertTextFieldValue("Keep this draft")

        // Drive Core -> Terminal through the navigation rail item labelled
        // "Terminal" (unique on the Core screen).
        composeRule.onNodeWithText("Terminal").performClick()
        awaitRoute(navController, OracleDestination.TERMINAL)
        composeRule.onNode(hasSetTextAction()).performTextInput("help")
        composeRule.onNodeWithText("Run command").performClick()
        composeRule.onNodeWithText("Supported commands:", substring = true).assertExists()

        // Drive Terminal -> Core through the rail; the draft must survive
        // the destination switch through saved destination state.
        composeRule.onNodeWithText("Core").performClick()
        awaitRoute(navController, OracleDestination.CORE)
        assertTextFieldValue("Keep this draft")
        composeRule.onNode(hasText("Core") and isSelected()).assertExists()
    }

    @Test
    fun appShellBottomNavigation_preservesDraftAndTerminalTranscript() {
        val container = testContainer()
        lateinit var navController: NavHostController

        composeRule.setContent {
            navController = rememberNavController()
            OracleTheme {
                OracleAppShell(
                    container = container,
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    navController = navController,
                )
            }
        }

        // Drive Home -> Terminal through the visible Home shortcut.
        composeRule.onNodeWithText(
            "Local command interpreter — four commands available",
        ).performClick()
        awaitRoute(navController, OracleDestination.TERMINAL)
        composeRule.onNode(hasSetTextAction()).performTextInput("status")
        composeRule.onNodeWithText("Run command").performClick()
        composeRule.onNodeWithText("local command interpreter ready", substring = true)
            .assertExists()

        // Drive Terminal -> Core through the bottom navigation bar.
        composeRule.onNodeWithText("Core").performClick()
        awaitRoute(navController, OracleDestination.CORE)
        composeRule.onNode(hasSetTextAction()).performTextInput("Compact draft")
        assertTextFieldValue("Compact draft")

        // Drive Core -> Terminal through the bottom bar; the earlier
        // transcript must still be shown after returning to Terminal.
        composeRule.onNodeWithText("Terminal").performClick()
        awaitRoute(navController, OracleDestination.TERMINAL)
        composeRule.onNodeWithText("local command interpreter ready", substring = true)
            .assertExists()

        // Drive Terminal -> Core again; the draft must still be preserved.
        composeRule.onNodeWithText("Core").performClick()
        awaitRoute(navController, OracleDestination.CORE)
        assertTextFieldValue("Compact draft")
    }


    /**
     * The merged text-field semantics node also carries label/supporting
     * text in its `Text` property, so `assertTextEquals` cannot be used for
     * the editable value; assert the `EditableText` property directly.
     */
    private fun assertTextFieldValue(expected: String) {
        val semanticsNode = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode()
        assertEquals(expected, semanticsNode.config[SemanticsProperties.EditableText].text)
    }

    private fun disclosure(title: String) =
        composeRule.onNodeWithContentDescription(title)

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.assertDisclosureState(
        expected: String,
    ) {
        assert(hasStateDescription(expected)) {
            "Expected state description '$expected'"
        }
    }

    private fun assertSystemsContentHidden() {
        composeRule.onNodeWithContentDescription("Package: com.example.oracle")
            .assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Model: Not configured").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Obsidian: Planned — not available")
            .assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Theme selector: Not present")
            .assertDoesNotExist()
        composeRule.onNodeWithText("local-first personal-computing companion", substring = true)
            .assertDoesNotExist()
    }

    private fun awaitRoute(navController: NavHostController, destination: OracleDestination) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            navController.currentDestination?.route == destination.route
        }
    }

    private fun testContainer() = OracleAppContainer(
        TerminalRuntimeInfo(
            appName = "ORACLE",
            applicationId = "com.example.oracle",
            versionName = "0.1.0-test",
            versionCode = 1,
        ),
    )
}
