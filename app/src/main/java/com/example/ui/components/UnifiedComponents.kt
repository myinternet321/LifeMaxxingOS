package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.ui.unit.Constraints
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

/**
 * Standardized icon-button visual variants (Plain is the global default).
 */
enum class AppIconButtonVariant {
    Plain,
    Tonal,
    Outlined,
    Filled,
    Danger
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
 * Centralized reusable icon button with 5 standardized variants (Plain default, Tonal, Outlined, Filled, Danger).
 * Always enforces a >= 48x48dp accessible touch target.
 */
@Composable
fun AppIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AppIconButtonVariant = AppIconButtonVariant.Plain,
    enabled: Boolean = true,
    selected: Boolean = false,
    showDot: Boolean = false,
    iconSize: Dp = 20.dp,
    containerSize: Dp = 40.dp
) {
    val s = AppThemeTokens.semantic
    val effectiveVariant = if (selected && variant == AppIconButtonVariant.Plain) {
        AppIconButtonVariant.Tonal
    } else variant
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cornerShape = if (effectiveVariant == AppIconButtonVariant.Filled) {
        AppThemeTokens.Shape.HeaderAction
    } else {
        AppThemeTokens.Shape.Control
    }

    val bgColor = when (effectiveVariant) {
        AppIconButtonVariant.Plain -> if (isPressed) s.surface2 else Color.Transparent
        AppIconButtonVariant.Tonal -> if (isPressed) s.primarySoft.copy(alpha = 0.85f) else s.primarySoft
        AppIconButtonVariant.Outlined -> if (isPressed) s.surface2 else s.surface
        AppIconButtonVariant.Filled -> if (isPressed) s.primaryHover else s.primary
        AppIconButtonVariant.Danger -> if (isPressed) s.lateBg else Color.Transparent
    }
    val fgColor = when (effectiveVariant) {
        AppIconButtonVariant.Plain -> s.ink2
        AppIconButtonVariant.Tonal -> s.primary
        AppIconButtonVariant.Outlined -> s.ink2
        AppIconButtonVariant.Filled -> s.onPrimary
        AppIconButtonVariant.Danger -> s.danger
    }.let { if (enabled) it else it.copy(alpha = AppThemeTokens.State.DisabledContent) }
    val borderColor = if (effectiveVariant == AppIconButtonVariant.Outlined) s.border else Color.Transparent

    Box(
        modifier = modifier
            .size(AppThemeTokens.Control.TouchTarget)
            .semantics {
                this.contentDescription = contentDescription
                this.role = Role.Button
                if (selected) this.selected = true
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(containerSize)
                .clip(cornerShape)
                .background(bgColor)
                .then(
                    if (borderColor != Color.Transparent) {
                        Modifier.border(1.dp, borderColor, cornerShape)
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(iconSize)
            )
            if (showDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-6).dp, y = 6.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(s.primary)
                        .border(1.5.dp, s.surface, CircleShape)
                )
            }
        }
    }
}

/**
 * 48dp utility action with a 20dp icon.
 * Neutral defaults to borderless Plain; Tinted maps to Tonal; Selected maps to Filled.
 */
@Composable
fun AppCircularIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CircularButtonStyle = CircularButtonStyle.Tinted,
    showDot: Boolean = false,
    size: Dp = 40.dp,
    shape: IconButtonShape = LocalAppIconButtonShape.current
) {
    val variant = when (style) {
        CircularButtonStyle.Tinted -> AppIconButtonVariant.Tonal
        CircularButtonStyle.Neutral -> AppIconButtonVariant.Plain
        CircularButtonStyle.Selected -> AppIconButtonVariant.Filled
    }
    AppIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        showDot = showDot,
        iconSize = 20.dp,
        containerSize = size
    )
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
                    color = s.primaryInk,
                    modifier = Modifier
                        .clip(AppThemeTokens.Shape.Chip)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * Descriptor for a tab item in [AppSegmentedTabs].
 */
data class AppSegmentedTabItem<K>(
    val key: K,
    val label: String,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val testTag: String? = null
)

/**
 * Custom-branded segmented tab panel for LifeMaxxing OS.
 *
 * - Container: #EDF2FB (Light) / semantic.field (Dark), 1dp #D5DFF0 border, 12dp radius, 50dp min height, 1dp padding
 * - Selected tab: #FFFFFF (Light) / semantic.surface2 (Dark), 1dp #B8CDF8 border, 10dp radius, #2563EB 14sp Medium text
 * - Unselected tab: Transparent, #475569 (Light) / semantic.ink2 (Dark) 14sp Medium text
 * - Adapts to horizontal scroll for >4 tabs, long labels, or large font scaling.
 * - Respects system reduced-motion settings and maintains >= 48dp touch targets.
 */
