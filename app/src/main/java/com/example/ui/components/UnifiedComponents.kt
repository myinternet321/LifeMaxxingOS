package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography

enum class CircularButtonStyle {
    Tinted,
    Neutral,
    Selected
}

/** Utility controls are rounded squares; avatars and circular actions can opt out explicitly. */
enum class IconButtonShape { Circle, RoundedSquare }

internal val LocalAppIconButtonShape = staticCompositionLocalOf { IconButtonShape.Circle }

enum class ChipStyle {
    Neutral,
    High,
    Medium,
    Low,
    Good,
    Urgent,
    Late,
    Accent
}

/**
 * Supported task and reminder status values. Use the typed overloads when the
 * value is known; string overloads remain available for imported data.
 */
enum class StatusKind {
    Completed,
    Overdue,
    Due,
    Upcoming,
    Scheduled,
    InProgress,
    Paused
}

/** Supported priority values for semantic badges. */
enum class PriorityKind {
    Critical,
    Urgent,
    High,
    Medium,
    Low
}

internal fun normalizedSemanticValue(value: String): String =
    value.trim().lowercase()

/** Returns the semantic status for a presentation label, or null for free-form text. */
fun statusKindFor(value: String?): StatusKind? = value?.let {
    when (normalizedSemanticValue(it)) {
    "completed", "done", "good", "on track" -> StatusKind.Completed
    // Keep legacy imported labels mapped to their established semantic styles.
    "overdue", "missed", "late", "urgent", "critical" -> StatusKind.Overdue
    "due", "high" -> StatusKind.Due
    "paused" -> StatusKind.Paused
    "upcoming" -> StatusKind.Upcoming
    "in progress", "active" -> StatusKind.InProgress
    "scheduled" -> StatusKind.Scheduled
    else -> null
    }
}

internal fun statusStyleFor(status: String): ChipStyle =
    statusKindFor(status)?.let(::statusStyleFor) ?: ChipStyle.Neutral

internal fun statusStyleFor(status: StatusKind): ChipStyle = when (status) {
    StatusKind.Completed -> ChipStyle.Good
    StatusKind.Overdue -> ChipStyle.Late
    StatusKind.Due, StatusKind.Paused -> ChipStyle.High
    StatusKind.Upcoming, StatusKind.Scheduled, StatusKind.InProgress -> ChipStyle.Accent
}

internal fun statusLabelFor(status: StatusKind): String = when (status) {
    StatusKind.Completed -> "Completed"
    StatusKind.Overdue -> "Overdue"
    StatusKind.Due -> "Due"
    StatusKind.Upcoming -> "Upcoming"
    StatusKind.Scheduled -> "Scheduled"
    StatusKind.InProgress -> "In Progress"
    StatusKind.Paused -> "Paused"
}

internal fun priorityStyleFor(priority: PriorityKind): ChipStyle = when (priority) {
    PriorityKind.Critical, PriorityKind.Urgent -> ChipStyle.Urgent
    PriorityKind.High -> ChipStyle.High
    PriorityKind.Medium -> ChipStyle.Medium
    PriorityKind.Low -> ChipStyle.Low
}

/**
 * Resolves imported priority text without changing the caller's displayed label.
 * Keep this as the single string-to-typed priority mapping for both overloads.
 */
/** Returns the semantic priority for a presentation label, or null for free-form text. */
fun priorityKindFor(priority: String?): PriorityKind? = priority?.let {
    when (normalizedSemanticValue(it)) {
    "critical" -> PriorityKind.Critical
    "urgent" -> PriorityKind.Urgent
    "high" -> PriorityKind.High
    "medium" -> PriorityKind.Medium
    "low" -> PriorityKind.Low
    else -> null
    }
}

internal fun priorityLabelFor(priority: PriorityKind): String = when (priority) {
    PriorityKind.Critical -> "Critical"
    PriorityKind.Urgent -> "Urgent"
    PriorityKind.High -> "High"
    PriorityKind.Medium -> "Medium"
    PriorityKind.Low -> "Low"
}

