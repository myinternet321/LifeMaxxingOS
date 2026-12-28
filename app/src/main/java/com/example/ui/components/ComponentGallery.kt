package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.components.library.atomic.AssistChip
import com.example.ui.components.library.atomic.BasicChip
import com.example.ui.components.library.atomic.CompactButton
import com.example.ui.components.library.atomic.CompactOutlinedButton
import com.example.ui.components.library.atomic.CountBadge
import com.example.ui.components.library.atomic.DropdownField
import com.example.ui.components.library.atomic.FilterChip
import com.example.ui.components.library.atomic.IconButton
import com.example.ui.components.library.atomic.InputChip
import com.example.ui.components.library.atomic.MultilineTextField
import com.example.ui.components.library.atomic.NotificationBadge
import com.example.ui.components.library.atomic.OutlinedButton
import com.example.ui.components.library.atomic.PrimaryButton
import com.example.ui.components.library.atomic.PriorityBadge
import com.example.ui.components.library.atomic.SearchField
import com.example.ui.components.library.atomic.SectionTitle
import com.example.ui.components.library.atomic.SelectableChip
import com.example.ui.components.library.atomic.StatusChip
import com.example.ui.components.library.atomic.TextButton
import com.example.ui.components.library.atomic.ToggleButton
import com.example.ui.components.library.composite.BasicCard
import com.example.ui.components.library.composite.FilterChipGroup
import com.example.ui.components.library.composite.ScrollableTabRow
import com.example.ui.components.library.composite.TaskCard
import com.example.ui.components.library.atomic.SegmentedControl
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

/**
 * Preview-only catalogue of the production component library.
 *
 * Open this file in Android Studio and use the Preview panel (or Compose
 * Preview in VS Code with the Android extension) to inspect the Light and
 * Dark entries. The callbacks are deliberately named no-ops because this
 * gallery demonstrates appearance and state, not product behavior.
 *
 * The reference batch below uses the actual shared screen controls, not copies:
 * AppTopBar -> AppFilterBar -> AppSegmentedTabs -> UnifiedItemCard -> AppBottomBar.
 * Use explicit IconButtonShape.Circle for circular actions in top-bar slots.
 * Checkbox and footer callbacks stay hoisted; compact surfaces belong inside
 * their 48dp wrappers (never size the interactive modifier below 48dp).
 */
private object ComponentGalleryPreviewCallbacks {
    val noOp: () -> Unit = {}
}

