package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography

enum class SortDirection {
    ASCENDING,
    DESCENDING;

    fun toggle(): SortDirection = if (this == ASCENDING) DESCENDING else ASCENDING
}

data class SortFieldDefinition<T>(
    val id: String,
    val label: String,
    val defaultDirection: SortDirection = SortDirection.ASCENDING,
    val ascLabel: String = "Ascending",
    val descLabel: String = "Descending",
    val comparator: Comparator<T>
)

data class GlobalSortState(
    val fieldId: String = DEFAULT_SORT_FIELD_ID,
    val direction: SortDirection = SortDirection.DESCENDING
) {
    companion object {
        const val DEFAULT_SORT_FIELD_ID = "created"
    }

    fun isDefault(): Boolean = fieldId == DEFAULT_SORT_FIELD_ID && direction == SortDirection.DESCENDING
}

object GlobalSortEngine {

    /**
     * Deterministically derives a timestamp for any entity ID if createdAt is <= 0L.
     * Guarantees that older or existing rows without explicit creation dates
     * maintain a 100% constant, stable position across all queries and recompositions.
     */
    fun getEffectiveCreatedAt(id: String, createdAt: Long): Long {
        if (createdAt > 0L) return createdAt
        val suffix = id.substringAfterLast("_")
        val parsed = suffix.toLongOrNull(36) ?: suffix.toLongOrNull()
        if (parsed != null && parsed > 1000000000L) {
            return parsed
        }
        // Stable positive hash offset so order is 100% deterministic
        return 1700000000000L + (id.hashCode().toLong() and 0x7FFFFFFFL)
    }

    /**
     * Reusable, pure sorting function that:
     * 1. Applies the selected sort comparator with the specified direction.
     * 2. Always appends an unbreakable, immutable tie-breaker (creation timestamp then entity ID)
     *    so mutations (complete, snooze, undo, edit) never inadvertently shift relative card order!
     * 3. Operates purely on the provided list without mutating any source collection.
     */
    fun <T> applySort(
        items: List<T>,
        sortState: GlobalSortState,
        options: List<SortFieldDefinition<T>>,
        getCreatedTime: (T) -> Long,
        getId: (T) -> String
    ): List<T> {
        if (items.isEmpty()) return items

        val activeField = options.find { it.id == sortState.fieldId } ?: options.firstOrNull()
            ?: return items

        // Unbreakable tie-breaker based on creation time then ID (newest first):
        val tieBreaker = Comparator<T> { a, b ->
            val cA = getEffectiveCreatedAt(getId(a), getCreatedTime(a))
            val cB = getEffectiveCreatedAt(getId(b), getCreatedTime(b))
            if (cA != cB) cB.compareTo(cA) else getId(b).compareTo(getId(a))
        }

        val baseDirected = if (sortState.direction == SortDirection.ASCENDING) {
            activeField.comparator
        } else {
            activeField.comparator.reversed()
        }

        return items.sortedWith(baseDirected.then(tieBreaker))
    }

    // ==========================================
    // Predefined Field Definitions for Entities
    // ==========================================

