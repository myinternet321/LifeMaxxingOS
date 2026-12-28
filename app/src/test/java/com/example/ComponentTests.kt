package com.example

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import com.example.data.model.Task
import com.example.ui.screens.TasksScreen
import java.io.File
import javax.imageio.ImageIO
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import org.robolectric.annotation.GraphicsMode
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.ui.components.AppSegmentedTabs
import com.example.ui.components.AppSwitchRow
import com.example.ui.components.AppTopBar
import com.example.ui.components.CategoryCard
import com.example.ui.components.CreateBottomSheet
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LifeMaxxingBottomNav
import com.example.ui.components.LifeMaxxingHeader
import com.example.ui.components.MultiSelectState
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatCard
import com.example.ui.components.ToolTile
import com.example.ui.components.UnifiedItemCard
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkPrimary
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.LifeMaxxingTheme
import com.example.ui.theme.LightBg
import com.example.ui.theme.LightPrimary
import com.example.ui.theme.LightSurface
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Compose 1.7.2 compares integer layout size with float paragraph dimensions in
 * hasVisualOverflow. Allow only <= 1 physical pixel of measurement rounding;
 * never waive truncation, ellipsis, maxLines exhaustion, or meaningful clipping.
 * Line coordinates are relative to the paragraph constraint, even when the
 * layout size is tight. Check occupied span against that size and coordinates
 * against the paragraph constraint.
 * These are layout assertions, not glyph/raster verification (see Roborazzi evidence).
 */
internal fun assertCompleteTextFitsLayout(layout: TextLayoutResult, expectedText: String) {
    val paragraph = layout.multiParagraph
    val dimensions = "text='$expectedText', size=${layout.size.width}x${layout.size.height}px, " +
        "paragraph=${paragraph.width}x${paragraph.height}px, " +
        "lines=${layout.lineCount}, maxLines=${layout.layoutInput.maxLines}"
    assertEquals("Layout must contain the exact complete text; $dimensions", expectedText, layout.layoutInput.text.text)
    assertTrue("Text must have a laid-out line; $dimensions", layout.lineCount > 0)
    assertFalse("Text must not exceed maxLines; $dimensions", paragraph.didExceedMaxLines)
    assertTrue("Line count must stay within maxLines; $dimensions", layout.lineCount <= layout.layoutInput.maxLines)
    assertEquals(
        "Last line must consume all text; $dimensions",
        expectedText.length,
        layout.getLineEnd(layout.lineCount - 1, visibleEnd = false)
    )
    for (line in 0 until layout.lineCount) {
        assertFalse("Line $line must not be ellipsized; $dimensions", layout.isLineEllipsized(line))
        val left = layout.getLineLeft(line)
        val right = layout.getLineRight(line)
        val span = right - left
        assertTrue(
            "Line $line must have a positive occupied span fitting the tight size: span=$span; $dimensions",
            span > 0f && span <= layout.size.width.toFloat() + 1f
        )
        assertTrue(
            "Line $line must stay within the paragraph constraint: left=$left, right=$right; $dimensions",
            left >= -1f && right <= paragraph.width + 1f
        )
    }
    assertTrue(
        "Paragraph height must fit with <=1px rounding tolerance; $dimensions",
        paragraph.height <= layout.size.height.toFloat() + 1f
    )
}

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalRoborazziApi::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w390dp-h844dp")
class ComponentTests {

    @get:Rule
    val ui = createAndroidComposeRule<ComponentActivity>()

    private fun textLayout(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        ui.onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single()
    }

    private fun captureEvidence(node: SemanticsNodeInteraction, name: String): File {
        // Fresh run evidence under build/, never an approved or regenerated baseline.
        val evidence = File("build/reports/styling-qa/$name.png")
        checkNotNull(evidence.parentFile).mkdirs()
        if (evidence.exists()) assertTrue(evidence.delete())
        node.captureRoboImage(
            evidence.absolutePath,
            roborazziOptions = RoborazziOptions(taskType = RoborazziTaskType.Record)
        )
        assertTrue("Roborazzi must produce fresh evidence: $evidence", evidence.isFile)
        return evidence
    }

    @Test
    fun actualTasksLightUsesReferenceHierarchyAndPreservesCallbacks() = verifyActualTasks(false)

    @Test
    fun actualTasksDarkUsesReferenceHierarchyAndPreservesCallbacks() = verifyActualTasks(true)

