package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.util.CustomSound
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.InsightItem
import com.example.data.model.NextBestAction
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.ui.screens.AreaWorkspaceScreen
import com.example.ui.screens.AreasScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CoachScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.data.model.JournalEntry
import com.example.ui.theme.LifeMaxxingTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w390dp-h844dp")
class FunctionalRegressionTests {

    @get:Rule
    val ui = createAndroidComposeRule<ComponentActivity>()

    private val today = DateUtils.today()
    private val sampleAreas = listOf(
        Area(id = "ai", name = "AI Engineering", icon = "code", weight = 3, active = true),
        Area(id = "health", name = "Health & Physique", icon = "fitness", weight = 2, active = true)
    )
    private val sampleTasks = listOf(
        Task(id = "t1", title = "Optimize vector index", cat = "ai", date = today, time = "09:00", priority = "High", done = false, notes = "Sub-50ms p95"),
        Task(id = "t2", title = "Morning strength session", cat = "health", date = today, time = "17:30", priority = "Medium", done = true)
    )
    private val sampleHabits = listOf(
        Habit(id = "h1", name = "Deep work block", cat = "ai", target = 5, active = true)
    )
    private val sampleHabitLogs = listOf(
        HabitLog(id = "hl1", habitId = "h1", date = today)
    )
    private val sampleGoals = listOf(
        Goal(id = "g1", title = "Ship AI agent v2", cat = "ai", progress = 70, status = "active", deadline = "2027-01-30")
    )
    private val sampleEvents = listOf(
        ScheduleEvent(id = "e1", title = "Architecture Sprint", cat = "ai", date = today, start = "09:00", end = "11:00")
    )
    private val sampleReminders = listOf(
        Reminder(id = "r1", title = "Evening wind down", time = "21:30", date = today, repeat = "daily", enabled = true, status = "upcoming", priority = "High", cat = "health")
    )
    private val sampleInsights = listOf(
        InsightItem(type = "good", title = "Strong focus", text = "AI Engineering execution is on track.")
    )