    fun getReminderSortOptions(areas: List<Area>): List<SortFieldDefinition<Reminder>> {
        val areaMap = areas.associateBy { it.id }
        return listOf(
            SortFieldDefinition(
                id = GlobalSortState.DEFAULT_SORT_FIELD_ID,
                label = "Created Date",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Oldest → Newest",
                descLabel = "Newest → Oldest",
                comparator = compareBy { getEffectiveCreatedAt(it.id, it.createdAt) }
            ),
            SortFieldDefinition(
                id = "scheduled_time",
                label = "Scheduled Time",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "Earliest → Latest",
                descLabel = "Latest → Earliest",
                comparator = compareBy<Reminder> { it.date.ifBlank { "9999-99-99" } }.thenBy { it.time.ifBlank { "99:99" } }
            ),
            SortFieldDefinition(
                id = "priority",
                label = "Priority",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Low → Urgent",
                descLabel = "Urgent → Low",
                comparator = compareBy {
                    when (it.priority.lowercase()) {
                        "urgent", "critical" -> 4
                        "high" -> 3
                        "medium" -> 2
                        "low" -> 1
                        else -> 0
                    }
                }
            ),
            SortFieldDefinition(
                id = "status",
                label = "Status",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "Active / Due First",
                descLabel = "Completed / Inactive First",
                comparator = compareBy {
                    when (it.status.lowercase()) {
                        "due" -> 1
                        "overdue" -> 2
                        "pending" -> 3
                        "snoozed" -> 4
                        "scheduled", "upcoming" -> 5
                        "rescheduled" -> 6
                        "missed" -> 7
                        "paused" -> 8
                        "completed" -> 9
                        "dismissed" -> 10
                        "cancelled" -> 11
                        else -> 12
                    }
                }
            ),
            SortFieldDefinition(
                id = "completion_state",
                label = "Completion State",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "Pending First",
                descLabel = "Completed First",
                comparator = compareBy {
                    if (it.status.equals("completed", ignoreCase = true) || it.completedAt > 0L) 1 else 0
                }
            ),
            SortFieldDefinition(
                id = "category",
                label = "Goal / Life Area",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { areaMap[it.cat]?.name ?: it.cat }
            ),
            SortFieldDefinition(
                id = "project",
                label = "Project",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { it.projectId.ifBlank { "zzz" } }
            ),
            SortFieldDefinition(
                id = "recurrence",
                label = "Recurrence",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "Single (Once) First",
                descLabel = "Recurring First",
                comparator = compareBy { if (it.repeat.equals("once", ignoreCase = true)) 0 else 1 }
            ),
            SortFieldDefinition(
                id = "title",
                label = "Name / Title",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { it.title.lowercase() }
            )
        )
    }

    fun getTaskSortOptions(areas: List<Area>): List<SortFieldDefinition<Task>> {
        val areaMap = areas.associateBy { it.id }
        return listOf(
            SortFieldDefinition(
                id = GlobalSortState.DEFAULT_SORT_FIELD_ID,
                label = "Created Date",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Oldest → Newest",
                descLabel = "Newest → Oldest",
                comparator = compareBy { getEffectiveCreatedAt(it.id, it.createdAt) }
            ),
            SortFieldDefinition(
                id = "scheduled_time",
                label = "Due Date / Time",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "Earliest → Latest",
                descLabel = "Latest → Earliest",
                comparator = compareBy<Task> { it.date.ifBlank { "9999-99-99" } }.thenBy { it.time.ifBlank { "99:99" } }
            ),
            SortFieldDefinition(
                id = "priority",
                label = "Priority",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Low → Critical",
                descLabel = "Critical → Low",
                comparator = compareBy {
                    when (it.priority.lowercase()) {
                        "critical", "urgent" -> 4
                        "high" -> 3
                        "medium" -> 2
                        "low" -> 1
                        else -> 0
                    }
                }
            ),
            SortFieldDefinition(
                id = "completion_state",
                label = "Completion State",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "Incomplete First",
                descLabel = "Completed First",
                comparator = compareBy { if (it.done) 1 else 0 }
            ),
            SortFieldDefinition(
                id = "category",
                label = "Life Area",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { areaMap[it.cat]?.name ?: it.cat }
            ),
            SortFieldDefinition(
                id = "title",
                label = "Name / Title",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { it.title.lowercase() }
            )
        )
    }

    fun getGoalSortOptions(areas: List<Area>): List<SortFieldDefinition<Goal>> {
        val areaMap = areas.associateBy { it.id }
        return listOf(
            SortFieldDefinition(
                id = GlobalSortState.DEFAULT_SORT_FIELD_ID,
                label = "Created Date",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Oldest → Newest",
                descLabel = "Newest → Oldest",
                comparator = compareBy { getEffectiveCreatedAt(it.id, it.createdAt) }
            ),
            SortFieldDefinition(
                id = "progress",
                label = "Progress",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Lowest → Highest (0% → 100%)",
                descLabel = "Highest → Lowest (100% → 0%)",
                comparator = compareBy { it.progress }
            ),
            SortFieldDefinition(
                id = "importance",
                label = "Importance / Priority",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Low → High",
                descLabel = "High → Low",
                comparator = compareBy { it.importance }
            ),
            SortFieldDefinition(
                id = "weekly_hours",
                label = "Weekly Commitment",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Lightest → Heaviest",
                descLabel = "Heaviest → Lightest",
                comparator = compareBy { it.weeklyHours }
            ),
            SortFieldDefinition(
                id = "deadline",
                label = "Target Deadline",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "Earliest → Latest",
                descLabel = "Latest → Earliest",
                comparator = compareBy { it.deadline.ifBlank { "9999-99-99" } }
            ),
            SortFieldDefinition(
                id = "status",
                label = "Status",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "Active → Paused → Completed",
                descLabel = "Completed → Paused → Active",
                comparator = compareBy {
                    when (it.status.lowercase()) {
                        "active" -> 1
                        "paused" -> 2
                        "completed" -> 3
                        else -> 4
                    }
                }
            ),
            SortFieldDefinition(
                id = "category",
                label = "Life Area",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { areaMap[it.cat]?.name ?: it.cat }
            ),
            SortFieldDefinition(
                id = "title",
                label = "Goal Name",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { it.title.lowercase() }
            )
        )
    }