/**
 * 48dp utility action with a 22dp icon. Circular outside top bars by default.
 * [shape] can explicitly preserve a circle inside a rounded-square top-bar action slot.
 * Apply compact visual [size] here, not a sub-48dp fixed size to [modifier].
 */
@Composable
fun AppCircularIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CircularButtonStyle = CircularButtonStyle.Tinted,
    showDot: Boolean = false,
    size: Dp = AppThemeTokens.Control.IconButton,
    shape: IconButtonShape = LocalAppIconButtonShape.current
) {
    val s = AppThemeTokens.semantic
    val visualShape = if (shape == IconButtonShape.Circle) CircleShape else AppThemeTokens.Shape.Control
    val bgColor = when (style) {
        CircularButtonStyle.Tinted -> s.primarySoft
        CircularButtonStyle.Neutral -> s.surface2
        CircularButtonStyle.Selected -> s.primary
    }
    val fgColor = when (style) {
        CircularButtonStyle.Tinted -> s.primaryInk
        CircularButtonStyle.Neutral -> s.ink2
        CircularButtonStyle.Selected -> s.onPrimary
    }
    val borderColor = when (style) {
        CircularButtonStyle.Neutral -> s.border
        else -> Color.Transparent
    }

    CompactInteractiveTarget(
        onClick = onClick,
        modifier = modifier,
        contentDescription = contentDescription
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .aspectRatio(1f)
                .clip(visualShape)
                .background(bgColor)
                .then(
                    if (borderColor != Color.Transparent) {
                        Modifier.border(1.dp, borderColor, visualShape)
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(AppThemeTokens.Control.Icon)
            )
            if (showDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-6).dp, y = 6.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(s.danger)
                        .border(1.5.dp, s.surface, CircleShape)
                )
            }
        }
    }
}

/**
 * Standardized section header: left 15sp Bold title, optional right muted 12sp action link.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = typo.sectionTitle,
            color = s.ink,
            modifier = Modifier.semantics { heading() }
        )
        if (actionLabel != null && onAction != null) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Button, onClick = onAction),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = typo.description.copy(fontWeight = FontWeight.SemiBold),
                    color = s.muted,
                    modifier = Modifier
                        .clip(AppThemeTokens.Shape.Chip)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * Equal-width tabs with a full-cell selected surface and real 48dp touch cells.
 * Selection remains caller-owned; labels truncate rather than widening a cell.
 */
@Composable
fun AppSegmentedTabs(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val trackColor = if (s.isDark) s.field else s.surface2
    val activePillColor = if (s.isDark) s.surface2 else s.surface

    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
            .clip(AppThemeTokens.Shape.Control)
            .background(trackColor)
            .border(1.dp, s.border, AppThemeTokens.Shape.Control)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                CompactInteractiveTarget(
                    onClick = { onSelect(option) },
                    modifier = Modifier.fillMaxWidth(),
                    role = Role.Tab,
                    selected = isSelected
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 38.dp)
                            .then(
                                if (isSelected && !s.isDark) {
                                    Modifier.shadow(2.dp, AppThemeTokens.Shape.Pill, clip = false)
                                } else Modifier
                            )
                            .clip(AppThemeTokens.Shape.Pill)
                            .background(if (isSelected) activePillColor else Color.Transparent)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            style = typo.description.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isSelected) s.ink else s.ink2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * 5dp rounded linear progress bar (surface2 track, primary fill).
 */
@Composable
fun AppProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    fillColor: Color? = null
) {
    val s = AppThemeTokens.semantic
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(CircleShape)
            .background(s.surface2)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(fillColor ?: s.primary)
            )
        }
    }
}

