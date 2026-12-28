package com.example

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runners.model.Statement

class WorkspaceNavigationTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    private val notifications = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                if (Build.VERSION.SDK_INT >= 33) {
                    val instrumentation = InstrumentationRegistry.getInstrumentation()
                    instrumentation.uiAutomation.grantRuntimePermission(
                        instrumentation.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS
                    )
                }
                base.evaluate()
            }
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(notifications).around(ui)

    @Before fun awaitHome() {
        ui.onNodeWithTag("nav_dashboard").assertIsSelected()
    }

    @Test fun createSheetKeepsDestinationAndTaskValidation() {
        val home = ui.onNodeWithTag("nav_dashboard").getUnclippedBoundsInRoot()
        val calendar = ui.onNodeWithTag("nav_calendar").getUnclippedBoundsInRoot()
        val wide = ui.activity.resources.configuration.screenWidthDp >= 720
        if (wide) assertTrue("Wide destinations stack on a rail", home.bottom <= calendar.top)
        else assertTrue("Compact destinations share a bottom bar", home.right <= calendar.left)
        ui.onNodeWithTag("nav_tasks").performClick()
        ui.onNodeWithTag("nav_tasks").assertIsSelected()
        ui.onNodeWithTag("global_center_create_button").performClick()
        ui.onNodeWithTag("create_task_option").performClick()
        ui.onNodeWithTag("task_title_input").assertIsDisplayed()
        ui.onNodeWithTag("dialog_confirm_button").assertIsNotEnabled()
        ui.onNodeWithTag("task_title_input").performTextInput("Plan tomorrow")
        ui.onNodeWithTag("dialog_confirm_button").assertIsEnabled()
        ui.onNodeWithTag("dialog_cancel_button").performClick()
        ui.onNodeWithTag("nav_tasks").assertIsSelected()
        ui.onNodeWithTag("add_task_button").assertIsDisplayed()
    }

    @Test fun calendarAndMoreReturnFromCreation() {
        ui.onNodeWithTag("nav_calendar").performClick()
        ui.onNodeWithTag("nav_calendar").assertIsSelected()
        ui.onNodeWithTag("nav_more").performClick()
        ui.onNodeWithTag("global_center_create_button").performClick()
        ui.onNodeWithTag("close_create_button").performClick()
        ui.onNodeWithTag("nav_more").assertIsSelected()
    }

    @Test fun directoryOpensSecondaryScreens() {
        val directory = hasScrollToIndexAction()
        val heading = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
        val destinations = listOf(
            "Habits" to "Habits", "Goals" to "Goals", "Schedule" to "Schedule",
            "Analytics" to "Analytics", "Life Coach" to "Life Coach", "Journal" to "Journal",
            "Tags" to "Tags", "Reminders" to "Reminders", "Settings" to "Settings", "Data" to "Datasets",
            "Areas" to "Life Areas", "Manual" to "Manual"
        )
        for ((label, title) in destinations) {
            ui.onNodeWithTag("nav_more").performClick()
            ui.onNode(directory).performScrollToNode(hasText(label))
            ui.onNode(hasText(label) and hasAnyAncestor(directory)).performClick()
            ui.onNode(hasText(title) and heading).assertIsDisplayed()
        }
    }

    @Test fun createActionsOpenTheCorrectFormsWithoutLosingThePage() {
        ui.onNodeWithTag("nav_calendar").performClick()
        for ((choice, input) in listOf(
            "habit" to "habit_name_input", "goal" to "goal_title_input",
            "event" to "event_title_input", "reminder" to "reminder_title_input"
        )) {
            ui.onNodeWithTag("global_center_create_button").performClick()
            ui.onNodeWithTag("create_${choice}_option").performScrollTo().performClick()
            ui.onNodeWithTag(input).assertIsDisplayed()
            // The IME can still be moving the footer. Invoke its accessibility action at its actual node.
            ui.onNodeWithTag("dialog_cancel_button").assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)
            ui.onNodeWithTag("nav_calendar").assertIsSelected()
        }
    }
}
