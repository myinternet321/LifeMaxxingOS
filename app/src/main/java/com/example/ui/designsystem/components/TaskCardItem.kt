package com.example.ui.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

enum class TaskPriority {
    HIGH, MEDIUM, LOW
}

data class TaskCardItemState(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dateText: String? = null,
    val timeText: String? = null,
    val tagText: String? = null
)

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun TaskCardItem(
    task: TaskCardItemState,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onReminderClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onClick: () -> Unit = {}
) {
    val cardShape = AppThemeTokens.Shape.Large
    val checkboxShape = AppThemeTokens.Shape.ExtraSmall

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = AppThemeTokens.semantic.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (AppThemeTokens.semantic.isDark) 0.dp else AppThemeTokens.Elevation.Level1
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .testTag("task_card_${task.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = AppThemeTokens.Spacing.Gutter,
                    end = AppThemeTokens.Spacing.Gutter,
                    top = AppThemeTokens.Spacing.Gutter,
                    bottom = AppThemeTokens.Spacing.Gutter
                )
        ) {
            // Top Row: Checkbox, Title, and Priority Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                val checkboxBg by animateColorAsState(
                    targetValue = if (task.isCompleted) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(durationMillis = 200),
                    label = "checkbox_bg"
                )
                val checkboxBorderColor by animateColorAsState(
                    targetValue = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    animationSpec = tween(durationMillis = 200),
                    label = "checkbox_border"
                )

                Box(
                    modifier = Modifier
                        .size(AppThemeTokens.Control.TouchTarget)
                        .minimumInteractiveComponentSize()
                        .toggleable(
                            value = task.isCompleted,
                            role = Role.Checkbox,
                            onValueChange = onCheckedChange
                        )
                        .semantics { contentDescription = task.title }
                        .testTag("task_checkbox_${task.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(AppThemeTokens.Control.Checkbox)
                            .clip(checkboxShape)
                            .background(checkboxBg)
                            .border(
                                width = 2.dp,
                                color = checkboxBorderColor,
                                shape = checkboxShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.isCompleted) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(AppThemeTokens.Spacing.SpaceSM))

                // Title and Priority Pill Row
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = task.title,
                            style = com.example.ui.theme.AppThemeTypography.typography.cardTitle.copy(
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Priority Tag Pill
                        PriorityPill(priority = task.priority)
                    }
                }
            }

            if (task.dateText != null || task.timeText != null || task.tagText != null) {
                Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = AppThemeTokens.Control.TouchTarget + AppThemeTokens.Spacing.SpaceSM),
                    horizontalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceXS),
                    verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceXS)
                ) {
                    if (task.dateText != null) {
                        MetadataChip(
                            icon = Icons.Outlined.Schedule,
                            text = task.dateText
                        )
                    }
                    if (task.timeText != null) {
                        MetadataChip(
                            icon = Icons.Outlined.Alarm,
                            text = task.timeText
                        )
                    }
                    if (task.tagText != null) {
                        MetadataChip(
                            icon = Icons.Outlined.Tag,
                            text = task.tagText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 36.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TaskActionButton(
                    icon = Icons.Outlined.Alarm,
                    contentDescription = "Set Reminder",
                    onClick = onReminderClick
                )

                TaskActionButton(
                    icon = Icons.Outlined.Edit,
                    contentDescription = "Edit Task",
                    onClick = onEditClick
                )

                TaskActionButton(
                    icon = Icons.Outlined.Delete,
                    contentDescription = "Delete Task",
                    onClick = onDeleteClick,
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun PriorityPill(priority: TaskPriority) {
    // Reuse the same semantic priority treatment as production item cards.
    com.example.ui.components.PriorityBadge(
        when (priority) {
            TaskPriority.HIGH -> com.example.ui.components.PriorityKind.High
            TaskPriority.MEDIUM -> com.example.ui.components.PriorityKind.Medium
            TaskPriority.LOW -> com.example.ui.components.PriorityKind.Low
        }
    )
}

@Composable
private fun MetadataChip(
    icon: ImageVector,
    text: String
) {
    val chipShape = AppThemeTokens.Shape.Small

    Box(
        modifier = Modifier
            .clip(chipShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(
                width = AppThemeTokens.Control.Stroke,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = chipShape
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = com.example.ui.theme.AppThemeTypography.typography.description,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TaskActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Box(
        modifier = Modifier
            .size(AppThemeTokens.Control.TouchTarget)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Preview(name = "TaskCardItem - Light", showBackground = true)
@Composable
private fun TaskCardItemLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            TaskCardItem(
                task = TaskCardItemState(
                    id = "1",
                    title = "Refactor Design Token System and verify WCAG AA",
                    isCompleted = false,
                    priority = TaskPriority.HIGH,
                    dateText = "Today",
                    timeText = "14:00",
                    tagText = "Design"
                ),
                onCheckedChange = {}
            )
        }
    }
}

@Preview(name = "TaskCardItem - Dark", showBackground = true)
@Composable
private fun TaskCardItemDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            TaskCardItem(
                task = TaskCardItemState(
                    id = "2",
                    title = "Review Weekly Progress & Health Metrics",
                    isCompleted = true,
                    priority = TaskPriority.MEDIUM,
                    dateText = "Tomorrow",
                    tagText = "Routine"
                ),
                onCheckedChange = {}
            )
        }
    }
}