/**
 * Flat Category Card used identically on Home and Areas.
 */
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
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val bannerColor = if (isAlternate) s.catB else s.catA

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = AppThemeTokens.Shape.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = if (s.isDark) 0.dp else 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bannerColor)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = name,
                    style = typo.body.copy(fontWeight = FontWeight.Bold),
                    color = s.catInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (itemCount == 1) "1 Item" else "$itemCount Items",
                    style = typo.chip.copy(fontWeight = FontWeight.Medium),
                    color = s.catSub,
                    maxLines = 1
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(s.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$progressPct%",
                        style = typo.chip.copy(fontWeight = FontWeight.Bold),
                        color = s.ink
                    )
                    Text(
                        text = "$doneCount/$itemCount done",
                        style = typo.dockLabel,
                        color = s.muted
                    )
                }
                AppProgressBar(progress = progressPct / 100f)
            }
        }
    }
}

/**
 * Noninteractive semantic badge: 32dp minimum visual height and 14sp token text.
 */
@Composable
fun SemanticChip(
    text: String,
    modifier: Modifier = Modifier,
    style: ChipStyle = ChipStyle.Neutral,
    icon: ImageVector? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val (bg, fg) = when (style) {
        ChipStyle.Neutral -> s.surface2 to s.ink2
        ChipStyle.High -> s.highBg to s.highInk
        ChipStyle.Medium, ChipStyle.Accent -> s.mediumBg to s.mediumInk
        ChipStyle.Low -> s.lowBg to s.lowInk
        ChipStyle.Good -> s.goodBg to s.goodInk
        ChipStyle.Urgent, ChipStyle.Late -> s.lateBg to s.lateInk
    }

    Row(
        modifier = modifier
            .heightIn(min = AppThemeTokens.Control.BadgeHeight)
            .clip(AppThemeTokens.Shape.Chip)
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = text,
            style = typo.chip,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PriorityBadge(priority: String, modifier: Modifier = Modifier) {
    val typedPriority = priorityKindFor(priority)
    // Imported/free-form values retain their display text. Unknown values keep
    // the established Medium visual treatment without being relabeled.
    SemanticChip(
        text = priority,
        style = typedPriority?.let(::priorityStyleFor) ?: ChipStyle.Medium,
        modifier = modifier
    )
}

/**
 * Typed priority badge. Unknown imported priorities should use the string
 * overload, which retains the existing Medium fallback.
 */
@Composable
fun PriorityBadge(
    priority: PriorityKind,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    SemanticChip(
        text = priorityLabelFor(priority),
        style = priorityKindFor(priorityLabelFor(priority))?.let(::priorityStyleFor)
            ?: ChipStyle.Medium,
        icon = icon,
        modifier = modifier
    )
}

/**
 * Compact action button used inside UnifiedItemCard footers (Remind, Check in, Complete).
 */
@Composable
fun AppCompactButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    CompactInteractiveTarget(onClick = onClick, modifier = modifier) {
        Row(
            modifier = Modifier
                .heightIn(min = 28.dp)
                .clip(AppThemeTokens.Shape.Pill)
                .background(s.surface2)
                .border(1.dp, s.border, AppThemeTokens.Shape.Pill)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = s.primaryInk,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                style = typo.chip,
                color = s.ink2,
                maxLines = 1
            )
        }
    }
}