    fun getHabitSortOptions(areas: List<Area>): List<SortFieldDefinition<Habit>> {
        val areaMap = areas.associateBy { it.id }
        return listOf(
            SortFieldDefinition(
                id = GlobalSortState.DEFAULT_SORT_FIELD_ID,
                label = "Created Date",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Oldest → Newest",
                descLabel = "Newest → Oldest",
                comparator = compareBy { getEffectiveCreatedAt(it.id, it.createdAt) }
            ),
            SortFieldDefinition(
                id = "target",
                label = "Target Frequency",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Lowest → Highest",
                descLabel = "Highest → Lowest",
                comparator = compareBy { it.target }
            ),
            SortFieldDefinition(
                id = "status",
                label = "Active Status",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "Active First",
                descLabel = "Paused First",
                comparator = compareBy { if (it.active) 0 else 1 }
            ),
            SortFieldDefinition(
                id = "category",
                label = "Life Area",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { areaMap[it.cat]?.name ?: it.cat }
            ),
            SortFieldDefinition(
                id = "title",
                label = "Habit Name",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { it.name.lowercase() }
            )
        )
    }

    fun getEventSortOptions(areas: List<Area>): List<SortFieldDefinition<ScheduleEvent>> {
        val areaMap = areas.associateBy { it.id }
        return listOf(
            SortFieldDefinition(
                id = GlobalSortState.DEFAULT_SORT_FIELD_ID,
                label = "Created Date",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Oldest → Newest",
                descLabel = "Newest → Oldest",
                comparator = compareBy { getEffectiveCreatedAt(it.id, it.createdAt) }
            ),
            SortFieldDefinition(
                id = "scheduled_time",
                label = "Scheduled Date & Time",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "Earliest → Latest",
                descLabel = "Latest → Earliest",
                comparator = compareBy<ScheduleEvent> { it.date.ifBlank { "9999-99-99" } }.thenBy { it.start.ifBlank { "99:99" } }
            ),
            SortFieldDefinition(
                id = "category",
                label = "Life Area",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { areaMap[it.cat]?.name ?: it.cat }
            ),
            SortFieldDefinition(
                id = "title",
                label = "Activity Title",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { it.title.lowercase() }
            )
        )
    }

    fun getJournalSortOptions(): List<SortFieldDefinition<JournalEntry>> {
        return listOf(
            SortFieldDefinition(
                id = GlobalSortState.DEFAULT_SORT_FIELD_ID,
                label = "Last Modified",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Oldest → Newest",
                descLabel = "Newest → Oldest",
                comparator = compareBy { if (it.updatedAt > 0L) it.updatedAt else getEffectiveCreatedAt(it.id, it.createdAt) }
            ),
            SortFieldDefinition(
                id = "created",
                label = "Created Date",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Oldest → Newest",
                descLabel = "Newest → Oldest",
                comparator = compareBy { getEffectiveCreatedAt(it.id, it.createdAt) }
            ),
            SortFieldDefinition(
                id = "date",
                label = "Entry Date",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Oldest → Newest",
                descLabel = "Newest → Oldest",
                comparator = compareBy { it.date }
            ),
            SortFieldDefinition(
                id = "text",
                label = "Content",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { it.text.lowercase() }
            )
        )
    }

    fun getAreaSortOptions(): List<SortFieldDefinition<Area>> {
        return listOf(
            SortFieldDefinition(
                id = GlobalSortState.DEFAULT_SORT_FIELD_ID,
                label = "Created Date",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Oldest → Newest",
                descLabel = "Newest → Oldest",
                comparator = compareBy { getEffectiveCreatedAt(it.id, 0L) }
            ),
            SortFieldDefinition(
                id = "weight",
                label = "Priority Weight",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Lowest → Highest (1 → 5)",
                descLabel = "Highest → Lowest (5 → 1)",
                comparator = compareBy { it.weight }
            ),
            SortFieldDefinition(
                id = "title",
                label = "Area Name",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { it.name.lowercase() }
            ),
            SortFieldDefinition(
                id = "status",
                label = "Active Status",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "Active First",
                descLabel = "Disabled First",
                comparator = compareBy { if (it.active) 0 else 1 }
            )
        )
    }