@Composable
private fun ComponentGallery(darkTheme: Boolean) {
    val callbacks = ComponentGalleryPreviewCallbacks
    var query by remember { mutableStateOf("deep work") }
    var selectedTab by remember { mutableStateOf("Today") }
    var selectedFilter by remember { mutableStateOf("Today") }
    var selectedToggle by remember { mutableStateOf(true) }
    var selectedPriority by remember { mutableStateOf("High") }
    var notes by remember { mutableStateOf("Plan the next focused work block") }
    var selectedChip by remember { mutableStateOf(true) }
    var selectedView by remember { mutableStateOf("List") }

    LifeMaxxingTheme(darkTheme = darkTheme) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppThemeTokens.semantic.bg)
                .padding(horizontal = 16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionTitle("Component gallery")
                    com.example.ui.components.library.atomic.Subtitle(
                        "Production components with fixed preview data"
                    )
                }
            }
            item {
                GallerySection("Shared reference controls") {
                    AppTopBar(title = "Tasks", subtitle = "Action items", onBack = callbacks.noOp) {
                        AppCircularIconButton(
                            icon = Icons.Default.Add,
                            contentDescription = "Add task",
                            onClick = callbacks.noOp
                        )
                    }
                    AppFilterBar(
                        searchQuery = "",
                        onSearchChange = {},
                        searchPlaceholder = "Search tasks",
                        isFilterDrawerOpen = false,
                        onToggleFilterDrawer = callbacks.noOp,
                        activeFilterCount = 2,
                        onToggleSort = callbacks.noOp,
                        isSortActive = true
                    )
                    AppSearchField("deep work", {}, "Search tasks")
                    AppSegmentedTabs(
                        options = listOf("Active", "Completed", "All"),
                        selected = "Active",
                        onSelect = {}
                    )
                    SlidingPillTabControl(
                        options = listOf("All tasks", "Open", "Done"),
                        selectedIndex = 1,
                        onOptionSelected = {}
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        com.example.ui.components.library.atomic.Checkbox(
                            checked = false,
                            onCheckedChange = {},
                            label = "Open"
                        )
                        com.example.ui.components.library.atomic.Checkbox(
                            checked = true,
                            onCheckedChange = {},
                            label = "Disabled",
                            enabled = false
                        )
                    }
                    UnifiedItemCard(
                        title = "Optimize vector database latency across production indexes",
                        description = "Benchmark retrieval and review the results with the team.",
                        showCheckbox = true,
                        onToggleDone = callbacks.noOp,
                        badge = { com.example.ui.components.PriorityBadge(PriorityKind.High) },
                        tags = listOf("AI", "Backend"),
                        footerStatusText = "In Progress",
                        footerStatusIcon = Icons.Default.Schedule,
                        footerRightText = "28 Dec · 08:30",
                        footerActionLabel = "Remind",
                        footerActionIcon = Icons.Default.Notifications,
                        onFooterAction = callbacks.noOp
                    )
                    UnifiedItemCard(
                        title = "Prepare the weekly review",
                        isDone = true,
                        isSelected = true,
                        showCheckbox = true,
                        onToggleDone = callbacks.noOp,
                        badge = { com.example.ui.components.PriorityBadge(PriorityKind.Low) }
                    )
                    AppBottomBar(
                        currentScreen = "tasks",
                        onNavigate = {},
                        onOpenCreate = callbacks.noOp
                    )
                }
            }
            item {
                GallerySection("Buttons") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryButton("Save", callbacks.noOp, modifier = Modifier.weight(1f))
                        OutlinedButton("Cancel", callbacks.noOp, modifier = Modifier.weight(1f))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactButton("Add", callbacks.noOp, icon = Icons.Default.Add)
                        CompactOutlinedButton("Disabled", callbacks.noOp, enabled = false)
                        IconButton(Icons.Default.Notifications, "Preview notifications", callbacks.noOp)
                        TextButton("View all", callbacks.noOp, accent = true)
                    }
                }
            }
            item {
                GallerySection("Inputs and search") {
                    SearchField(query, { query = it }, placeholder = "Search tasks")
                    MultilineTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = "Notes",
                        placeholder = "Add notes",
                        minLines = 2
                    )
                    DropdownField(
                        label = "Priority",
                        options = listOf("Low", "Medium", "High"),
                        selected = selectedPriority,
                        optionLabel = { it },
                        onSelect = { selectedPriority = it }
                    )
                }
            }
            item {
                GallerySection("Status, priority, and badges") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusChip(StatusKind.InProgress, icon = Icons.Default.Schedule)
                        StatusChip(StatusKind.Completed, icon = Icons.Default.Check)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PriorityBadge(PriorityKind.Urgent)
                        PriorityBadge(PriorityKind.High)
                        PriorityBadge(PriorityKind.Low)
                        CountBadge(12)
                        NotificationBadge(3)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BasicChip("Neutral")
                        AssistChip("Reminder", callbacks.noOp, icon = Icons.Default.Notifications)
                        InputChip("Focus", callbacks.noOp)
                    }
                }
            }
            item {
                GallerySection("Filters and tabs") {
                    ScrollableTabRow(
                        tabs = listOf("Today", "Upcoming", "Completed", "Long tab label"),
                        selectedTab = selectedTab,
                        onSelect = { selectedTab = it }
                    )
                    FilterChipGroup(
                        options = listOf("All", "Today", "Overdue"),
                        selected = selectedFilter,
                        onSelect = { selectedFilter = it }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SelectableChip("Selected", selectedChip, { selectedChip = !selectedChip })
                        FilterChip("Available", false, callbacks.noOp)
                        ToggleButton("Toggle", selectedToggle, { selectedToggle = it })
                    }
                    SegmentedControl(
                        options = listOf("List", "Board"),
                        selected = selectedView,
                        onSelect = { selectedView = it }
                    )
                }
            }
            item {
                GallerySection("Cards and item cards") {
                    BasicCard {
                        SectionTitle("Summary card")
                        com.example.ui.components.library.atomic.BodyText(
                            "Cards provide a stable surface for grouped content and long supporting copy."
                        )
                    }
                    TaskCard(
                        title = "A deliberately long task title shows the production truncation behavior",
                        priority = "High",
                        isDone = false,
                        onToggleDone = callbacks.noOp,
                        description = "Sub-50ms p95 across production indexes.",
                        tags = listOf("AI", "Backend"),
                        statusText = "In Progress",
                        dueText = "Due 28 Dec"
                    )
                }
            }
        }
    }
}

@Composable
private fun GallerySection(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SectionTitle(title)
        content()
    }
}

@Preview(name = "Light", showBackground = true, widthDp = 420, heightDp = 900)
@Composable
fun ComponentGalleryLightPreview() {
    ComponentGallery(darkTheme = false)
}

@Preview(name = "Dark", showBackground = true, widthDp = 420, heightDp = 900)
@Composable
fun ComponentGalleryDarkPreview() {
    ComponentGallery(darkTheme = true)
}