/**
 * Shared item anatomy: 16dp padding, token title/description, semantic badge slot,
 * and optional footer. Checkbox visuals are 24dp inside a real 48dp toggle target.
 * All item operations, selection, status, and dates are supplied by the caller.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun UnifiedItemCard(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    description: String? = null,
    isDone: Boolean = false,
    showCheckbox: Boolean = false,
    onToggleDone: (() -> Unit)? = null,
    badge: (@Composable () -> Unit)? = null,
    tags: List<String> = emptyList(),
    progress: Float? = null,
    footerStatusText: String? = null,
    footerStatusKind: StatusKind? = null,
    footerStatusIcon: ImageVector? = null,
    footerStatusLate: Boolean = false,
    footerRightText: String? = null,
    footerActionLabel: String? = null,
    footerActionIcon: ImageVector? = null,
    onFooterAction: (() -> Unit)? = null,
    completedFooterLabel: String = "Completed",
    showFooter: Boolean = true,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val cardBorderColor = if (isSelected) s.primary else s.border
    val cardBg = if (isSelected) s.primarySoft.copy(alpha = 0.35f) else s.surface

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null || onLongClick != null) {
                    Modifier.combinedClickable(
                        onClick = { onClick?.invoke() },
                        onLongClick = onLongClick
                    )
                } else Modifier
            ),
        shape = AppThemeTokens.Shape.Card,
        color = cardBg,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, cardBorderColor),
        shadowElevation = if (s.isDark) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppThemeTokens.Grid.PanelPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top row: checkbox + title (+ optional subtitle) on left, badge on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    if (showCheckbox && onToggleDone != null) {
                        Box(
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(AppThemeTokens.Control.Checkbox)
                                .toggleable(
                                    value = isDone,
                                    role = Role.Checkbox,
                                    onValueChange = { onToggleDone() }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = if (isDone) "Mark incomplete" else "Mark complete",
                                tint = if (isDone) s.primary else s.borderStrong,
                                modifier = Modifier.size(AppThemeTokens.Control.Checkbox)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = title,
                            style = typo.cardTitle.copy(
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (isDone) s.muted else s.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = typo.description.copy(fontWeight = FontWeight.Medium),
                                color = s.ink2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (badge != null) {
                    badge()
                }
            }

            // Optional description
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = typo.description.copy(fontWeight = FontWeight.Medium),
                    color = s.ink2,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Tag chips row
            if (tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tags.forEach { tag ->
                        SemanticChip(text = tag, style = ChipStyle.Neutral)
                    }
                }
            }

            // Optional progress bar (Habits & Goals)
            if (progress != null) {
                AppProgressBar(progress = progress)
            }

            // Divider + Footer
            if (showFooter) {
                HorizontalDivider(thickness = 1.dp, color = s.border)
                if (isDone && onToggleDone != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(AppThemeTokens.Shape.Pill)
                            .clickable(role = Role.Button, onClick = onToggleDone)
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckBox,
                            contentDescription = null,
                            tint = s.goodInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = completedFooterLabel,
                            style = typo.description.copy(fontWeight = FontWeight.SemiBold),
                            color = s.goodInk
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (footerStatusIcon != null) {
                                Icon(
                                    imageVector = footerStatusIcon,
                                    contentDescription = null,
                                    tint = if (footerStatusLate) s.lateInk else s.primaryInk,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            if (!footerStatusText.isNullOrBlank()) {
                                Text(
                                    text = footerStatusKind?.let(::statusLabelFor) ?: footerStatusText,
                                    style = typo.chip.copy(fontWeight = FontWeight.Medium),
                                    color = if (footerStatusLate) s.lateInk else s.ink2,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!footerRightText.isNullOrBlank()) {
                                Text(
                                    text = footerRightText,
                                    style = typo.chip.copy(fontWeight = FontWeight.Medium),
                                    color = s.ink2,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (footerActionLabel != null && onFooterAction != null) {
                                AppCompactButton(
                                    label = footerActionLabel,
                                    icon = footerActionIcon,
                                    onClick = onFooterAction
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 2-column metric card for Home Overview and Analytics.
 */
@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = AppThemeTokens.Shape.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = if (s.isDark) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = s.primaryInk,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    style = typo.chip,
                    color = s.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = typo.headlineLarge,
                color = s.ink,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = typo.chip.copy(fontWeight = FontWeight.Normal),
                color = s.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Clean horizontal tile with 32dp rounded (9dp) primarySoft icon badge + title & muted subtitle.
 */