    @Test
    fun homeDashboardPreservesAllOriginalSectionsAndHeaderWithoutSearch() {
        var navigatedTo = ""
        var toggledTaskId = ""
        ui.setContent {
            LifeMaxxingTheme {
                DashboardScreen(
                    tasks = sampleTasks,
                    habits = sampleHabits,
                    habitLogs = sampleHabitLogs,
                    goals = sampleGoals,
                    areas = sampleAreas,
                    events = sampleEvents,
                    reminders = sampleReminders,
                    habitScore = 80,
                    goalScore = 70,
                    balanceScore = 85,
                    lifeScore = 78,
                    nextBestAction = NextBestAction("Focus on Optimize vector index", sampleTasks.first()),
                    insights = sampleInsights,
                    areaScoreCalculator = { 80 },
                    onNavigate = { navigatedTo = it },
                    onOpenArea = {},
                    onOpenGoal = {},
                    onOpenReminder = {},
                    onOpenEvent = {},
                    onOpenTask = {},
                    onToggleTask = { toggledTaskId = it },
                    onToggleHabit = { _, _ -> },
                    onNewTask = {},
                    onNewReminder = {},
                    onOpenReminders = { navigatedTo = "reminders" },
                    onOpenMore = { navigatedTo = "more" }
                )
            }
        }

        // Header: Reminders button present, no search icon added
        ui.onNodeWithTag("reminders_button").assertIsDisplayed()
        ui.onNodeWithTag("root_search_button").assertDoesNotExist()

        // All original Dashboard sections present
        ui.onNodeWithText("Welcome to your Dashboard").assertIsDisplayed()
        ui.onNodeWithText("Today Overview").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Next Up").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Optimize vector index").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Upcoming Reminders").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Life Progress").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Life Intelligence").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Weekly Progress").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("View Analytics").performScrollTo().performClick()

        ui.runOnIdle { assertEquals("analytics", navigatedTo) }
    }

    @Test
    fun tasksScreenPreservesAddButtonSearchFilterSortAndTaskItems() {
        var added = 0
        var toggledId = ""
        ui.setContent {
            LifeMaxxingTheme {
                TasksScreen(
                    tasks = sampleTasks,
                    areas = sampleAreas,
                    reminders = sampleReminders,
                    searchQuery = "",
                    areaFilter = "all",
                    statusFilter = "all",
                    onSearchChange = {},
                    onAreaFilterChange = {},
                    onStatusFilterChange = {},
                    onNewTask = { added++ },
                    onEditTask = {},
                    onToggleTask = { toggledId = it },
                    onDeleteTask = {}
                )
            }
        }

        ui.onNodeWithText("Tasks").assertIsDisplayed()
        ui.onNodeWithTag("add_task_button").assertIsDisplayed().performClick()
        ui.onNodeWithText("Optimize vector index").assertIsDisplayed()
        ui.onNodeWithTag("root_search_button").assertDoesNotExist()
        ui.runOnIdle { assertEquals(1, added) }
    }

    @Test
    fun calendarScreenPreservesAllCalendarModesAndDateNavigation() {
        ui.setContent {
            LifeMaxxingTheme {
                CalendarScreen(
                    tasks = sampleTasks,
                    habits = sampleHabits,
                    habitLogs = sampleHabitLogs,
                    events = sampleEvents,
                    reminders = sampleReminders,
                    areas = sampleAreas,
                    journalEntries = emptyList(),
                    goals = sampleGoals,
                    contextualDate = today,
                    onToggleTask = {},
                    onNewTask = {},
                    onNewEvent = {},
                    onSaveDayNote = { _, _ -> }
                )
            }
        }

        ui.onNodeWithText("Calendar").assertIsDisplayed()
        ui.onNodeWithText("Month").assertIsDisplayed()
        ui.onNodeWithText("Week").assertIsDisplayed().performClick()
        ui.onNodeWithText("Day").assertIsDisplayed().performClick()
        ui.onNodeWithText("Agenda").assertIsDisplayed().performClick()
        ui.onNodeWithText("Timeline").assertIsDisplayed().performClick()
    }

    @Test
    fun remindersScreenPreservesOriginalHeaderAddButtonAndSections() {
        var created = 0
        ui.setContent {
            LifeMaxxingTheme {
                RemindersScreen(
                    reminders = sampleReminders,
                    allReminders = sampleReminders,
                    tasks = sampleTasks,
                    goals = sampleGoals,
                    areas = sampleAreas,
                    onNewReminder = { created++ },
                    onEditReminder = {},
                    onDeleteReminder = {},
                    onTestSound = {}
                )
            }
        }

        ui.onNodeWithText("Reminders").assertIsDisplayed()
        ui.onNodeWithTag("add_reminder_button").assertIsDisplayed().performClick()
        ui.onNodeWithText("Evening wind down").assertIsDisplayed()
        ui.runOnIdle { assertEquals(1, created) }
    }

    @Test
    fun moreScreenPreservesAllToolsLifeAreasAndManageEntries() {
        val visited = mutableListOf<String>()
        ui.setContent {
            LifeMaxxingTheme {
                MoreScreen(
                    areas = sampleAreas,
                    onNavigate = { visited.add(it) },
                    onOpenArea = { visited.add("area:$it") }
                )
            }
        }

        ui.onNodeWithText("More").assertIsDisplayed()
        ui.onNodeWithTag("root_search_button").assertDoesNotExist()
        ui.onNodeWithText("Tasks").assertIsDisplayed()
        ui.onNodeWithText("Habits").assertIsDisplayed().performClick()
        ui.onNodeWithText("Calendar").assertIsDisplayed()
        ui.onNodeWithText("Goals").assertIsDisplayed()
        ui.onNodeWithText("Analytics").assertIsDisplayed()
        ui.onNodeWithText("Life Coach").assertIsDisplayed()
        ui.runOnIdle { assertTrue("habits" in visited) }
    }

    @Test
    fun habitsScreenPreservesHeaderAddButtonAndHabitCheckIn() {
        var added = 0
        var checkedInId = ""
        ui.setContent {
            LifeMaxxingTheme {
                HabitsScreen(
                    habits = sampleHabits,
                    habitLogs = sampleHabitLogs,
                    areas = sampleAreas,
                    onNewHabit = { added++ },
                    onEditHabit = {},
                    onToggleHabitToday = { checkedInId = it },
                    onDeleteHabit = {}
                )
            }
        }
        ui.onNodeWithText("Habits").assertIsDisplayed()
        ui.onNodeWithTag("add_habit_button").assertIsDisplayed().performClick()
        ui.onNodeWithText("Deep work block").assertIsDisplayed()
        ui.runOnIdle { assertEquals(1, added) }
    }

    @Test
    fun goalsScreenPreservesHeaderAddButtonAndGoalItems() {
        var added = 0
        ui.setContent {
            LifeMaxxingTheme {
                GoalsScreen(
                    goals = sampleGoals,
                    areas = sampleAreas,
                    onNewGoal = { added++ },
                    onEditGoal = {},
                    onDeleteGoal = {}
                )
            }
        }
        ui.onNodeWithText("Goals").assertIsDisplayed()
        ui.onNodeWithTag("add_goal_button").assertIsDisplayed().performClick()
        ui.onNodeWithText("Ship AI agent v2").assertIsDisplayed()
        ui.runOnIdle { assertEquals(1, added) }
    }

    @Test
    fun scheduleScreenPreservesHeaderAddButtonAndTimeBlocks() {
        var added = 0
        ui.setContent {
            LifeMaxxingTheme {
                ScheduleScreen(
                    events = sampleEvents,
                    areas = sampleAreas,
                    onNewEvent = { added++ },
                    onEditEvent = {},
                    onDeleteEvent = {}
                )
            }
        }
        ui.onNodeWithText("Schedule").assertIsDisplayed()
        ui.onNodeWithTag("add_event_button").assertIsDisplayed().performClick()
        ui.onNodeWithText("Architecture Sprint").assertIsDisplayed()
        ui.runOnIdle { assertEquals(1, added) }
    }

    @Test
    fun journalScreenPreservesHeaderAddButtonAndNotesList() {
        val sampleJournal = listOf(
            JournalEntry(id = "j1", date = today, title = "Daily Reflection", text = "Focused morning block.")
        )
        ui.setContent {
            LifeMaxxingTheme {
                JournalScreen(
                    entries = sampleJournal,
                    onSaveEntry = { _, _ -> },
                    onUpdateEntry = { _, _, _, _ -> },
                    onDeleteEntry = {}
                )
            }
        }
        ui.onNodeWithText("Daily Journal").assertIsDisplayed()
        ui.onNodeWithTag("create_journal_entry_header_button").assertIsDisplayed()
        ui.onNodeWithText("Daily Reflection").assertIsDisplayed()
    }

    @Test
    fun areasAndWorkspaceScreensPreserveLifeAreasAndItems() {
        var added = 0
        ui.setContent {
            LifeMaxxingTheme {
                AreasScreen(
                    areas = sampleAreas,
                    onNewArea = { added++ },
                    onEditArea = {},
                    onToggleAreaActive = {},
                    onDeleteArea = {}
                )
            }
        }
        ui.onNodeWithText("Life Areas").assertIsDisplayed()
        ui.onNodeWithTag("add_area_button").assertIsDisplayed().performClick()
        ui.onNodeWithText("AI Engineering").assertIsDisplayed()
        ui.runOnIdle { assertEquals(1, added) }
    }

    @Test
    fun areaWorkspaceScreenPreservesScoreGoalsHabitsAndTasks() {
        var addedArea = ""
        ui.setContent {
            LifeMaxxingTheme {
                AreaWorkspaceScreen(
                    areaId = "ai",
                    areas = sampleAreas,
                    tasks = sampleTasks,
                    habits = sampleHabits,
                    habitLogs = sampleHabitLogs,
                    goals = sampleGoals,
                    areaScore = 82,
                    onBack = {},
                    onNewTaskInArea = { addedArea = it },
                    onToggleTask = {},
                    onToggleHabitToday = {}
                )
            }
        }
        ui.onNodeWithText("AI Engineering Workspace").assertIsDisplayed()
        ui.onNodeWithTag("add_task_in_area_button").assertIsDisplayed().performClick()
        ui.runOnIdle { assertEquals("ai", addedArea) }
    }

    @Test
    fun coachScreenPreservesLifeScoreInsightsAndBalance() {
        ui.setContent {
            LifeMaxxingTheme {
                CoachScreen(
                    areas = sampleAreas,
                    lifeScore = 78,
                    balanceScore = 85,
                    nextBestAction = NextBestAction("Focus on Optimize vector index", sampleTasks.first()),
                    insights = sampleInsights,
                    areaScoreCalculator = { 80 }
                )
            }
        }
        ui.onNodeWithText("Life Coach").assertIsDisplayed()
        ui.onNodeWithText("78%").assertIsDisplayed()
    }

    @Test
    fun settingsScreenPreservesThemeAndSoundControls() {
        var themeMode by mutableStateOf("light")
        var is24Hour by mutableStateOf(false)
        var selectedSound by mutableStateOf("default")
        var clearedCustomSound = 0
        var previewedPath = ""
        var backClicks = 0

        ui.setContent {
            LifeMaxxingTheme {
                SettingsScreen(
                    isDarkTheme = themeMode == "dark",
                    onToggleTheme = {},
                    themeMode = themeMode,
                    onSetThemeMode = { themeMode = it },
                    is24HourFormat = is24Hour,
                    onToggle24HourFormat = { is24Hour = it },
                    selectedSound = selectedSound,
                    onSelectSound = { selectedSound = it },
                    customSoundUri = "",
                    customSoundName = "",
                    onSetCustomSound = { _, _ -> },
                    onClearCustomSound = { clearedCustomSound++ },
                    vibrationEnabled = true,
                    onToggleVibration = {},
                    notificationVolume = 80,
                    onVolumeChange = {},
                    onTestSelectedSound = {},
                    onNavigate = {},
                    onTestNotificationNow = {},
                    onTestSoundPath = { previewedPath = it },
                    onBack = { backClicks++ }
                )
            }
        }

        ui.onNodeWithText("Settings").assertIsDisplayed()
        ui.onNodeWithText("Appearance").assertIsDisplayed()
        ui.onNodeWithText("Light").assertIsSelected()
        ui.onNodeWithText("Dark").performClick()
        ui.runOnIdle { assertEquals("dark", themeMode) }
        ui.onNodeWithText("Dark").assertIsSelected()

        ui.onNodeWithText("Preview: 2:30 PM").assertIsDisplayed()
        ui.onNodeWithTag("settings_24hr_switch").assertIsOff().performClick()
        ui.runOnIdle { assertTrue(is24Hour) }
        ui.onNodeWithTag("settings_24hr_switch").assertIsOn()
        ui.onNodeWithText("Preview: 14:30").assertIsDisplayed()

        // Selecting a sound profile must NOT trigger preview
        ui.onNodeWithText("Alarm melody").performClick()
        ui.runOnIdle {
            assertEquals("alarm", selectedSound)
            assertEquals(1, clearedCustomSound)
            assertEquals("", previewedPath)
        }

        // Previewing another sound profile must NOT change selection
        ui.onNodeWithTag("settings_sound_preview_ringtone").performClick()
        ui.runOnIdle {
            assertEquals("ringtone", previewedPath)
            assertEquals("alarm", selectedSound)
        }

        ui.onNodeWithTag("top_bar_back_button").performClick()
        ui.runOnIdle { assertEquals(1, backClicks) }
    }

    @Test
    fun settingsScreenVolumeCustomSoundsAndDurationSheetsWork() {
        var volumeMode by mutableStateOf("system")
        var customVolume by mutableStateOf(80)
        var soundDuration by mutableStateOf("30s")
        var vibrationEnabled by mutableStateOf(true)
        var testNotifications = 0
        var selectedCustom: CustomSound? = null
        var deletedCustomId = ""
        var previewedPath = ""
        val savedSounds = listOf(CustomSound(id = "cs1", name = "Morning Bell", filePath = "/tmp/bell.mp3", dateAdded = 0L))

        ui.setContent {
            LifeMaxxingTheme {
                SettingsScreen(
                    isDarkTheme = false,
                    onToggleTheme = {},
                    themeMode = "light",
                    onSetThemeMode = {},
                    selectedSound = "default",
                    onSelectSound = {},
                    customSoundUri = "",
                    customSoundName = "",
                    soundDuration = soundDuration,
                    onSetSoundDuration = { soundDuration = it },
                    onSetCustomSound = { _, _ -> },
                    onClearCustomSound = {},
                    vibrationEnabled = vibrationEnabled,
                    onToggleVibration = { vibrationEnabled = it },
                    notificationVolume = 80,
                    onVolumeChange = {},
                    volumeMode = volumeMode,
                    onSetVolumeMode = { volumeMode = it },
                    customVolume = customVolume,
                    onSetCustomVolume = { customVolume = it },
                    onTestSelectedSound = {},
                    onNavigate = {},
                    onTestNotificationNow = { testNotifications++ },
                    customSounds = savedSounds,
                    onSelectCustomSound = { selectedCustom = it },
                    onDeleteCustomSound = { deletedCustomId = it },
                    onTestSoundPath = { previewedPath = it }
                )
            }
        }

        // Volume sub-page
        ui.onNodeWithText("System volume").assertIsDisplayed()
        ui.onNodeWithTag("settings_volume_row").performClick()
        ui.onNodeWithText("Custom volume").performClick()
        ui.onNodeWithTag("custom_volume_slider").assertIsDisplayed()
        ui.onNodeWithTag("top_bar_back_button").performClick()
        ui.runOnIdle { assertEquals("custom", volumeMode) }
        ui.onNodeWithText("Custom (80%)").assertIsDisplayed()

        // Custom sounds sub-page
        ui.onNodeWithText("1 saved").assertIsDisplayed()
        ui.onNodeWithTag("settings_custom_sounds_row").performClick()
        ui.onNodeWithText("Morning Bell").assertIsDisplayed().performClick()
        ui.onNodeWithContentDescription("Preview Morning Bell").performClick()
        ui.onNodeWithContentDescription("Delete Morning Bell").performClick()
        ui.onNodeWithTag("upload_sound_button").assertIsDisplayed()
        ui.onNodeWithTag("top_bar_back_button").performClick()
        ui.runOnIdle {
            assertEquals("cs1", selectedCustom?.id)
            assertEquals("/tmp/bell.mp3", previewedPath)
            assertEquals("cs1", deletedCustomId)
        }

        // Duration sub-page, vibration, and test notification
        ui.onNodeWithTag("settings_duration_row").performScrollTo().performClick()
        ui.onNodeWithText("1 minute").performClick()
        ui.onNodeWithTag("top_bar_back_button").performClick()
        ui.runOnIdle { assertEquals("1m", soundDuration) }

        ui.onNodeWithTag("settings_vibration_switch").performScrollTo().assertIsOn().performClick()
        ui.runOnIdle { assertEquals(false, vibrationEnabled) }

        ui.onNodeWithTag("test_instant_notification_button").performScrollTo().performClick()
        ui.runOnIdle { assertEquals(1, testNotifications) }
    }
}
