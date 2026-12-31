package com.example.ui.components.library.composite

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppCardSelectionBadge
import com.example.ui.components.CategoryCard as SharedCategoryCard
import com.example.ui.components.ChipStyle
import com.example.ui.components.LucideIcons
import com.example.ui.components.SemanticChip
import com.example.ui.components.priorityKindFor
import com.example.ui.components.statusKindFor
import com.example.ui.components.StatCard as SharedStatCard
import com.example.ui.components.UnifiedItemCard
import com.example.ui.components.library.atomic.Avatar
import com.example.ui.components.library.atomic.CaptionText
import com.example.ui.components.library.atomic.CardTitle
import com.example.ui.components.library.atomic.EyebrowText
import com.example.ui.components.library.atomic.IconContainer
import com.example.ui.components.library.atomic.LinearProgressBar
import com.example.ui.components.library.atomic.PriorityBadge
import com.example.ui.components.library.atomic.SectionTitle
import com.example.ui.components.library.atomic.Subtitle
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun BasicCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = AppShapes.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = if (s.isDark) 0.dp else 1.dp
    ) {
        Column(Modifier.fillMaxWidth().padding(padding), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun ElevatedCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = AppShapes.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = if (s.isDark) 0.dp else elevation
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun OutlinedCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = AppShapes.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.borderStrong),
        shadowElevation = 0.dp
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun CategoryCard(
    name: String,
    itemCount: Int,
    doneCount: Int,
    progressPct: Int,
    isAlternate: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SharedCategoryCard(name, itemCount, doneCount, progressPct, isAlternate, onClick, modifier)
}

@Composable
fun TaskCard(
    title: String,
    priority: String,
    isDone: Boolean,
    onToggleDone: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    tags: List<String> = emptyList(),
    statusText: String = "In Progress",
    isOverdue: Boolean = false,
    dueText: String? = null,
    onRemind: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    UnifiedItemCard(
        title = title,
        description = description,
        isDone = isDone,
        showCheckbox = true,
        onToggleDone = onToggleDone,
        badge = {
            priorityKindFor(priority)?.let { PriorityBadge(it) }
                ?: PriorityBadge(priority)
        },
        tags = tags,
        footerStatusText = statusText,
        footerStatusKind = statusKindFor(statusText),
        footerStatusIcon = Icons.Default.Schedule,
        footerStatusLate = isOverdue,
        footerRightText = dueText,
        footerActionLabel = if (onRemind != null) "Remind" else null,
        footerActionIcon = if (onRemind != null) Icons.Default.Notifications else null,
        onFooterAction = onRemind,
        onClick = onClick,
        modifier = modifier
    )
}

/**
 * Segmented weekly habit progress indicator.
 * Renders one rounded 6dp segment per target session (up to 14 sessions);
 * gracefully falls back to a smooth proportional bar for very large targets.
 */
@Composable
fun SegmentedHabitProgressBar(
    completed: Int,
    target: Int,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val safeTarget = target.coerceAtLeast(1)
    val clampedCompleted = completed.coerceIn(0, safeTarget)
    val filledColor = s.primary
    val remainingColor = if (s.isDark) s.surface2 else Color(0xFFE3EAF5)
    val segmentShape = RoundedCornerShape(99.dp)

    val a11yModifier = modifier
        .fillMaxWidth()
        .semantics {
            contentDescription = "$clampedCompleted of $safeTarget sessions completed"
            progressBarRangeInfo = ProgressBarRangeInfo(
                current = clampedCompleted.toFloat(),
                range = 0f..safeTarget.toFloat(),
                steps = (safeTarget - 1).coerceAtLeast(0)
            )
        }

    if (safeTarget <= 14) {
        Row(
            modifier = a11yModifier,
            horizontalArrangement = Arrangement.spacedBy(if (safeTarget > 8) 3.dp else 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(safeTarget) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(segmentShape)
                        .background(if (index < clampedCompleted) filledColor else remainingColor)
                )
            }
        }
    } else {
        val ratio = (clampedCompleted.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
        Box(
            modifier = a11yModifier
                .height(6.dp)
                .clip(segmentShape)
                .background(remainingColor)
        ) {
            if (ratio > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio)
                        .height(6.dp)
                        .clip(segmentShape)
                        .background(filledColor)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitCard(
    title: String,
    count: Int,
    target: Int,
    isDoneToday: Boolean,
    onCheckIn: () -> Unit,
    modifier: Modifier = Modifier,
    areaName: String? = null,
    unit: String = "sessions",
    tags: List<String> = emptyList(),
    isSelected: Boolean = false,
    inSelectionMode: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val safeTarget = target.coerceAtLeast(1)
    val cardShape = RoundedCornerShape(12.dp)
    val cardBg = if (inSelectionMode && isSelected) {
        if (s.isDark) s.primarySoft else Color(0xFFEDF4FF)
    } else {
        s.surface
    }
    val cardBorder = if (inSelectionMode && isSelected) {
        BorderStroke(2.dp, s.primary)
    } else {
        BorderStroke(1.dp, s.borderStrong)
    }

    val unitWord = remember(unit) {
        val cleaned = unit.substringBefore("/").trim()
        if (cleaned.isNotBlank()) cleaned else "sessions"
    }
    val progressLabel = "$count of $safeTarget $unitWord"
    val resolvedArea = areaName?.takeIf { it.isNotBlank() } ?: tags.firstOrNull()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                if (inSelectionMode) selected = isSelected
            }
            .then(
                if (onClick != null || onLongClick != null) {
                    Modifier.combinedClickable(
                        onClick = { onClick?.invoke() },
                        onLongClick = onLongClick
                    )
                } else Modifier
            ),
        shape = cardShape,
        color = cardBg,
        border = cardBorder,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (inSelectionMode) {
                        AppCardSelectionBadge(
                            isSelected = isSelected,
                            inSelectionMode = true,
                            size = AppThemeTokens.IconSize.Selection
                        )
                    }
                    Text(
                        text = title,
                        style = typo.subsectionHeading,
                        color = s.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (!resolvedArea.isNullOrBlank()) {
                    Text(
                        text = resolvedArea,
                        style = typo.supportingText,
                        color = s.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = progressLabel,
                    style = typo.supportingText.copy(fontWeight = FontWeight.Medium),
                    color = s.ink2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                SegmentedHabitProgressBar(
                    completed = count,
                    target = safeTarget
                )
            }

            if (!inSelectionMode) {
                val btnBg = if (isDoneToday) s.goodBg else if (s.isDark) s.primarySoft else Color(0xFFEDF4FF)
                val btnContent = if (isDoneToday) s.goodInk else s.primaryInk
                Button(
                    onClick = onCheckIn,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = btnBg,
                        contentColor = btnContent
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = AppThemeTokens.Control.TouchTarget)
                        .semantics {
                            contentDescription = if (isDoneToday) {
                                "Checked in today for $title. Tap to undo."
                            } else {
                                "Check in for $title"
                            }
                        }
                ) {
                    Icon(
                        imageVector = LucideIcons.Check,
                        contentDescription = null,
                        modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isDoneToday) "Done" else "Check in",
                        style = typo.buttonLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun GoalCard(
    title: String,
    progressPct: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tags: List<String> = emptyList(),
    targetDateLabel: String = "Target Ongoing",
    onClick: (() -> Unit)? = null
) {
    val clamped = progressPct.coerceIn(0, 100)
    UnifiedItemCard(
        title = title,
        description = description,
        badge = { SemanticChip("$clamped%", style = if (clamped >= 70) ChipStyle.Good else ChipStyle.Accent) },
        tags = tags,
        progress = clamped / 100f,
        footerStatusText = "Milestone",
        footerStatusIcon = Icons.Default.TrackChanges,
        footerRightText = targetDateLabel,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun ReminderCard(
    title: String,
    timeLabel: String,
    priority: String,
    isDone: Boolean,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    tags: List<String> = emptyList(),
    isLate: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    UnifiedItemCard(
        title = title,
        description = description,
        isDone = isDone,
        onToggleDone = onComplete,
        badge = {
            priorityKindFor(priority)?.let { PriorityBadge(it) }
                ?: PriorityBadge(priority)
        },
        tags = tags,
        footerStatusText = timeLabel,
        footerStatusIcon = Icons.Default.Notifications,
        footerStatusLate = isLate,
        footerActionLabel = "Complete",
        footerActionIcon = Icons.Default.Check,
        onFooterAction = onComplete,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun ScheduleCard(
    title: String,
    startTimeLabel: String,
    dateLabel: String,
    modifier: Modifier = Modifier,
    endTimeLabel: String? = null,
    description: String? = null,
    tags: List<String> = emptyList(),
    onClick: (() -> Unit)? = null
) {
    val range = if (!endTimeLabel.isNullOrBlank()) "$startTimeLabel – $endTimeLabel" else startTimeLabel
    UnifiedItemCard(
        title = title,
        description = description,
        badge = { SemanticChip(startTimeLabel, style = ChipStyle.Accent, icon = Icons.Default.Schedule) },
        tags = tags,
        footerStatusText = dateLabel,
        footerStatusIcon = Icons.Default.CalendarToday,
        footerRightText = range,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun JournalCard(
    title: String,
    dateLabel: String,
    modifier: Modifier = Modifier,
    previewText: String? = null,
    tags: List<String> = emptyList(),
    onClick: (() -> Unit)? = null
) {
    UnifiedItemCard(
        title = title,
        description = previewText,
        badge = { SemanticChip("Note", style = ChipStyle.Neutral) },
        tags = tags,
        footerStatusText = "Entry",
        footerStatusIcon = Icons.Default.EditNote,
        footerRightText = dateLabel,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SharedStatCard(icon, label, value, subtitle, onClick, modifier)
}

@Composable
fun MetricCard(
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    BasicCard(modifier = modifier, onClick = onClick) {
        CaptionText(label)
        Text(value, style = typo.headlineLarge, color = s.ink)
        CaptionText(subtitle)
    }
}

@Composable
fun ProgressCard(
    title: String,
    progressPct: Int,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val clamped = progressPct.coerceIn(0, 100)
    BasicCard(modifier = modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            CardTitle(title, modifier = Modifier.weight(1f))
            SemanticChip("$clamped%", style = if (clamped >= 70) ChipStyle.Good else ChipStyle.Accent)
        }
        LinearProgressBar(progress = clamped / 100f)
        CaptionText(subtitle)
    }
}

@Composable
fun SummaryCard(
    eyebrow: String,
    title: String,
    badgeText: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    BasicCard(modifier = modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                EyebrowText(eyebrow)
                CardTitle(title)
            }
            SemanticChip(badgeText, style = ChipStyle.Accent)
        }
        content()
    }
}

@Composable
fun AnalyticsCard(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    BasicCard(modifier = modifier) {
        SectionTitle(title)
        if (!subtitle.isNullOrBlank()) Subtitle(subtitle)
        content()
    }
}

@Composable
fun ProfileCard(
    initials: String,
    name: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    BasicCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Avatar(initials)
            Column(Modifier.weight(1f)) {
                CardTitle(name)
                Subtitle(subtitle)
            }
        }
    }
}

@Composable
fun FeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BasicCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconContainer(icon)
            Column(Modifier.weight(1f)) {
                CardTitle(title)
                Subtitle(description)
            }
        }
    }
}

@Composable
fun ExpandableCard(
    title: String,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = AppThemeTokens.semantic
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    BasicCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardTitle(title, modifier = Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = s.muted,
                modifier = Modifier.size(20.dp)
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CardsPreview() {
    LifeMaxxingTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TaskCard("Optimize vector latency", "High", false, {}, tags = listOf("AI", "Backend"), dueText = "Due 28 Dec")
            ProgressCard("Weekly execution", 78, "7 of 9 tasks completed")
        }
    }
}
