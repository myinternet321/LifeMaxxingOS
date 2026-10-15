package com.example.ui.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.unit.sp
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

/**
 * TaskCardItem
 * - High-performance card (SurfaceContainerLowest, 20.dp shape).
 * - Custom Checkbox (24.dp, 7.dp corner radius, smooth animation to Primary state with white check mark).
 * - Priority Tag Pill (TertiaryFixed for Medium, ErrorContainer for High with animated pulsing dot).
 * - Metadata chips (SurfaceContainerLow, rounded 8.dp).
 * - Quick action buttons (Reminder, Edit, Delete) placed in an integrated bottom row with ≥44.dp - 48.dp minimum touch height.
 */
@Composable
fun TaskCardItem(
    task: TaskCardItemState,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onReminderClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onClick: () -> Unit = {}
) {
    val cardShape = AppThemeTokens.Shape.ExtraLarge // 20.dp
    val checkboxShape = RoundedCornerShape(7.dp)

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = AppThemeTokens.Elevation.Level1
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f),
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
                    bottom = AppThemeTokens.Spacing.SpaceSM
                )
        ) {
            // Top Row: Checkbox, Title, and Priority Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Custom Checkbox (24.dp, 7.dp corner radius)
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
                        .size(44.dp)
                        .minimumInteractiveComponentSize()
                        .clickable(
                            role = Role.Checkbox,
                            onClick = { onCheckedChange(!task.isCompleted) }
                        )
                        .testTag("task_checkbox_${task.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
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
                                contentDescription = "Completed",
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
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (task.isCompleted) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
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

            // Metadata Chips Row (SurfaceContainerLow, rounded 8.dp)
            if (task.dateText != null || task.timeText != null || task.tagText != null) {
                Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 44.dp), // align with title text
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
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

            // Integrated Bottom Row: Quick action buttons (Reminder, Edit, Delete) with ≥44.dp minimum touch height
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
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun PriorityPill(priority: TaskPriority) {
    val pillShape = AppThemeTokens.Shape.Full

    when (priority) {
        TaskPriority.HIGH -> {
            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
            val pulseAlpha by infiniteTransition.animateFloat(
                initialValue = 0.4f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 800),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulse_alpha"
            )

            Box(
                modifier = Modifier
                    .clip(pillShape)
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Pulsing Dot
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .alpha(pulseAlpha)
                            .background(MaterialTheme.colorScheme.onErrorContainer)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "High",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
        TaskPriority.MEDIUM -> {
            // TertiaryFixed for Medium
            Box(
                modifier = Modifier
                    .clip(pillShape)
                    .background(Color(0xFFFFDDB8)) // TertiaryFixed
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Medium",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF684000)
                )
            }
        }
        TaskPriority.LOW -> {
            Box(
                modifier = Modifier
                    .clip(pillShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Low",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MetadataChip(
    icon: ImageVector,
    text: String
) {
    val chipShape = AppThemeTokens.Shape.Small // 8.dp

    Box(
        modifier = Modifier
            .clip(chipShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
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
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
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
            .size(44.dp)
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
            modifier = Modifier.size(18.dp)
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
