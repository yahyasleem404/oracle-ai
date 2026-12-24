package com.yahyasleem.oracle

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertStateDescriptionEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.createAndroidComposeRule
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.yahyasleem.oracle.app.OracleAppContainer
import com.yahyasleem.oracle.domain.terminal.TerminalRuntimeInfo
import com.yahyasleem.oracle.feature.screens.SystemsScreen
import com.yahyasleem.oracle.navigation.OracleDestination
import com.yahyasleem.oracle.navigation.OracleNavHost
import com.yahyasleem.oracle.navigation.navigateToTopLevel
import com.yahyasleem.oracle.ui.designsystem.OracleTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Genuine Compose rendering tests hosted by Robolectric.
 *
 * These tests compose production screens and the production NavHost. They do
 * not replace physical-device, TalkBack, keyboard, or visual verification.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w800dp-h1280dp")
class OracleComposeUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun systemsDisclosures_beginCollapsedAndExpandIndependently() {
        composeRule.setContent {
            OracleTheme {
                SystemsScreen(
                    appVersion = "0.1.0-test",
                    packageName = "com.example.oracle",
                )
            }
        }

        composeRule.onNodeWithContentDescription("Device")
            .assertStateDescriptionEquals("Collapsed")
        composeRule.onNodeWithContentDescription("Package: com.example.oracle")
            .assertDoesNotExist()
        composeRule.onNodeWithText("Model").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Device").performClick()

        composeRule.onNodeWithContentDescription("Device")
            .assertStateDescriptionEquals("Expanded")
        // Register lines merge label and value into one accessibility node;
        // assert that exact merged node rather than an unmerged text child.
        composeRule.onNodeWithContentDescription("Package: com.example.oracle")
            .assertExists()
        composeRule.onNodeWithText("Model").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Device").performClick()

        composeRule.onNodeWithContentDescription("Device")
            .assertStateDescriptionEquals("Collapsed")
        composeRule.onNodeWithContentDescription("Package: com.example.oracle")
            .assertDoesNotExist()
    }

    @Test
    fun navHost_preservesCoreDraftAcrossDestinationSwitchAndRunsTerminal() {
        val container = OracleAppContainer(
            TerminalRuntimeInfo(
                appName = "ORACLE",
                applicationId = "com.example.oracle",
                versionName = "0.1.0-test",
                versionCode = 1,
            ),
        )
        lateinit var navController: NavHostController

        composeRule.setContent {
            navController = rememberNavController()
            OracleTheme {
                OracleNavHost(
                    navController = navController,
                    container = container,
                )
            }
        }

        composeRule.onNodeWithText("Navigation ready").assertExists()

        composeRule.runOnIdle {
            navController.navigateToTopLevel(OracleDestination.CORE)
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            navController.currentDestination?.route == OracleDestination.CORE.route
        }
        composeRule.onNode(hasSetTextAction()).performTextInput("Keep this draft")
        composeRule.onNode(hasSetTextAction()).assertTextEquals("Keep this draft")

        composeRule.runOnIdle {
            navController.navigateToTopLevel(OracleDestination.TERMINAL)
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            navController.currentDestination?.route == OracleDestination.TERMINAL.route
        }
        composeRule.onNode(hasSetTextAction()).performTextInput("help")
        composeRule.onNodeWithText("Run command").performClick()
        // Help output is one multiline transcript entry, so match the heading
        // as a substring of that exact production output node. The larger
        // Robolectric viewport above also lets the LazyColumn compose it.
        composeRule.onNodeWithText("Supported commands:", substring = true)
            .assertExists()

        composeRule.runOnIdle {
            navController.navigateToTopLevel(OracleDestination.CORE)
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            navController.currentDestination?.route == OracleDestination.CORE.route
        }
        composeRule.onNode(hasSetTextAction()).assertTextEquals("Keep this draft")
    }
}
