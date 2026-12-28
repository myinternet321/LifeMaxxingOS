package com.example

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.data.model.Reminder
import com.example.data.model.Task
import com.example.ui.components.ReminderDialog
import com.example.ui.components.TaskDialog
import com.example.ui.theme.LifeMaxxingTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w390dp-h720dp")
class SharedFormTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    @Test fun shortViewportWithLargeTextKeepsFooterReachableWhileEditing() {
        var saved: Task? = null
        ui.setContent {
            LifeMaxxingTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 1.8f)) {
                    Box(Modifier.size(300.dp, 245.dp).testTag("viewport")) {
                        TaskDialog(initialTask = null, defaultAreaId = "health", areas = emptyList(),
                            onDismiss = {}, onSave = { saved = it })
                    }
                }
            }
        }
        val save = ui.onNodeWithTag("dialog_confirm_button")
        val cancel = ui.onNodeWithTag("dialog_cancel_button")
        save.assertIsNotEnabled()
        ui.onNodeWithTag("task_title_input").performScrollTo().performTextInput("  Stretch  ")
        ui.onNodeWithTag("task_hashtag_picker").performScrollTo().assertIsDisplayed()

        val viewport = ui.onNodeWithTag("viewport").getUnclippedBoundsInRoot()
        val left = cancel.assertIsDisplayed().getUnclippedBoundsInRoot()
        val right = save.assertIsDisplayed().assertIsEnabled().getUnclippedBoundsInRoot()
        assertTrue("Both actions fit without overlap", left.left >= viewport.left &&
            left.right <= right.left && right.right <= viewport.right)
        for (button in listOf(left, right)) {
            assertTrue("Footer action is fully visible", button.top >= viewport.top && button.bottom <= viewport.bottom)
            assertTrue("Footer has a full touch target", button.bottom - button.top >= 48.dp && button.right - button.left >= 48.dp)
        }
        save.performClick()
        ui.runOnIdle {
            assertEquals("Stretch", saved?.title)
            assertEquals("health", saved?.cat)
        }
    }

    @Test fun snoozeBackDiscardsDraftAndConfirmedChoiceSavesWithReminder() {
        var dismissed = 0
        var saved: Reminder? = null
        ui.setContent {
            LifeMaxxingTheme {
                ReminderDialog(initialReminder = null, defaultTime = "08:30", onDismiss = { dismissed++ },
                    onSave = { saved = it })
            }
        }
        ui.onNodeWithTag("reminder_title_input").performTextInput("Morning walk")
        fun openSnooze() = ui.onNodeWithText("Snooze").performScrollTo().performClick()
        openSnooze()
        ui.onNodeWithText("15 minutes").performScrollTo().performClick()
        ui.runOnIdle { ui.activity.onBackPressedDispatcher.onBackPressed() }
        openSnooze()
        ui.onNodeWithText("5 minutes").assertIsSelected()
        ui.onNodeWithText("15 minutes").performScrollTo().performClick()
        ui.onNodeWithTag("dialog_confirm_button").performClick()
        ui.onNodeWithTag("reminder_title_input").assertExists()
        ui.onNodeWithTag("dialog_confirm_button").performClick()
        ui.runOnIdle {
            assertEquals(0, dismissed)
            assertEquals("Morning walk", saved?.title)
            assertEquals("08:30", saved?.time)
            assertEquals(15, saved?.snoozeDurationMinutes)
        }
    }
}
