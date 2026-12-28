package com.example.ui.designsystem.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.example.ui.designsystem.components.screenColumn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.designsystem.components.AppTopBar
import com.example.ui.designsystem.components.AppTopBarActionButton
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

data class CalendarDayItem(
    val dayOfWeek: String,
    val dayNumber: String,
    val dateString: String,
    val hasEvents: Boolean = false,
    val isToday: Boolean = false
)

data class AgendaTimelineItem(
    val id: String,
    val time: String?,
    val title: String,
    val domain: String,
    val isCompleted: Boolean = false
)

/**
 * Calendar View
 * Features: Date navigation bar, timeline agenda items, undated task section.
 */
@Composable
fun DesignSystemCalendarView(
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    days: List<CalendarDayItem>,
    agendaItems: List<AgendaTimelineItem>,
    undatedItems: List<AgendaTimelineItem>,
    onToggleCompleted: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onPrevMonth: () -> Unit = {},
    onNextMonth: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Calendar",
                actions = {
                    AppTopBarActionButton(
                        icon = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        onClick = {}
                    )
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .screenColumn()
                .padding(top = innerPadding.calculateTopPadding())
                .testTag("calendar_lazy_column"),
            contentPadding = PaddingValues(
                top = AppThemeTokens.Spacing.SpaceMD,
                bottom = AppThemeTokens.Grid.DockClearance + innerPadding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceLG)
        ) {
            // Month Header Controls
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppThemeTokens.Spacing.Gutter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Schedule",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(AppThemeTokens.Control.TouchTarget)
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Button,
                                    onClick = onPrevMonth
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChevronLeft,
                                contentDescription = "Previous",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Box(
                            modifier = Modifier
                                .size(AppThemeTokens.Control.TouchTarget)
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Button,
                                    onClick = onNextMonth
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = "Next",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Horizontal Date Navigation Bar
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    contentPadding = PaddingValues(horizontal = AppThemeTokens.Spacing.Gutter),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(days, key = { it.dateString }) { day ->
                        val isSelected = day.dateString == selectedDate

                        val dayBg by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                            label = "day_bg"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            label = "day_text"
                        )

                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .heightIn(min = 74.dp)
                                .clip(AppThemeTokens.Shape.Medium)
                                .background(dayBg)
                                .border(
                                    width = AppThemeTokens.Control.Stroke,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = AppThemeTokens.Shape.Medium
                                )
                                .selectable(
                                    selected = isSelected,
                                    role = Role.Tab,
                                    onClick = { onDateSelected(day.dateString) }
                                )
                                .semantics {
                                    contentDescription = listOfNotNull(day.dateString, "Today".takeIf { day.isToday },
                                        "Has events".takeIf { day.hasEvents }).joinToString(", ")
                                }
                                .padding(vertical = AppThemeTokens.Spacing.SpaceSM),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = day.dayOfWeek,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = day.dayNumber,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                if (day.hasEvents) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Timeline Agenda Items Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppThemeTokens.Spacing.Gutter)
                ) {
                    Text(
                        text = "Agenda",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))

                    if (agendaItems.isEmpty()) {
                        Text(
                            text = "No events scheduled",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        agendaItems.forEach { item ->
                            TimelineCard(
                                item = item,
                                onToggleCompleted = { onToggleCompleted(item.id, !item.isCompleted) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            // Undated Items Section
            if (undatedItems.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppThemeTokens.Spacing.Gutter)
                    ) {
                        Text(
                            text = "Undated",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))

                        undatedItems.forEach { item ->
                            TimelineCard(
                                item = item,
                                onToggleCompleted = { onToggleCompleted(item.id, !item.isCompleted) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineCard(
    item: AgendaTimelineItem,
    onToggleCompleted: () -> Unit
) {
    val cardShape = AppThemeTokens.Shape.Medium

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = AppThemeTokens.Elevation.Level1),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = AppThemeTokens.Control.Stroke,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = cardShape
            )
            .clip(cardShape)
            .toggleable(value = item.isCompleted, role = Role.Checkbox, onValueChange = { onToggleCompleted() })
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppThemeTokens.Spacing.SpaceMD),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (item.isCompleted) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .border(
                        width = 1.5.dp,
                        color = if (item.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (item.isCompleted) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.time != null) {
                        Text(
                            text = item.time,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = item.domain,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(name = "DesignSystemCalendarView - Light", showBackground = true)
@Composable
private fun CalendarViewLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        DesignSystemCalendarView(
            selectedDate = "2026-10-12",
            onDateSelected = {},
            days = listOf(
                CalendarDayItem("Mon", "12", "2026-10-12", hasEvents = true, isToday = true),
                CalendarDayItem("Tue", "13", "2026-10-13", hasEvents = false),
                CalendarDayItem("Wed", "14", "2026-10-14", hasEvents = true),
                CalendarDayItem("Thu", "15", "2026-10-15", hasEvents = false),
                CalendarDayItem("Fri", "16", "2026-10-16", hasEvents = true)
            ),
            agendaItems = listOf(
                AgendaTimelineItem("1", "09:00", "Weekly Sprint Planning", "Career"),
                AgendaTimelineItem("2", "14:30", "Workout & Core Session", "Health")
            ),
            undatedItems = listOf(
                AgendaTimelineItem("3", null, "Organize workspace", "Personal")
            ),
            onToggleCompleted = { _, _ -> }
        )
    }
}

@Preview(name = "DesignSystemCalendarView - Dark", showBackground = true)
@Composable
private fun CalendarViewDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        DesignSystemCalendarView(
            selectedDate = "2026-10-12",
            onDateSelected = {},
            days = listOf(
                CalendarDayItem("Mon", "12", "2026-10-12", hasEvents = true, isToday = true),
                CalendarDayItem("Tue", "13", "2026-10-13", hasEvents = false)
            ),
            agendaItems = listOf(
                AgendaTimelineItem("1", "09:00", "Weekly Sprint Planning", "Career")
            ),
            undatedItems = emptyList(),
            onToggleCompleted = { _, _ -> }
        )
    }
}
