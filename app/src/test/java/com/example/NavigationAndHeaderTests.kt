package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.LifeMaxxingBottomNav
import com.example.ui.theme.LifeMaxxingTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w390dp-h844dp")
class NavigationAndHeaderTests {

    @get:Rule
    val ui = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun bottomNavigationPreservesExactOrderHomeTasksPlusCalendarMore() {
        ui.setContent {
            LifeMaxxingTheme {
                LifeMaxxingBottomNav(
                    currentScreen = "dashboard",
                    onNavigate = {},
                    onOpenCreate = {}
                )
            }
        }

        val home = ui.onNodeWithTag("nav_dashboard").assertIsDisplayed().getUnclippedBoundsInRoot()
        val tasks = ui.onNodeWithTag("nav_tasks").assertIsDisplayed().getUnclippedBoundsInRoot()
        val plus = ui.onNodeWithTag("global_center_create_button").assertIsDisplayed().getUnclippedBoundsInRoot()
        val calendar = ui.onNodeWithTag("nav_calendar").assertIsDisplayed().getUnclippedBoundsInRoot()
        val more = ui.onNodeWithTag("nav_more").assertIsDisplayed().getUnclippedBoundsInRoot()

        assertTrue("Home must be left of Tasks", home.right <= tasks.left)
        assertTrue("Tasks must be left of Plus (+)", tasks.right <= plus.left)
        assertTrue("Plus (+) must be left of Calendar", plus.right <= calendar.left)
        assertTrue("Calendar must be left of More", calendar.right <= more.left)
        listOf("Home", "Tasks", "Calendar", "More").forEach { label ->
            val results = mutableListOf<TextLayoutResult>()
            ui.onNodeWithText(label, useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
            val layout = results.single()
            assertEquals(11.sp, layout.layoutInput.style.fontSize)
            assertEquals(14.sp, layout.layoutInput.style.lineHeight)
            assertEquals(1, layout.layoutInput.maxLines)
            assertCompleteTextFitsLayout(layout, label)
        }
        listOf(home, tasks, plus, calendar, more).forEach {
            assertTrue("Navigation must retain 48dp interaction height", it.bottom - it.top >= 48.dp)
        }
    }

    @Test
    fun bottomNavigationSwitchesDestinationsAndMapsSecondaryRoutesToMore() {
        var currentRoute = "dashboard"
        var createOpened = 0

        ui.setContent {
            LifeMaxxingTheme {
                var screen by remember { mutableStateOf("dashboard") }
                LifeMaxxingBottomNav(
                    currentScreen = screen,
                    onNavigate = { screen = it; currentRoute = it },
                    onOpenCreate = { createOpened++ }
                )
            }
        }

        ui.onNodeWithTag("nav_dashboard").assertIsSelected()
        ui.onNodeWithTag("nav_tasks").performClick()
        ui.onNodeWithTag("nav_tasks").assertIsSelected()
        ui.onNodeWithTag("nav_calendar").performClick()
        ui.onNodeWithTag("nav_calendar").assertIsSelected()
        ui.onNodeWithTag("nav_more").performClick()
        ui.onNodeWithTag("nav_more").assertIsSelected()
        ui.onNodeWithTag("global_center_create_button").performClick()

        ui.runOnIdle {
            assertEquals("more", currentRoute)
            assertEquals(1, createOpened)
        }
    }

    @Test
    fun secondaryRouteHighlightsMoreTab() {
        ui.setContent {
            LifeMaxxingTheme {
                LifeMaxxingBottomNav(
                    currentScreen = "reminders",
                    onNavigate = {},
                    onOpenCreate = {}
                )
            }
        }
        ui.onNodeWithTag("nav_more").assertIsSelected()
    }
}
