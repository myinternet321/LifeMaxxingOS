package com.example

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.library.atomic.Checkbox
import com.example.ui.components.library.atomic.CountBadge
import com.example.ui.components.library.atomic.DestructiveButton
import com.example.ui.components.library.atomic.EyebrowText
import com.example.ui.components.library.atomic.FilterChip
import com.example.ui.components.library.atomic.NotificationBadge
import com.example.ui.components.library.atomic.PrimaryButton
import com.example.ui.components.library.atomic.PriorityBadge
import com.example.ui.components.library.atomic.RemovableTag
import com.example.ui.components.library.atomic.SearchField
import com.example.ui.components.library.atomic.SecondaryButton
import com.example.ui.components.library.atomic.SegmentedControl
import com.example.ui.components.library.atomic.StatusChip
import com.example.ui.components.library.atomic.Switch
import com.example.ui.components.library.composite.Breadcrumb
import com.example.ui.components.library.composite.ExpandableCard
import com.example.ui.components.library.composite.GoalCard
import com.example.ui.components.library.composite.HabitCard
import com.example.ui.components.library.composite.HabitStreak
import com.example.ui.components.library.composite.NavigationListItem
import com.example.ui.components.library.composite.ProgressSummary
import com.example.ui.components.library.composite.ReminderCard
import com.example.ui.components.library.composite.ScheduleCard
import com.example.ui.components.library.composite.TaskCard
import com.example.ui.components.library.composite.TaskListItem
import com.example.ui.components.library.layout.CharacterCounter
import com.example.ui.components.library.layout.DateTimeSelector
import com.example.ui.components.library.layout.FormContainer
import com.example.ui.components.library.layout.TwoColumnGrid
import com.example.ui.components.library.layout.ValidationMessage
import com.example.ui.components.library.specialized.AnalyticsChart
import com.example.ui.components.library.specialized.CalendarDateNavigator
import com.example.ui.components.library.specialized.CalendarDayData
import com.example.ui.components.library.specialized.CalendarMonthView
import com.example.ui.components.library.specialized.DailySummary
import com.example.ui.components.library.specialized.ProfileHeader
import com.example.ui.components.library.specialized.ReminderNotification
import com.example.ui.components.library.specialized.TrendIndicator
import com.example.ui.components.library.specialized.WeeklyHabitGrid
import com.example.ui.theme.LifeMaxxingTheme
import com.example.ui.components.PriorityKind
import com.example.ui.components.ChipStyle
import com.example.ui.components.StatusKind
import com.example.ui.components.priorityKindFor
import com.example.ui.components.priorityLabelFor
import com.example.ui.components.priorityStyleFor
import com.example.ui.components.statusKindFor
import com.example.ui.components.statusStyleFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w390dp-h844dp")
class ComponentLibraryTests {

    @get:Rule
    val ui = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun checkboxHasRealTargetAndPreservesDisabledAndCheckedSemantics() {
        var changes = 0
        ui.setContent {
            LifeMaxxingTheme {
                var checked by remember { mutableStateOf(false) }
                Column {
                    Checkbox(checked, { checked = it; changes++ }, Modifier.testTag("enabled-check"), "Done")
                    Checkbox(false, { changes++ }, Modifier.testTag("disabled-check"), "Unavailable", enabled = false)
                }
            }
        }
        val enabled = ui.onNodeWithTag("enabled-check")
        val bounds = enabled.getUnclippedBoundsInRoot()
        assertTrue(bounds.right - bounds.left >= 48.dp && bounds.bottom - bounds.top >= 48.dp)
        // The tagged row is the interaction target. Its separate unmerged Icon
        // must remain 24dp; querying that same merged tag cannot prove icon size.
        listOf("enabled-check" to "Done", "disabled-check" to "Unavailable").forEach { (tag, label) ->
            val icon = ui.onNode(
                hasContentDescription(label) and hasAnyAncestor(hasTestTag(tag)) and
                    !hasClickAction() and SemanticsMatcher("Leaf checkbox icon, not a merging ancestor") {
                        it.children.isEmpty()
                    },
                useUnmergedTree = true
            ).getUnclippedBoundsInRoot()
            assertEquals("$tag icon width", 22f, (icon.right - icon.left).value, 0.5f)
            assertEquals("$tag icon height", 22f, (icon.bottom - icon.top).value, 0.5f)
        }
        val disabledBounds = ui.onNodeWithTag("disabled-check").getUnclippedBoundsInRoot()
        assertTrue(
            "Disabled checkbox must retain its 48dp target: $disabledBounds",
            disabledBounds.right - disabledBounds.left >= 48.dp &&
                disabledBounds.bottom - disabledBounds.top >= 48.dp
        )
        enabled.assertIsOff().performClick().assertIsOn()
        ui.onNodeWithTag("disabled-check").assertIsNotEnabled().assertIsOff().performClick()
        ui.runOnIdle { assertEquals(1, changes) }
    }