@Composable
fun <K> AppSegmentedTabs(
    tabs: List<AppSegmentedTabItem<K>>,
    selectedKey: K,
    onSelect: (K) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    scrollable: Boolean? = null
) {
    val s = AppThemeTokens.semantic
    val context = LocalContext.current
    val fontScale = LocalDensity.current.fontScale

    val reducedMotion = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
    val animDuration = if (reducedMotion) 0 else 175

    val containerShape = AppThemeTokens.Shape.Control
    val selectedTabShape = RoundedCornerShape(9.dp)

    val containerBg = s.surfaceTrack
    val containerBorder = if (s.isDark) s.border else Color.Transparent
    val selectedBg = if (s.isDark) s.surface2 else s.surface
    val selectedBorder = if (s.isDark) s.borderStrong else Color.Transparent
    val selectedTextColor = s.ink
    val unselectedTextColor = s.muted

    val maxLabelLen = remember(tabs) { tabs.maxOfOrNull { it.label.length } ?: 0 }
    val hasIcons = remember(tabs) { tabs.any { it.icon != null } }
    val useScrollable = scrollable ?: (
        tabs.size > 4 ||
            fontScale >= 1.3f ||
            (tabs.size >= 4 && (maxLabelLen >= 10 || hasIcons)) ||
            (tabs.size >= 3 && maxLabelLen >= 15)
        )

    val rowModifier = modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min)
        .heightIn(min = 44.dp)
        .selectableGroup()
        .clip(containerShape)
        .background(containerBg)
        .then(if (containerBorder != Color.Transparent) Modifier.border(1.dp, containerBorder, containerShape) else Modifier)
        .padding(4.dp)
        .then(if (useScrollable) Modifier.horizontalScroll(rememberScrollState()) else Modifier)

    Row(
        modifier = rowModifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val isSelected = tab.key == selectedKey
            val isEnabled = enabled && tab.enabled
            val interactionSource = remember(tab.key) { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            val tabBg by animateColorAsState(
                targetValue = when {
                    isSelected -> selectedBg
                    isPressed -> selectedBg.copy(alpha = 0.4f)
                    else -> selectedBg.copy(alpha = 0f)
                },
                animationSpec = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),
                label = "segmented_tab_bg"
            )
            val tabBorder by animateColorAsState(
                targetValue = if (isSelected) selectedBorder else selectedBorder.copy(alpha = 0f),
                animationSpec = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),
                label = "segmented_tab_border"
            )
            val targetTextColor = when {
                !isEnabled -> s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
                isSelected -> selectedTextColor
                else -> unselectedTextColor
            }
            val tabTextColor by animateColorAsState(
                targetValue = targetTextColor,
                animationSpec = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),
                label = "segmented_tab_text"
            )

            val cellModifier = if (useScrollable) {
                Modifier
                    .fillMaxHeight()
                    .heightIn(min = 36.dp)
            } else {
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 36.dp)
            }

            Box(
                modifier = cellModifier
                    .clip(selectedTabShape)
                    .background(tabBg)
                    .then(
                        if (tabBorder.alpha > 0.01f) {
                            Modifier.border(1.dp, tabBorder, selectedTabShape)
                        } else Modifier
                    )
                    .semantics {
                        selected = isSelected
                        role = Role.Tab
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = isEnabled,
                        role = Role.Tab,
                        onClick = { onSelect(tab.key) }
                    )
                    .then(if (tab.testTag != null) Modifier.testTag(tab.testTag) else Modifier)
                    .padding(horizontal = if (useScrollable) 12.dp else 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    if (tab.icon != null) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = tabTextColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = tab.label,
                        style = AppThemeTypography.typography.buttonLabel.copy(
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                        ),
                        color = tabTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Convenience string-based overload of [AppSegmentedTabs] preserving full backward compatibility.
 */
@Composable
fun AppSegmentedTabs(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    scrollable: Boolean? = null
) {
    AppSegmentedTabs(
        tabs = options.map { AppSegmentedTabItem(key = it, label = it) },
        selectedKey = selected,
        onSelect = onSelect,
        modifier = modifier,
        enabled = enabled,
        scrollable = scrollable
    )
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
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CategoryCard(
    name: String,
    itemCount: Int,
    doneCount: Int,
    progressPct: Int,
    isAlternate: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isSelected: Boolean = false,
    isActive: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val bannerColor = when {
        !isActive -> s.surface2
        isAlternate -> s.catB
        else -> s.catA
    }
    val bannerTitleColor = if (isActive) s.catInk else s.muted
    val bannerSubColor = if (isActive) s.catSub else s.muted.copy(alpha = 0.8f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isActive) 1f else 0.65f)
            .clip(AppThemeTokens.Shape.Card)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = AppThemeTokens.Shape.Card,
        color = s.surface,
        border = BorderStroke(
            if (isSelected) 2.dp else 1.dp,
            if (isSelected) s.primary else s.border
        ),
        shadowElevation = if (s.isDark || !isActive) 0.dp else 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bannerColor)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = name,
                        style = typo.cardTitle.copy(fontWeight = FontWeight.SemiBold),
                        color = bannerTitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isActive) {
                        Box(
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .clip(AppThemeTokens.Shape.Pill)
                                .background(s.border.copy(alpha = 0.7f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Disabled",
                                style = typo.badgeLabel.copy(fontSize = 10.sp, lineHeight = 13.sp),
                                color = s.muted,
                                maxLines = 1
                            )
                        }
                    }
                }
                Text(
                    text = if (itemCount == 1) "1 Item" else "$itemCount Items",
                    style = typo.badgeLabel,
                    color = bannerSubColor,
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
    inSelectionMode: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val cardShape = AppThemeTokens.Shape.Card
    val cardBorderColor = if (inSelectionMode && isSelected) s.primary else s.border
    val cardBg = if (inSelectionMode && isSelected) s.primarySoft else s.surface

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
            border = BorderStroke(if (inSelectionMode && isSelected) 1.5.dp else 1.dp, cardBorderColor),
            shadowElevation = 0.dp
    ) {
        Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
                // Top row: 22dp rounded-square checkbox (48dp touch target in normal mode) + title + badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                    if (inSelectionMode) {
                        AppCardSelectionBadge(
                            isSelected = isSelected,
                            inSelectionMode = true,
                            size = AppThemeTokens.IconSize.Selection
                        )
                    } else if (showCheckbox && onToggleDone != null) {
                        val checkboxShape = RoundedCornerShape(7.dp)
                        Box(
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .layout { measurable, _ ->
                                    val touchPx = AppThemeTokens.Control.TouchTarget.roundToPx()
                                    val visualPx = AppThemeTokens.Control.Checkbox.roundToPx()
                                    val placeable = measurable.measure(Constraints.fixed(touchPx, touchPx))
                                    val offset = (visualPx - touchPx) / 2
                                    layout(visualPx, visualPx) {
                                        placeable.place(offset, offset)
                                    }
                                }
                                .toggleable(
                                    value = isDone,
                                    role = Role.Checkbox,
                                    onValueChange = { onToggleDone() }
                                )
                                .semantics {
                                    contentDescription = if (isDone) "Mark incomplete" else "Mark complete"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(AppThemeTokens.Control.Checkbox)
                                    .clip(checkboxShape)
                                    .background(if (isDone) s.primary else Color.Transparent)
                                    .then(
                                        if (!isDone) Modifier.border(2.dp, s.borderStrong, checkboxShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = s.onPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    Column(
                    modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                        Text(
                            text = title,
                            style = typo.subsectionHeading.copy(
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
                    if (inSelectionMode) {
                        Text(
                            text = completedFooterLabel,
                            style = typo.description.copy(fontWeight = FontWeight.Medium),
                            color = s.goodInk,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    } else {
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
                                    modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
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
                            if (!inSelectionMode && footerActionLabel != null && onFooterAction != null) {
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
 * Clean horizontal tile with 36dp rounded (10dp) domain-tinted icon badge + title & muted subtitle.
 */
@Composable
fun ToolTile(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconBg: Color? = null,
    iconTint: Color? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = AppThemeTokens.Shape.HeaderAction,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(AppThemeTokens.Shape.TileIcon)
                    .background(iconBg ?: s.primarySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint ?: s.primaryInk,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = typo.settingsRowTitle,
                    color = s.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = typo.supportingText.copy(fontSize = 12.sp, lineHeight = 16.sp),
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
        textStyle = typo.inputValue.copy(
            color = if (enabled) s.ink else s.muted
        ),
        label = if (label.isNotEmpty()) {
            {
                Text(
                    text = label,
                    style = typo.supportingText.copy(fontSize = 12.sp, lineHeight = 16.sp)
                )
            }
        } else null,
        placeholder = if (placeholder.isNotEmpty()) {
            {
                Text(
                    text = placeholder,
                    style = typo.inputValue.copy(color = s.muted)
                )
            }
        } else null,
        supportingText = if (!helperText.isNullOrBlank()) {
            {
                Text(
                    text = helperText,
                    style = typo.supportingText,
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
                        style = typo.supportingText.copy(fontSize = 12.sp, lineHeight = 16.sp),
                        color = if (expanded) s.primary else s.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = optionLabel(selected),
                    style = typo.inputValue,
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
        AppSelectionMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = options.map { option ->
                AppSelectionMenuItem(
                    key = option,
                    label = optionLabel(option)
                )
            },
            selectedKey = selected,
            onSelect = onSelect
        )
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
                    style = typo.settingsRowTitle,
                    color = if (enabled) s.ink else s.muted
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = typo.supportingText,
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
 * Single-source-of-truth WindowInsets modifier for bottom-aligned toolbars,
 * sticky form action bars, and keyboard-aware footers.
 *
 * Uses `WindowInsets.ime.union(WindowInsets.navigationBars).only(WindowInsetsSides.Bottom)`
 * so the footer sits flush against the top edge of the keyboard when open (frame-synced
 * with Android's native IME animation) and respects navigation/gesture insets when closed,
 * without adding duplicate bottom padding or landscape horizontal insets.
 */
@Composable
fun Modifier.keyboardAwareFooterInsets(): Modifier =
    this.windowInsetsPadding(
        WindowInsets.ime
            .union(WindowInsets.navigationBars)
            .only(WindowInsetsSides.Bottom)
    )

/**
 * Reusable horizontal swipe modifier for navigating between adjacent tabs.
 * Triggers when cumulative horizontal drag exceeds [thresholdDp] without
 * interfering with vertical scrolling inside LazyColumn / Scrollable content.
 */
fun <K> Modifier.horizontalTabSwipe(
    tabKeys: List<K>,
    selectedKey: K,
    onSelect: (K) -> Unit,
    thresholdDp: Dp = 64.dp
): Modifier = this.pointerInput(tabKeys, selectedKey) {
    val thresholdPx = thresholdDp.toPx()
    var totalDrag = 0f
    var handled = false
    detectHorizontalDragGestures(
        onDragStart = {
            totalDrag = 0f
            handled = false
        },
        onHorizontalDrag = { _, dragAmount ->
            if (!handled) {
                totalDrag += dragAmount
                val currentIdx = tabKeys.indexOf(selectedKey)
                if (currentIdx >= 0) {
                    if (totalDrag <= -thresholdPx && currentIdx < tabKeys.lastIndex) {
                        handled = true
                        onSelect(tabKeys[currentIdx + 1])
                    } else if (totalDrag >= thresholdPx && currentIdx > 0) {
                        handled = true
                        onSelect(tabKeys[currentIdx - 1])
                    }
                }
            }
        }
    )
}

/**
 * Single consistent swipeable & animated tab content container for all tabbed screens.
 * Pairs [horizontalTabSwipe] with [AnimatedContent] using [GlobalScreenTransitions.tabSlideTransitionSpec]
 * so both tab clicks and horizontal swipes produce the exact same directional slide animation.
 */
@Composable
fun <K> AppTabContent(
    tabKeys: List<K>,
    selectedKey: K,
    onSelect: (K) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "tab_content_transition",
    content: @Composable (K) -> Unit
) {
    AnimatedContent(
        targetState = selectedKey,
        transitionSpec = {
            val fromIndex = tabKeys.indexOf(initialState)
            val toIndex = tabKeys.indexOf(targetState)
            GlobalScreenTransitions.tabSlideTransitionSpec(isForward = toIndex >= fromIndex)
        },
        label = label,
        modifier = modifier.horizontalTabSwipe(
            tabKeys = tabKeys,
            selectedKey = selectedKey,
            onSelect = onSelect
        )
    ) { activeTab ->
        content(activeTab)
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
                .keyboardAwareFooterInsets()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minWidth = 48.dp, minHeight = AppThemeTokens.Form.ButtonHeight)
                    .testTag("dialog_cancel_button"),
                shape = AppThemeTokens.Shape.ActionButton,
                colors = ButtonDefaults.buttonColors(
                    containerColor = s.surface,
                    contentColor = s.ink
                ),
                border = BorderStroke(1.dp, s.borderStrong),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    cancelLabel,
                    style = typo.buttonLabel,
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
                shape = AppThemeTokens.Shape.ActionButton,
                colors = ButtonDefaults.buttonColors(
                    containerColor = s.primary,
                    contentColor = s.onPrimary,
                    disabledContainerColor = s.surfaceTrack,
                    disabledContentColor = s.muted
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    confirmLabel,
                    style = typo.buttonLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