@Composable
fun ToolTile(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = AppThemeTokens.Shape.Control,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = if (s.isDark) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(AppThemeTokens.Shape.TileIcon)
                    .background(s.primarySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = s.primaryInk,
                    modifier = Modifier.size(17.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = typo.body,
                    color = s.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = typo.chip.copy(fontWeight = FontWeight.Medium),
                        color = s.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Single uniform empty state card across all screens.
 */
@Composable
fun EmptyStateCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppThemeTokens.Shape.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = if (s.isDark) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = title, style = typo.cardTitle, color = s.ink)
            Text(text = description, style = typo.description, color = s.muted)
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                AppCompactButton(label = actionLabel, onClick = onAction)
            }
        }
    }
}

/**
 * Unified search with 48dp rounded-square filter and sort controls.
 */
@Composable
fun AppSearchFilterRow(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    filterActive: Boolean = false,
    onToggleFilter: (() -> Unit)? = null,
    sortActive: Boolean = false,
    onToggleSort: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = AppThemeTokens.Control.InputHeight)
                .clip(AppThemeTokens.Shape.Control)
                .background(s.field)
                .border(1.dp, s.border, AppThemeTokens.Shape.Control)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = s.muted,
                modifier = Modifier.size(AppThemeTokens.Control.Icon)
            )
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = typo.body.copy(fontWeight = FontWeight.Normal),
                        color = s.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = typo.body.copy(fontWeight = FontWeight.Normal, color = s.ink),
                    cursorBrush = SolidColor(s.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (onToggleFilter != null) {
            AppCircularIconButton(
                icon = Icons.Default.FilterList,
                contentDescription = "Filters",
                onClick = onToggleFilter,
                style = if (filterActive) CircularButtonStyle.Selected else CircularButtonStyle.Neutral,
                shape = IconButtonShape.RoundedSquare
            )
        }
        if (onToggleSort != null) {
            AppCircularIconButton(
                icon = Icons.Default.SwapVert,
                contentDescription = "Sort",
                onClick = onToggleSort,
                style = if (sortActive) CircularButtonStyle.Selected else CircularButtonStyle.Neutral,
                shape = IconButtonShape.RoundedSquare
            )
        }
    }
}

/**
 * Native Material 3 outlined text input with integrated floating label, 12dp radius,
 * 56dp minimum height, regular 16sp value text, and clear focus/error/disabled states.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    inputTestTag: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    supportingText: String? = null,
    errorMessage: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val form = AppThemeTokens.Form
    val showError = isError || !errorMessage.isNullOrBlank()
    val helperText = if (showError && !errorMessage.isNullOrBlank()) errorMessage else supportingText

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (singleLine) form.InputMinHeight else 88.dp)
            .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier),
        enabled = enabled,
        readOnly = readOnly,
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        isError = showError,
        shape = AppThemeTokens.Shape.Control,
        textStyle = typo.body.copy(
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal,
            color = if (enabled) s.ink else s.muted
        ),
        label = if (label.isNotEmpty()) {
            {
                Text(
                    text = label,
                    style = typo.description.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal)
                )
            }
        } else null,
        placeholder = if (placeholder.isNotEmpty()) {
            {
                Text(
                    text = placeholder,
                    style = typo.body.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = s.muted
                    )
                )
            }
        } else null,
        supportingText = if (!helperText.isNullOrBlank()) {
            {
                Text(
                    text = helperText,
                    style = typo.description.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
                    color = if (showError) s.danger else s.muted
                )
            }
        } else null,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = s.surface,
            unfocusedContainerColor = if (s.isDark) s.field else s.bg,
            disabledContainerColor = s.surface2,
            errorContainerColor = s.surface,
            focusedBorderColor = s.primary,
            unfocusedBorderColor = s.borderStrong,
            disabledBorderColor = s.border,
            errorBorderColor = s.danger,
            focusedLabelColor = s.primary,
            unfocusedLabelColor = s.muted,
            disabledLabelColor = s.muted.copy(alpha = 0.6f),
            errorLabelColor = s.danger,
            focusedLeadingIconColor = s.primary,
            unfocusedLeadingIconColor = s.primary,
            focusedTrailingIconColor = s.primary,
            unfocusedTrailingIconColor = s.muted,
            errorTrailingIconColor = s.danger,
            cursorColor = s.primary,
            errorCursorColor = s.danger
        )
    )
}

/**
 * Standardized two-line inline dropdown selector (62dp min height, 12dp radius,
 * 1dp #D5DFF0 outline, blue dropdown icon, entire surface interactive).
 */