    @Test
    fun atomicComponentsRenderAndHandleInteractionsInLightMode() {
        var primaryClicks = 0
        var removedTag = false
        var selectedSegment = "Active"
        var switchState = false

        ui.setContent {
            LifeMaxxingTheme(darkTheme = false) {
                var checked by remember { mutableStateOf(false) }
                var segment by remember { mutableStateOf("Active") }
                var filterSelected by remember { mutableStateOf(false) }
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    EyebrowText("Foundation")
                    PrimaryButton("Save changes", onClick = { primaryClicks++ })
                    SecondaryButton("Cancel", onClick = {})
                    DestructiveButton("Delete", onClick = {})
                    Checkbox(checked = checked, onCheckedChange = { checked = it }, label = "Mark done")
                    Switch(checked = switchState, onCheckedChange = { switchState = it }, label = "Vibration")
                    SegmentedControl(listOf("Active", "Completed"), segment, { segment = it; selectedSegment = it })
                    FilterChip("Today", selected = filterSelected, onClick = { filterSelected = !filterSelected })
                    PriorityBadge("High")
                    CountBadge(5)
                    NotificationBadge(2)
                    RemovableTag("Focus", onRemove = { removedTag = true })
                    SearchField(query = "", onQueryChange = {}, placeholder = "Search library")
                }
            }
        }

        ui.onNodeWithText("Save changes").assertIsDisplayed().performClick()
        ui.onNodeWithText("Completed").performClick()
        ui.onNodeWithText("Vibration").performClick()
        ui.onNodeWithContentDescription("Remove Focus").performClick()