    fun getHashtagSortOptions(): List<SortFieldDefinition<com.example.util.HashtagUsage>> {
        return listOf(
            SortFieldDefinition(
                id = GlobalSortState.DEFAULT_SORT_FIELD_ID,
                label = "Created Time",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Oldest → Newest",
                descLabel = "Newest → Oldest",
                comparator = compareBy<com.example.util.HashtagUsage> { it.createdAt }.thenBy { it.tag.lowercase() }
            ),
            SortFieldDefinition(
                id = "total_items",
                label = "Total Items",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Least → Most",
                descLabel = "Most → Least",
                comparator = compareBy<com.example.util.HashtagUsage> { it.totalCount }.thenBy { it.tag.lowercase() }
            ),
            SortFieldDefinition(
                id = "title",
                label = "Tag Name",
                defaultDirection = SortDirection.ASCENDING,
                ascLabel = "A → Z",
                descLabel = "Z → A",
                comparator = compareBy { it.tag.lowercase() }
            ),
            SortFieldDefinition(
                id = "tasks",
                label = "Tasks Count",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Least → Most",
                descLabel = "Most → Least",
                comparator = compareBy { it.taskCount }
            ),
            SortFieldDefinition(
                id = "goals",
                label = "Goals Count",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Least → Most",
                descLabel = "Most → Least",
                comparator = compareBy { it.goalCount }
            ),
            SortFieldDefinition(
                id = "habits",
                label = "Habits Count",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Least → Most",
                descLabel = "Most → Least",
                comparator = compareBy { it.habitCount }
            ),
            SortFieldDefinition(
                id = "events",
                label = "Schedule Count",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Least → Most",
                descLabel = "Most → Least",
                comparator = compareBy { it.eventCount }
            ),
            SortFieldDefinition(
                id = "reminders",
                label = "Reminders Count",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Least → Most",
                descLabel = "Most → Least",
                comparator = compareBy { it.reminderCount }
            ),
            SortFieldDefinition(
                id = "journal",
                label = "Notes Count",
                defaultDirection = SortDirection.DESCENDING,
                ascLabel = "Least → Most",
                descLabel = "Most → Least",
                comparator = compareBy { it.journalCount }
            )
        )
    }
}

