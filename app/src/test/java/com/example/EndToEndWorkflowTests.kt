package com.example

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Reminder
import com.example.data.model.Task
import com.example.receiver.ReminderReceiver
import com.example.ui.components.CreateBottomSheet
import com.example.ui.components.LifeMaxxingBottomNav
import com.example.ui.components.ReminderDialog
import com.example.ui.components.TaskDialog
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.DarkBg
import com.example.ui.theme.LifeMaxxingTheme
import com.example.ui.theme.LightBg
import com.example.util.ReminderLifecycleManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w390dp-h844dp")
class EndToEndWorkflowTests {

    @get:Rule
    val ui = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun endToEndCreateTaskWorkflowPersistsAndDisplaysInTasksScreen() {
        val areas = listOf(Area(id = "ai", name = "AI Engineering", icon = "code", weight = 2, active = true))
        val today = DateUtils.today()
        var savedTaskCount = 0

        ui.setContent {
            var isDark by remember { mutableStateOf(false) }
            var showCreateSheet by remember { mutableStateOf(false) }
            var showTaskDialog by remember { mutableStateOf(false) }
            var statusFilter by remember { mutableStateOf("all") }
            val tasks = remember { mutableStateListOf<Task>() }

            LifeMaxxingTheme(darkTheme = isDark) {
                Column {
                    if (showTaskDialog) {
                        TaskDialog(
                            initialTask = null,
                            defaultAreaId = "ai",
                            areas = areas,
                            defaultDate = today,
                            onDismiss = { showTaskDialog = false },
                            onSave = { task ->
                                tasks.add(task)
                                savedTaskCount = tasks.size
                                showTaskDialog = false
                            }
                        )
                    } else {
                        TasksScreen(
                            tasks = tasks,
                            areas = areas,
                            searchQuery = "",
                            areaFilter = "all",
                            statusFilter = statusFilter,
                            onSearchChange = {},
                            onAreaFilterChange = {},
                            onStatusFilterChange = { statusFilter = it },
                            onNewTask = { showTaskDialog = true },
                            onEditTask = {},
                            onToggleTask = { id ->
                                val idx = tasks.indexOfFirst { it.id == id }
                                if (idx >= 0) tasks[idx] = tasks[idx].copy(done = !tasks[idx].done)
                            },
                            onDeleteTask = { id -> tasks.removeAll { it.id == id } },
                            modifier = androidx.compose.ui.Modifier.weight(1f)
                        )
                        LifeMaxxingBottomNav(
                            currentScreen = "tasks",
                            onNavigate = {},
                            onOpenCreate = { showCreateSheet = true }
                        )
                    }
                }

                if (showCreateSheet) {
                    CreateBottomSheet(
                        contextualDate = today,
                        onDismiss = { showCreateSheet = false },
                        onCreateTask = { showTaskDialog = true },
                        onCreateHabit = {},
                        onCreateGoal = {},
                        onCreateReminder = {},
                        onCreateEvent = {},
                        onCreateJournal = {}
                    )
                }
            }
        }

        // 1. Open Create sheet from center (+) FAB
        ui.onNodeWithTag("global_center_create_button").performClick()
        ui.onNodeWithTag("create_task_option").assertIsDisplayed().performClick()

        // 2. Verify validation disables Save until title is entered
        ui.onNodeWithTag("dialog_confirm_button").assertIsNotEnabled()
        ui.onNodeWithTag("task_title_input").performTextInput("Write E2E regression tests")
        ui.onNodeWithTag("dialog_confirm_button").assertIsEnabled().performClick()

        // 3. Verify saved task immediately renders in TasksScreen
        ui.onNodeWithText("Write E2E regression tests").assertIsDisplayed()
        ui.runOnIdle {
            assertEquals(1, savedTaskCount)
            assertTrue(savedTaskCount == 1)
        }
    }

    @Test
    fun endToEndReminderCreationAndOccurrenceLifecycle() {
        val today = DateUtils.today()
        var savedReminder: Reminder? = null

        ui.setContent {
            val reminders = remember { mutableStateListOf<Reminder>() }
            var showDialog by remember { mutableStateOf(true) }

            LifeMaxxingTheme {
                if (showDialog) {
                    ReminderDialog(
                        initialReminder = null,
                        defaultDate = today,
                        defaultTime = "09:30",
                        onDismiss = { showDialog = false },
                        onSave = { r ->
                            reminders.add(r)
                            savedReminder = r
                            showDialog = false
                        }
                    )
                } else {
                    RemindersScreen(
                        reminders = reminders,
                        allReminders = reminders,
                        onNewReminder = { showDialog = true },
                        onEditReminder = {},
                        onDeleteReminder = {},
                        onTestSound = {}
                    )
                }
            }
        }

        ui.onNodeWithTag("reminder_title_input").performTextInput("Hydration break")
        ui.onNodeWithTag("dialog_confirm_button").assertIsEnabled().performClick()
        ui.onNodeWithText("Hydration break").assertIsDisplayed()

        ui.runOnIdle {
            val created = savedReminder!!
            assertEquals("Hydration break", created.title)
            val occurrences = ReminderLifecycleManager.getOccurrencesForDate(listOf(created), today)
            assertTrue("Created reminder should produce an occurrence for today", occurrences.isNotEmpty())
            // Verify hardware alarm mute helper is safe to invoke when no alarm is ringing
            ReminderReceiver.stopAlarmAudio()
            assertFalse(ReminderReceiver.isAlarmPlaying())
        }
    }

    @Test
    fun themeSwitchingPreservesFlatLightAndDarkTokens() {
        val darkMode = mutableStateOf(false)
        var observedBg = LightBg

        ui.setContent {
            LifeMaxxingTheme(darkTheme = darkMode.value) {
                observedBg = AppThemeTokens.semantic.bg
            }
        }

        ui.runOnIdle { assertEquals(LightBg, observedBg) }
        ui.runOnIdle { darkMode.value = true }
        ui.runOnIdle { assertEquals(DarkBg, observedBg) }
    }
}