    @Test
    fun sharedPriorityBadgeUsesBadgeHeightToken() {
        ui.setContent {
            LifeMaxxingTheme {
                PriorityBadge("High", modifier = Modifier.testTag("priority_badge"))
            }
        }
        val badge = ui.onNodeWithTag("priority_badge", useUnmergedTree = true)
            .assertIsDisplayed().getUnclippedBoundsInRoot()
        assertEquals(23f, (badge.bottom - badge.top).value, 0.5f)
        assertTrue(badge.right > badge.left)
        assertCompleteTextFitsLayout(textLayout("High"), "High")
    }

    private fun verifyActualTasks(dark: Boolean) {
        val task = Task(
            id = "styling-task", title = "Review focused work", cat = "",
            date = "", time = "", priority = "High", done = false,
            notes = "Review the results with the team."
        )
        var added = 0
        var edited = ""
        var toggled = ""
        var reminded = ""
        var status = ""
        var query = ""
        ui.setContent {
            LifeMaxxingTheme(darkTheme = dark) {
                TasksScreen(
                    tasks = listOf(task), areas = emptyList(), searchQuery = query,
                    areaFilter = "all", statusFilter = "all",
                    onSearchChange = { query = it }, onAreaFilterChange = {},
                    onStatusFilterChange = { status = it }, onNewTask = { added++ },
                    onEditTask = { edited = it.id }, onToggleTask = { toggled = it },
                    onDeleteTask = {}, onAddReminderForTask = { reminded = it.id }
                )
            }
        }
        ui.waitForIdle()
        // Capture before measurements so a later failed assertion cannot hide
        // the current Light/Dark screen evidence. These are not baselines.
        captureEvidence(ui.onRoot(), "tasks-${if (dark) "dark" else "light"}")

        val header = textLayout("Tasks")
        val title = textLayout(task.title)
        assertEquals(21.sp, header.layoutInput.style.fontSize)
        assertEquals(16.sp, title.layoutInput.style.fontSize)
        assertEquals(22.sp, title.layoutInput.style.lineHeight)
        assertEquals(FontWeight.Bold, title.layoutInput.style.fontWeight)
        assertEquals(13.sp, textLayout(task.notes).layoutInput.style.fontSize)
        assertEquals(11.sp, textLayout("In Progress").layoutInput.style.fontSize)
        val priority = textLayout("High")
        assertEquals(11.sp, priority.layoutInput.style.fontSize)
        assertEquals(15.sp, priority.layoutInput.style.lineHeight)
        assertEquals(FontWeight.SemiBold, priority.layoutInput.style.fontWeight)
        assertCompleteTextFitsLayout(priority, "High")
        assertEquals(2, title.layoutInput.maxLines)
        assertCompleteTextFitsLayout(title, task.title)

        val add = ui.onNodeWithTag("add_task_button").getUnclippedBoundsInRoot()
        assertEquals(40f, (add.right - add.left).value, 0.5f)
        assertEquals(40f, (add.bottom - add.top).value, 0.5f)
        val search = ui.onNodeWithTag("task_search_input").getUnclippedBoundsInRoot()
        assertTrue(search.bottom - search.top >= 44.dp)
        val checkbox = ui.onNodeWithContentDescription("Mark complete").getUnclippedBoundsInRoot()
        assertEquals(22f, (checkbox.right - checkbox.left).value, 0.5f)
        assertEquals(22f, (checkbox.bottom - checkbox.top).value, 0.5f)
        val icon = ui.onNode(
            hasContentDescription("Mark complete") and !hasClickAction() and
                SemanticsMatcher("Leaf checkbox icon, not a merging ancestor") {
                    it.children.isEmpty()
            },
            useUnmergedTree = true
        )
            .getUnclippedBoundsInRoot()
        assertEquals(22f, (icon.right - icon.left).value, 0.5f)
        assertEquals(22f, (icon.bottom - icon.top).value, 0.5f)
        // Select the clickable Surface in the unmerged tree, not the title Text.
        // Requiring both descendants excludes the checkbox and footer actions.
        val card = ui.onNode(
            hasClickAction() and hasAnyDescendant(hasText(task.title)) and
                hasAnyDescendant(hasContentDescription("Mark complete")),
            useUnmergedTree = true
        ).getUnclippedBoundsInRoot()
        assertEquals(16f, (checkbox.left - card.left).value, 0.5f)
        assertEquals(17f, (checkbox.top - card.top).value, 1f)
        val cells = listOf("Active", "Completed", "All").map {
            ui.onNodeWithText(it).getUnclippedBoundsInRoot()
        }

        cells.forEach {
            assertEquals((cells.first().right - cells.first().left).value, (it.right - it.left).value, 1f)
            assertTrue(it.bottom - it.top >= 38.dp)
        }
        ui.onNodeWithText("All").assertIsSelected()

        ui.onNodeWithTag("add_task_button").performClick()
        ui.onNodeWithContentDescription("Mark complete").performClick()
        ui.onNodeWithText(task.title).performClick()
        ui.onNodeWithText("Remind").performClick()
        ui.onNodeWithText("Completed").performClick()
        ui.onNodeWithTag("task_search_input").performTextReplacement("review")
        ui.runOnIdle {
            assertEquals(1, added)
            assertEquals(task.id, edited)
            assertEquals(task.id, toggled)
            assertEquals(task.id, reminded)
            assertEquals("done", status)
            assertEquals("review", query)
        }
    }