@Composable
fun <T> AppDropdown(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val form = AppThemeTokens.Form
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        val fieldFill = when {
            !enabled -> s.surface2
            expanded -> s.surface
            s.isDark -> s.field
            else -> s.bg
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = form.SelectorMinHeight)
                .clip(AppThemeTokens.Shape.Control)
                .background(fieldFill)
                .border(
                    form.InputBorderWidth,
                    if (expanded) s.primary else s.borderStrong,
                    AppThemeTokens.Shape.Control
                )
                .clickable(enabled = enabled, role = Role.DropdownList) { expanded = true }
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                if (label.isNotEmpty()) {
                    Text(
                        text = label,
                        style = typo.description.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Medium),
                        color = if (expanded) s.primary else s.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = optionLabel(selected),
                    style = typo.body.copy(fontSize = 14.5.sp, fontWeight = FontWeight.Medium),
                    color = if (enabled) s.ink else s.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = if (enabled) s.primary else s.muted,
                modifier = Modifier.size(form.IconSize)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = s.surface
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = optionLabel(option),
                                style = typo.body.copy(
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (isSelected) s.primaryInk else s.ink
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = s.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}

/**
 * Standardized two-line settings row with native Material 3 Switch and subtle optional divider.
 */
@Composable
fun AppSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    showDivider: Boolean = false
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AppThemeTokens.Control.TouchTarget)
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange
                )
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = label,
                    style = typo.body.copy(fontSize = 16.sp, fontWeight = FontWeight.Normal),
                    color = if (enabled) s.ink else s.muted
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = typo.description.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
                        color = s.muted
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = s.onPrimary,
                    checkedTrackColor = s.primary,
                    uncheckedThumbColor = s.muted,
                    uncheckedTrackColor = s.surface2,
                    uncheckedBorderColor = s.borderStrong
                )
            )
        }
        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = s.border)
        }
    }
}

/**
 * Standardized flat surface card container matching design-preview .card.
 */
@Composable
fun AppSurfaceCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    verticalSpacing: Dp = 10.dp,
    content: @Composable () -> Unit
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppThemeTokens.Shape.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = if (s.isDark) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing)
        ) {
            content()
        }
    }
}

/**
 * 2-column sticky bottom action bar for Create/Edit forms.
 * Preserves 48dp minimum touch targets and dialog_cancel_button / dialog_confirm_button testTags.
 */
@Composable
fun FormActionBar(
    confirmLabel: String,
    confirmEnabled: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    cancelLabel: String = "Cancel"
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Column(modifier = modifier.fillMaxWidth().background(s.surface)) {
        HorizontalDivider(thickness = 1.dp, color = s.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minWidth = 48.dp, minHeight = AppThemeTokens.Form.ButtonHeight)
                    .testTag("dialog_cancel_button"),
                shape = AppThemeTokens.Shape.Control,
                colors = ButtonDefaults.buttonColors(
                    containerColor = s.surface2,
                    contentColor = s.ink
                ),
                border = BorderStroke(1.dp, s.border),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    cancelLabel,
                    style = typo.body.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = onConfirm,
                enabled = confirmEnabled,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minWidth = 48.dp, minHeight = AppThemeTokens.Form.ButtonHeight)
                    .testTag("dialog_confirm_button"),
                shape = AppThemeTokens.Shape.Control,
                colors = ButtonDefaults.buttonColors(
                    containerColor = s.primary,
                    contentColor = s.onPrimary,
                    disabledContainerColor = s.primary.copy(alpha = 0.45f),
                    disabledContentColor = s.onPrimary.copy(alpha = 0.85f)
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    confirmLabel,
                    style = typo.body.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