/**
 * Reusable Material 3 Sort Bottom Sheet (24dp top corners, drag handle, 16dp padding,
 * 18sp title, two inline-label selectors for Sort by and Order, Reset, and sticky Apply sort button).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> GlobalSortBottomSheet(
    visible: Boolean,
    sortState: GlobalSortState,
    options: List<SortFieldDefinition<T>>,
    onSortStateChange: (GlobalSortState) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Sort"
) {
    if (!visible) return
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draftState by remember(visible, sortState) { mutableStateOf(sortState) }

    val activeField = options.find { it.id == draftState.fieldId } ?: options.firstOrNull()
    val activeFieldId = activeField?.id ?: draftState.fieldId
    val ascLabel = formatSortDirectionLabel(
        raw = activeField?.ascLabel ?: "Ascending",
        fieldId = activeFieldId,
        isAscending = true
    )
    val descLabel = formatSortDirectionLabel(
        raw = activeField?.descLabel ?: "Descending",
        fieldId = activeFieldId,
        isAscending = false
    )

    val fieldOptions = remember(options) {
        options.map { it.id to it.label }
    }
    val defaultDirection = activeField?.defaultDirection ?: SortDirection.DESCENDING
    val directionTabs = remember(ascLabel, descLabel, defaultDirection, draftState.direction) {
        val ordered = if (defaultDirection == SortDirection.ASCENDING) {
            listOf(
                SortDirection.ASCENDING to ascLabel,
                SortDirection.DESCENDING to descLabel
            )
        } else {
            listOf(
                SortDirection.DESCENDING to descLabel,
                SortDirection.ASCENDING to ascLabel
            )
        }
        ordered.map { (dir, label) ->
            AppSegmentedTabItem(
                key = dir,
                label = label,
                icon = if (draftState.direction == dir) Icons.Default.Check else null,
                testTag = if (dir == SortDirection.ASCENDING) {
                    "global_sort_direction_asc"
                } else {
                    "global_sort_direction_toggle"
                }
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = s.surface,
        contentColor = s.ink,
        tonalElevation = 0.dp,
        dragHandle = { BottomSheetDefaults.DragHandle(color = s.borderStrong) },
        modifier = modifier.fillMaxWidth().testTag("global_sort_bar")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AppControlSheetHeader(
                title = title,
                showReset = !draftState.isDefault(),
                onReset = { draftState = GlobalSortState() }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppDropdownFilterButton(
                    label = "Sort by",
                    selectedValue = activeFieldId,
                    options = fieldOptions,
                    onOptionSelected = { selectedId ->
                        val selectedField = options.find { it.id == selectedId }
                        draftState = GlobalSortState(
                            fieldId = selectedId,
                            direction = selectedField?.defaultDirection ?: draftState.direction
                        )
                    },
                    isHighlighted = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("global_sort_field_selector")
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Order",
                        style = typo.description.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = s.muted
                    )
                    AppSegmentedTabs(
                        tabs = directionTabs,
                        selectedKey = draftState.direction,
                        onSelect = { selectedDir ->
                            draftState = draftState.copy(direction = selectedDir)
                        },
                        scrollable = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("global_sort_direction_selector")
                    )
                }
            }

            AppControlSheetApplyFooter(
                onApply = {
                    onSortStateChange(draftState)
                    onClose()
                },
                applyLabel = "Apply sort",
                showDivider = false
            )
        }
    }
}

private fun formatSortDirectionLabel(
    raw: String,
    fieldId: String,
    isAscending: Boolean
): String = when (fieldId) {
    GlobalSortState.DEFAULT_SORT_FIELD_ID -> if (isAscending) "Oldest first" else "Newest first"
    "scheduled_time" -> if (isAscending) "Earliest first" else "Latest first"
    "priority" -> if (isAscending) "Lowest first" else "Highest first"
    "title", "category", "project" -> if (isAscending) "A to Z" else "Z to A"
    else -> when (raw) {
        "Oldest → Newest" -> "Oldest first"
        "Newest → Oldest" -> "Newest first"
        "Earliest → Latest" -> "Earliest first"
        "Latest → Earliest" -> "Latest first"
        "A → Z" -> "A to Z"
        "Z → A" -> "Z to A"
        else -> raw
    }
}

/**
 * Backward-compatible alias delegating to [GlobalSortBottomSheet].
 * Legacy inline-drawer padding passed via [modifier] is intentionally not forwarded
 * to the modal bottom sheet so it always spans full width like [AppFilterBottomSheet].
 */
@Composable
fun <T> GlobalSortDrawer(
    visible: Boolean,
    sortState: GlobalSortState,
    options: List<SortFieldDefinition<T>>,
    onSortStateChange: (GlobalSortState) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Sort"
) {
    GlobalSortBottomSheet(
        visible = visible,
        sortState = sortState,
        options = options,
        onSortStateChange = onSortStateChange,
        onClose = onClose,
        title = title
    )
}

/**
 * Compact removable active-sort chip shown only when a non-default sort is active.
 */
@Composable
fun <T> AppActiveSortSummary(
    sortState: GlobalSortState,
    options: List<SortFieldDefinition<T>>,
    onResetSort: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (sortState.isDefault()) return
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography

    val activeField = options.find { it.id == sortState.fieldId } ?: options.firstOrNull()
    val sortOptionName = activeField?.label ?: sortState.fieldId
    val dirText = if (sortState.direction == SortDirection.ASCENDING) {
        activeField?.ascLabel ?: "Ascending"
    } else {
        activeField?.descLabel ?: "Descending"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(AppShapes.Pill)
                .background(s.primarySoft)
                .border(1.dp, s.primary.copy(alpha = 0.25f), AppShapes.Pill)
                .clickable(
                    role = Role.Button,
                    onClickLabel = "Reset sort",
                    onClick = onResetSort
                )
                .semantics { contentDescription = "Reset sort $sortOptionName $dirText" }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Sort,
                contentDescription = null,
                tint = s.primaryInk,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "$sortOptionName · $dirText",
                style = typo.chip,
                color = s.primaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = null,
                tint = s.primaryInk,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