    @Test
    fun narrowLargeFontTabsKeepEqualTargetsAndSelectedCellFill() {
        var selected by mutableStateOf("Active")
        ui.setContent {
            LifeMaxxingTheme(darkTheme = true) {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.5f)) {
                    Column(Modifier.width(280.dp)) {
                        AppSegmentedTabs(listOf("Active", "Completed", "All"), selected, { selected = it })
                    }
                }
            }
        }
        val cells = listOf("Active", "Completed", "All").map {
            ui.onNodeWithText(it).getUnclippedBoundsInRoot()
        }
        cells.forEach {
            assertTrue(it.bottom - it.top >= 38.dp)
            assertEquals((cells.first().right - cells.first().left).value, (it.right - it.left).value, 1f)
        }
        ui.onNodeWithText("Active").assertIsSelected()
        // Capture the full selectable cell, not the unmerged text label. Check both
        // interior edge strips across its middle half, away from text and corners.
        val evidence = captureEvidence(ui.onNodeWithText("Active"), "selected-tab-narrow-large-font")
        val image = checkNotNull(ImageIO.read(evidence))
        val expected = com.example.ui.theme.DarkSurface2.toArgb()
        for (y in image.height / 4 until image.height * 3 / 4) {
            assertEquals("Selected cell left fill at y=$y", expected, image.getRGB(10, y))
            assertEquals("Selected cell right fill at y=$y", expected, image.getRGB(image.width - 11, y))
        }
        ui.onNodeWithText("Completed").performClick().assertIsSelected()
        ui.runOnIdle { assertEquals("Completed", selected) }
    }

    @Test
    fun themeTokensProvideExactLightAndFlatDarkPalette() {
        var lightBg = LightBg
        var lightSurface = LightSurface
        var lightPrimary = LightPrimary
        var darkBg = DarkBg
        var darkSurface = DarkSurface
        var darkPrimary = DarkPrimary
        var lightIsDark = true
        var darkIsDark = false

        ui.setContent {
            LifeMaxxingTheme(darkTheme = false) {
                val s = AppThemeTokens.semantic
                lightBg = s.bg
                lightSurface = s.surface
                lightPrimary = s.primary
                lightIsDark = s.isDark
            }
            LifeMaxxingTheme(darkTheme = true) {
                val s = AppThemeTokens.semantic
                darkBg = s.bg
                darkSurface = s.surface
                darkPrimary = s.primary
                darkIsDark = s.isDark
            }
        }

        ui.runOnIdle {
            assertFalse(lightIsDark)
            assertTrue(darkIsDark)
            assertEquals(LightBg, lightBg)
            assertEquals(LightSurface, lightSurface)
            assertEquals(LightPrimary, lightPrimary)
            assertEquals(DarkBg, darkBg)
            assertEquals(DarkSurface, darkSurface)
            assertEquals(DarkPrimary, darkPrimary)
        }
    }

    @Test
    fun lifeMaxxingHeaderShowsGreetingAndRemindersOnlyWithoutSearchIcon() {
        var remindersClicked = 0
        ui.setContent {
            LifeMaxxingTheme {
                LifeMaxxingHeader(onOpenReminders = { remindersClicked++ })
            }
        }
        ui.onNodeWithTag("reminders_button").assertIsDisplayed().performClick()
        ui.onNodeWithTag("root_search_button").assertDoesNotExist()
        ui.onNodeWithContentDescription("Search").assertDoesNotExist()
        ui.runOnIdle { assertEquals(1, remindersClicked) }
    }

    @Test
    fun appTopBarHandlesNormalAndMultiSelectStates() {
        var backClicked = 0
        var cleared = 0
        var toggledAll = 0
        val selecting = mutableStateOf(false)

        ui.setContent {
            LifeMaxxingTheme {
                AppTopBar(
                    title = "Tasks",
                    subtitle = "3 open",
                    onBack = { backClicked++ },
                    multiSelectState = if (selecting.value) {
                        MultiSelectState(isActive = true, entityType = "tasks", selectedIds = setOf("t1"))
                    } else MultiSelectState(),
                    allDisplayedIds = listOf("t1", "t2"),
                    onSelectAllToggle = { toggledAll++ },
                    onClearMultiSelect = { cleared++ }
                )
            }
        }

        ui.onNodeWithText("Tasks").assertIsDisplayed()
        ui.onNodeWithText("3 open").assertIsDisplayed()
        ui.onNodeWithTag("top_bar_back_button").assertIsDisplayed().performClick()
        ui.runOnIdle { assertEquals(1, backClicked) }

        ui.runOnIdle { selecting.value = true }
        ui.onNodeWithText("1 selected").assertIsDisplayed()
        ui.onNodeWithText("All").performClick()
        ui.onNodeWithTag("multi_select_cancel_button").performClick()
        ui.runOnIdle {
            assertEquals(1, toggledAll)
            assertEquals(1, cleared)
        }
    }

    @Test
    fun createBottomSheetDisplaysAllSixEntityChoicesAndDate() {
        var picked = ""
        var dismissed = 0
        ui.setContent {
            LifeMaxxingTheme {
                CreateBottomSheet(
                    contextualDate = "2026-12-28",
                    onDismiss = { dismissed++ },
                    onCreateTask = { picked = "task" },
                    onCreateHabit = { picked = "habit" },
                    onCreateGoal = { picked = "goal" },
                    onCreateReminder = { picked = "reminder" },
                    onCreateEvent = { picked = "event" },
                    onCreateJournal = { picked = "journal" }
                )
            }
        }
        ui.onNodeWithText("Create").assertIsDisplayed()
        ui.onNodeWithTag("create_task_option").assertIsDisplayed()
        ui.onNodeWithTag("create_habit_option").assertIsDisplayed()
        ui.onNodeWithTag("create_goal_option").assertIsDisplayed()
        ui.onNodeWithTag("create_reminder_option").assertIsDisplayed()
        ui.onNodeWithTag("create_event_option").assertIsDisplayed()
        ui.onNodeWithTag("create_journal_option").assertIsDisplayed()

        ui.onNodeWithTag("create_goal_option").performClick()
        ui.runOnIdle {
            assertEquals("goal", picked)
            assertEquals(1, dismissed)
        }
    }

    @Test
    fun sharedDesignComponentsRenderAndRespondToInteractions() {
        var toggled = false
        var selectedTab = "Active"
        var switchOn = false
        var tileClicked = 0
        var cardClicked = 0

        ui.setContent {
            LifeMaxxingTheme(darkTheme = true) {
                var tab by remember { mutableStateOf("Active") }
                var checked by remember { mutableStateOf(false) }
                androidx.compose.foundation.layout.Column {
                    AppSegmentedTabs(
                        options = listOf("Active", "Completed"),
                        selected = tab,
                        onSelect = { tab = it; selectedTab = it }
                    )
                    CategoryCard(
                        name = "AI Engineering",
                        itemCount = 4,
                        doneCount = 3,
                        progressPct = 75,
                        onClick = { cardClicked++ }
                    )
                    UnifiedItemCard(
                        title = "Ship tests",
                        description = "Verify regression coverage",
                        isDone = false,
                        showCheckbox = true,
                        onToggleDone = { toggled = true },
                        badge = { PriorityBadge("High") },
                        tags = listOf("AI", "QA"),
                        footerStatusText = "In Progress"
                    )
                    StatCard(
                        icon = Icons.Default.CheckCircle,
                        label = "Tasks",
                        value = "3/4",
                        subtitle = "0 overdue",
                        onClick = {}
                    )
                    ToolTile(
                        icon = Icons.Default.Notifications,
                        title = "Reminders",
                        subtitle = "Alerts and schedules",
                        onClick = { tileClicked++ }
                    )
                    AppSwitchRow(
                        label = "24-hour time",
                        checked = checked,
                        onCheckedChange = { checked = it; switchOn = it }
                    )
                    EmptyStateCard(title = "Nothing here", description = "Add an item")
                }
            }
        }

        ui.onNodeWithText("Completed").performClick()
        ui.onNodeWithText("AI Engineering").performClick()
        ui.onNodeWithText("Reminders").performClick()
        ui.onNodeWithText("24-hour time").performClick()
        ui.onNodeWithContentDescription("Mark complete").performClick()

        ui.runOnIdle {
            assertEquals("Completed", selectedTab)
            assertEquals(1, cardClicked)
            assertEquals(1, tileClicked)
            assertTrue(switchOn)
            assertTrue(toggled)
        }
    }
}