        ui.runOnIdle {
            assertEquals(1, primaryClicks)
            assertEquals("Completed", selectedSegment)
            assertTrue(switchState)
            assertTrue(removedTag)
        }
    }

    @Test
    fun compositeCardsAndListsRenderAndExpandInDarkMode() {
        var expandedClicked = false
        var navClicked = 0
        ui.setContent {
            LifeMaxxingTheme(darkTheme = true) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Breadcrumb(listOf("More", "Areas", "AI"), {})
                    TaskCard("Ship library", "High", false, {}, tags = listOf("UI"))
                    HabitCard("Deep work", 4, 5, false, {})
                    GoalCard("Release v10", 75)
                    ReminderCard("Standup", "9:00 AM", "Medium", false, {})
                    ScheduleCard("Design sprint", "10:00 AM", "28 Dec", endTimeLabel = "11:30 AM")
                    TaskListItem("Compact task", "AI · 9:00 AM", "Low", false, {}, {})
                    NavigationListItem(Icons.Default.Notifications, "Alerts", "Manage sounds", onClick = { navClicked++ })
                    ProgressSummary("Weekly", 4, 5)
                    HabitStreak(6)
                    ExpandableCard("Details") {
                        expandedClicked = true
                        EyebrowText("Expanded body")
                    }
                }
            }
        }

        ui.onNodeWithText("Ship library").assertIsDisplayed()
        ui.onNodeWithText("Alerts").performScrollTo().performClick()
        ui.onNodeWithText("Details").performScrollTo().performClick()
        ui.onNodeWithText("EXPANDED BODY").performScrollTo().assertIsDisplayed()
        ui.runOnIdle {
            assertEquals(1, navClicked)
            assertTrue(expandedClicked)
        }
    }

    @Test
    fun layoutFormAndSpecializedComponentsRenderAndInteract() {
        var selectedDay = "2026-12-28"
        var snoozed = 0
        var completed = 0
        val sampleDays = (1..7).map { d ->
            CalendarDayData(iso = "2026-12-${21 + d}", dayNumber = 21 + d, inMonth = true, hasEvents = d % 2 == 0)
        }

        ui.setContent {
            LifeMaxxingTheme(darkTheme = false) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    ProfileHeader("LM", "Welcome back", "LifeMaxxing")
                    FormContainer {
                        DateTimeSelector("2026-12-28", "09:30", {}, {})
                        ValidationMessage("Required field")
                        CharacterCounter(10, 50)
                    }
                    TwoColumnGrid(listOf("A", "B")) { item, mod ->
                        SecondaryButton(item, onClick = {}, modifier = mod)
                    }
                    CalendarDateNavigator("2026-12-28", {}, {})
                    CalendarMonthView("December 2026", sampleDays, selectedDay, { selectedDay = it }, {})
                    DailySummary("Monday, Dec 28", 2, 4, 3, 3, 5)
                    WeeklyHabitGrid(listOf("Mo" to true, "Tu" to false, "We" to true))
                    ReminderNotification("Hydrate", "2:00 PM", onComplete = { completed++ }, onSnooze = { snoozed++ })
                    AnalyticsChart("Focus Hours", listOf("Mo" to 4f, "Tu" to 6f, "We" to 5f))
                    TrendIndicator(14)
                }

            }
        }

        ui.onNodeWithText("LifeMaxxing").assertIsDisplayed()
        ui.onNodeWithText("24").performScrollTo().performClick()
        ui.onNodeWithText("Snooze").performScrollTo().performClick()
        ui.onNodeWithText("Complete").performScrollTo().performClick()

        ui.runOnIdle {
            assertEquals("2026-12-24", selectedDay)
            assertEquals(1, snoozed)
            assertEquals(1, completed)
        }
    }

    @Test
    fun semanticChipTypedLabelsAndStringLabelsAreStable() {
        ui.setContent {
            LifeMaxxingTheme {
                Column {
                    StatusChip(StatusKind.Scheduled)
                    StatusChip(StatusKind.InProgress)
                    StatusChip(StatusKind.Completed)
                    StatusChip(StatusKind.Overdue)
                    StatusChip("scheduled")
                    StatusChip("In progress")
                    StatusChip("Caller status")
                    PriorityBadge(PriorityKind.Urgent)
                    PriorityBadge(PriorityKind.High)
                    PriorityBadge(PriorityKind.Medium)
                    PriorityBadge(PriorityKind.Low)
                    PriorityBadge("Custom priority")
                }
            }
        }

        listOf("Scheduled", "In Progress", "Completed", "Overdue", "scheduled", "In progress", "Caller status")
            .forEach { ui.onNodeWithText(it).assertIsDisplayed() }
        listOf("Urgent", "High", "Medium", "Low", "Custom priority")
            .forEach { ui.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun priorityStringNormalizationMatchesTypedPriorityPresentation() {
        PriorityKind.values().forEach { typed ->
            val imported = priorityKindFor(priorityLabelFor(typed))
            assertEquals(typed, imported)
            assertEquals(priorityStyleFor(typed), priorityStyleFor(imported!!))
        }
        assertEquals(PriorityKind.High, priorityKindFor("  HIGH "))
    }

    @Test
    fun statusStringAliasesRetainLegacyStylesAndTypedMappings() {
        assertEquals(StatusKind.Overdue, statusKindFor("urgent"))
        assertEquals(StatusKind.Due, statusKindFor(" HIGH "))
        assertEquals(ChipStyle.Late, statusStyleFor("urgent"))
        assertEquals(ChipStyle.High, statusStyleFor("high"))

        assertEquals(ChipStyle.Good, statusStyleFor(StatusKind.Completed))
        assertEquals(ChipStyle.Late, statusStyleFor(StatusKind.Overdue))
        assertEquals(ChipStyle.High, statusStyleFor(StatusKind.Due))
        assertEquals(ChipStyle.Accent, statusStyleFor(StatusKind.Upcoming))
        assertEquals(ChipStyle.Accent, statusStyleFor(StatusKind.Scheduled))
        assertEquals(ChipStyle.Accent, statusStyleFor(StatusKind.InProgress))
        assertEquals(ChipStyle.High, statusStyleFor(StatusKind.Paused))
    }

}
