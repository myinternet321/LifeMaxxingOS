package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.ui.theme.LocalExtendedColors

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
 * Reusable Global Sort Component:
 * - Separate from filtering.
 * - Displays active sort clearly.
 * - Allows sort field selection via dropdown.
 * - Allows independent toggling of direction (Ascending / Descending).
 * - Displays Reset button to revert to default Created Date sort when modified.
 */
@Composable
fun <T> GlobalSortDrawer(
    visible: Boolean,
    sortState: GlobalSortState,
    options: List<SortFieldDefinition<T>>,
    onSortStateChange: (GlobalSortState) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    var menuExpanded by remember { mutableStateOf(false) }

    val activeField = options.find { it.id == sortState.fieldId } ?: options.firstOrNull()
    val activeDirectionLabel = if (sortState.direction == SortDirection.ASCENDING) {
        activeField?.ascLabel ?: "Ascending"
    } else {
        activeField?.descLabel ?: "Descending"
    }

    val isNonDefault = !sortState.isDefault()

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f)) + fadeIn(),
        exit = shrinkVertically(animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f)) + fadeOut()
    ) {

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("global_sort_bar"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isNonDefault) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else extended.line)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Active Sort Field Dropdown
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { menuExpanded = true }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("global_sort_field_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = "Sort Options",
                            tint = if (isNonDefault) MaterialTheme.colorScheme.primary else extended.muted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sort:",
                            fontSize = 12.sp,
                            color = extended.muted,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isNonDefault) (activeField?.label ?: "Custom") else "${activeField?.label ?: "Created Date"} (Default)",
                            fontSize = 12.sp,
                            fontWeight = if (isNonDefault) FontWeight.Bold else FontWeight.Medium,
                            color = if (isNonDefault) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.testTag("global_sort_dropdown_menu")
                    ) {
                        options.forEach { opt ->
                            val isSelected = opt.id == sortState.fieldId
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = opt.label,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isSelected) {
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    onSortStateChange(GlobalSortState(fieldId = opt.id, direction = opt.defaultDirection))
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                }

                // Right: Direction Toggle & Options
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Direction Toggle Button
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onSortStateChange(sortState.copy(direction = sortState.direction.toggle()))
                            }
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("global_sort_direction_toggle"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (sortState.direction == SortDirection.ASCENDING)
                                Icons.Default.ArrowUpward
                            else
                                Icons.Default.ArrowDownward,
                            contentDescription = "Toggle Sort Direction",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = activeDirectionLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }


        }
    }
    }
}

/**
 * Standardized High-Contrast Active Sort Indicator Badge.
 * Displayed beneath the Filter Bar / Sort Drawer when a non-default sort is active.
 * Shows active field, direction, and a 1-tap Reset Sort button.
 */
@Composable
fun <T> AppActiveSortSummary(
    sortState: GlobalSortState,
    options: List<SortFieldDefinition<T>>,
    onResetSort: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (sortState.isDefault()) return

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
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f, fill = false),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Sort,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Sorted by: $sortOptionName ($dirText)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        TextButton(
            onClick = onResetSort,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Text(
                text = "Reset Sort",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

