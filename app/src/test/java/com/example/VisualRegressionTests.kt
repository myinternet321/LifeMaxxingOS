package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.InsightItem
import com.example.data.model.NextBestAction
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.ui.components.LifeMaxxingBottomNav
import com.example.ui.screens.AreasScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.LifeMaxxingTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w390dp-h844dp")
class VisualRegressionTests {

    @get:Rule
    val ui = createAndroidComposeRule<ComponentActivity>()

    private val fixedDate = "2026-12-28"
    private val sampleAreas = listOf(
        Area(id = "ai", name = "AI Engineering", icon = "code", weight = 3, active = true),
        Area(id = "health", name = "Health & Physique", icon = "fitness", weight = 2, active = true)
    )
    private val sampleTasks = listOf(
        Task(id = "t1", title = "Optimize vector index", cat = "ai", date = fixedDate, time = "09:00", priority = "High", done = false, notes = "Sub-50ms p95"),
        Task(id = "t2", title = "Strength session", cat = "health", date = fixedDate, time = "17:30", priority = "Medium", done = true)
    )
    private val sampleHabits = listOf(Habit(id = "h1", name = "Deep work block", cat = "ai", target = 5, active = true))
    private val sampleHabitLogs = listOf(HabitLog(id = "hl1", habitId = "h1", date = fixedDate))
    private val sampleGoals = listOf(Goal(id = "g1", title = "Ship AI agent v2", cat = "ai", progress = 70, status = "active", deadline = "2027-01-30"))
    private val sampleEvents = listOf(ScheduleEvent(id = "e1", title = "Architecture Sprint", cat = "ai", date = fixedDate, start = "09:00", end = "11:00"))
    private val sampleReminders = listOf(Reminder(id = "r1", title = "Evening wind down", time = "21:30", date = fixedDate, repeat = "daily", enabled = true, status = "upcoming", priority = "High", cat = "health"))
    private val sampleInsights = listOf(InsightItem(type = "good", title = "Strong focus", text = "Execution is on track."))

    @Test
    fun captureBottomNavLightAndDark() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = false) {
                LifeMaxxingBottomNav(currentScreen = "dashboard", onNavigate = {}, onOpenCreate = {})
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/bottom_nav_light.png")
    }

    @Test
    fun captureBottomNavDark() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = true) {
                LifeMaxxingBottomNav(currentScreen = "dashboard", onNavigate = {}, onOpenCreate = {})
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/bottom_nav_dark.png")
    }

    @Test
    fun captureDashboardLight() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = false) {
                DashboardScreen(
                    tasks = sampleTasks, habits = sampleHabits, habitLogs = sampleHabitLogs,
                    goals = sampleGoals, areas = sampleAreas, events = sampleEvents,
                    reminders = sampleReminders, habitScore = 80, goalScore = 70,
                    balanceScore = 85, lifeScore = 78,
                    nextBestAction = NextBestAction("Focus on Optimize vector index", sampleTasks.first()),
                    insights = sampleInsights, areaScoreCalculator = { 80 },
                    onNavigate = {}, onOpenArea = {}, onOpenGoal = {}, onOpenReminder = {},
                    onOpenEvent = {}, onOpenTask = {}, onToggleTask = {},
                    onToggleHabit = { _, _ -> }, onNewTask = {}, onNewReminder = {},
                    onOpenReminders = {}, onOpenMore = {}
                )
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/home_dashboard_light.png")
    }

    @Test
    fun captureDashboardDark() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = true) {
                DashboardScreen(
                    tasks = sampleTasks, habits = sampleHabits, habitLogs = sampleHabitLogs,
                    goals = sampleGoals, areas = sampleAreas, events = sampleEvents,
                    reminders = sampleReminders, habitScore = 80, goalScore = 70,
                    balanceScore = 85, lifeScore = 78,
                    nextBestAction = NextBestAction("Focus on Optimize vector index", sampleTasks.first()),
                    insights = sampleInsights, areaScoreCalculator = { 80 },
                    onNavigate = {}, onOpenArea = {}, onOpenGoal = {}, onOpenReminder = {},
                    onOpenEvent = {}, onOpenTask = {}, onToggleTask = {},
                    onToggleHabit = { _, _ -> }, onNewTask = {}, onNewReminder = {},
                    onOpenReminders = {}, onOpenMore = {}
                )
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/home_dashboard_dark.png")
    }

    @Test
    fun captureTasksAndMoreLight() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = false) {
                TasksScreen(
                    tasks = sampleTasks, areas = sampleAreas, reminders = sampleReminders,
                    searchQuery = "", areaFilter = "all", statusFilter = "all",
                    onSearchChange = {}, onAreaFilterChange = {}, onStatusFilterChange = {},
                    onNewTask = {}, onEditTask = {}, onToggleTask = {}, onDeleteTask = {}
                )
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/tasks_screen_light.png")
    }

    @Test
    fun captureMoreDark() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = true) {
                MoreScreen(areas = sampleAreas, onNavigate = {}, onOpenArea = {})
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/more_screen_dark.png")
    }

    @Test
    fun captureCalendarLight() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = false) {
                CalendarScreen(
                    tasks = sampleTasks, habits = sampleHabits, habitLogs = sampleHabitLogs,
                    events = sampleEvents, reminders = sampleReminders, areas = sampleAreas,
                    journalEntries = emptyList(), goals = sampleGoals, contextualDate = fixedDate,
                    onToggleTask = {}, onNewTask = {}, onNewEvent = {}, onSaveDayNote = { _, _ -> }
                )
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/calendar_screen_light.png")
    }

    @Test
    fun captureRemindersDark() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = true) {
                RemindersScreen(
                    reminders = sampleReminders, allReminders = sampleReminders,
                    tasks = sampleTasks, goals = sampleGoals, areas = sampleAreas,
                    onNewReminder = {}, onEditReminder = {}, onDeleteReminder = {}, onTestSound = {}
                )
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/reminders_screen_dark.png")
    }

    @Test
    fun captureHabitsAndGoalsLight() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = false) {
                HabitsScreen(
                    habits = sampleHabits, habitLogs = sampleHabitLogs, areas = sampleAreas,
                    onNewHabit = {}, onEditHabit = {}, onToggleHabitToday = {}, onDeleteHabit = {}
                )
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/habits_screen_light.png")
    }

    @Test
    fun captureGoalsDark() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = true) {
                GoalsScreen(
                    goals = sampleGoals, areas = sampleAreas,
                    onNewGoal = {}, onEditGoal = {}, onDeleteGoal = {}
                )
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/goals_screen_dark.png")
    }

    @Test
    fun captureScheduleAndAreasLight() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = false) {
                ScheduleScreen(
                    events = sampleEvents, areas = sampleAreas,
                    onNewEvent = {}, onEditEvent = {}, onDeleteEvent = {}
                )
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/schedule_screen_light.png")
    }

    @Test
    fun captureAreasAndSettingsDark() {
        ui.setContent {
            LifeMaxxingTheme(darkTheme = true) {
                SettingsScreen(
                    isDarkTheme = true, onToggleTheme = {}, themeMode = "dark", onSetThemeMode = {},
                    selectedSound = "default", onSelectSound = {}, customSoundUri = "", customSoundName = "",
                    onSetCustomSound = { _, _ -> }, onClearCustomSound = {}, vibrationEnabled = true,
                    onToggleVibration = {}, notificationVolume = 80, onVolumeChange = {},
                    onTestSelectedSound = {}, onNavigate = {}, onTestNotificationNow = {}
                )
            }
        }
        ui.onRoot().captureRoboImage("src/test/screenshots/settings_screen_dark.png")
    }
}
