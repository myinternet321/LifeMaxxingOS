package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LocalExtendedColors

/**
 * Represents a single applied filter chip that can be individually removed.
 */
data class ActiveFilterChip(
    val label: String,
    val onRemove: () -> Unit
)

/**
 * Canonical Universal Search Field for LifeMaxxing OS.
 * Features:
 * - Perfectly aligned search icon and placeholder text vertically and horizontally.
 * - Single consistent layout across the entire application.
 * - Ample horizontal spacing (10dp) between search icon and input text.
 * - Zero clipping or truncation on narrow screens, large font scales, and both Light/Dark themes.
 * - Seamless trailing clear button when search query is non-empty.
 */
@Composable
fun AppSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "filter_search_input"
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val fieldShape = RoundedCornerShape(12.dp)
    val textStyle = typo.body.copy(
        fontSize = 16.sp,
        lineHeight = 20.sp,
        color = s.ink,
        fontWeight = FontWeight.Normal
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .testTag(testTag)
            .semantics { contentDescription = placeholder }
            .heightIn(min = AppThemeTokens.Control.TouchTarget),
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(s.primary),
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = AppThemeTokens.Control.TouchTarget)
                    .clip(fieldShape)
                    .background(s.field)
                    .border(
                        width = 1.dp,
                        color = if (isFocused) s.primary else s.borderStrong,
                        shape = fieldShape
                    )
                    .padding(start = 12.dp, end = if (value.isNotEmpty()) 0.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.Search,
                    contentDescription = null,
                    tint = s.muted,
                    modifier = Modifier.size(AppThemeTokens.IconSize.SearchFilterSort)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle.copy(color = s.muted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
                if (value.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(AppThemeTokens.Control.TouchTarget)
                            .semantics { contentDescription = "Clear search" }
                            .clickable(
                                role = Role.Button,
                                onClick = { onValueChange("") }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Clear,
                            contentDescription = null,
                            tint = s.muted,
                            modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                        )
                    }
                }
            }
        }
    )
}

/**
 * Modern, High-Contrast Reusable Filter Bar.
 * Incorporates a 48dp-minimum search field and rounded-square 48dp filter/sort actions.
 * Query, open/active states, callbacks, and test tags remain caller-owned.
 */
@Composable
fun AppFilterBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    isFilterDrawerOpen: Boolean,
    onToggleFilterDrawer: () -> Unit,
    activeFilterCount: Int,
    modifier: Modifier = Modifier,
    searchPlaceholder: String = "Search...",
    searchTestTag: String = "filter_search_input",
    toggleTestTag: String = "filter_toggle_button",
    isSortExpanded: Boolean = false,
    onToggleSort: (() -> Unit)? = null,
    isSortActive: Boolean = false,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val filterButtonActive = isFilterDrawerOpen || activeFilterCount > 0
    val sortButtonActive = isSortExpanded || isSortActive

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppSearchField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = searchPlaceholder,
            testTag = searchTestTag,
            modifier = Modifier.weight(1f)
        )

        AppCircularIconButton(
            icon = AppIcons.Filter,
            contentDescription = if (isFilterDrawerOpen) "Close filters" else "Filters",
            onClick = onToggleFilterDrawer,
            style = if (filterButtonActive) CircularButtonStyle.Selected else CircularButtonStyle.Neutral,
            showDot = activeFilterCount > 0 && !isFilterDrawerOpen,
            shape = IconButtonShape.RoundedSquare,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .semantics { stateDescription = "$activeFilterCount active" }
                .testTag(toggleTestTag)
        )

        if (onToggleSort != null) {
            AppCircularIconButton(
                icon = AppIcons.Sort,
                contentDescription = if (isSortExpanded) "Close sort" else "Sort",
                onClick = onToggleSort,
                style = if (sortButtonActive) CircularButtonStyle.Selected else CircularButtonStyle.Neutral,
                showDot = isSortActive && !isSortExpanded,
                shape = IconButtonShape.RoundedSquare,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("sort_toggle_button")
            )
        }

        trailingAction?.invoke()
    }
}

/**
 * Shared header for Filter & Sort bottom sheets (18sp Bold title + optional Reset action).
 */
@Composable
internal fun AppControlSheetHeader(
    title: String,
    showReset: Boolean,
    onReset: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = typo.sectionTitle.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold),
            color = s.ink,
            modifier = Modifier.semantics { heading() }
        )
        if (onReset != null) {
            TextButton(
                onClick = onReset,
                enabled = showReset,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("sheet_reset_button")
            ) {
                Text(
                    text = "Reset",
                    style = typo.body,
                    color = if (showReset) s.primaryInk else s.muted.copy(alpha = 0.45f)
                )
            }
        }
    }
}

/**
 * Shared sticky Apply footer for Filter & Sort bottom sheets.
 */
@Composable
internal fun AppControlSheetApplyFooter(
    onApply: () -> Unit,
    applyLabel: String = "Apply",
    showDivider: Boolean = false,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Column(modifier = modifier.fillMaxWidth()) {
        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = s.border)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
                .navigationBarsPadding()
        ) {
            Button(
                onClick = onApply,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = s.primary,
                    contentColor = s.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("sheet_apply_button")
            ) {
                Text(
                    text = applyLabel,
                    style = typo.body.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

/**
 * Removable applied-filter chip row shown only when filters are active.
 */
@Composable
fun AppActiveFiltersSummary(
    chips: List<ActiveFilterChip>,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (chips.isEmpty()) return
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chips.forEach { chip ->
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(AppShapes.Pill)
                    .background(s.primarySoft)
                    .border(1.dp, s.primary.copy(alpha = 0.25f), AppShapes.Pill)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Remove ${chip.label}",
                        onClick = chip.onRemove
                    )
                    .semantics { contentDescription = "Remove filter ${chip.label}" }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = chip.label,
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

        if (chips.size > 1) {
            TextButton(
                onClick = onClearAll,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = "Clear all",
                    style = typo.chip.copy(fontWeight = FontWeight.SemiBold),
                    color = s.primaryInk
                )
            }
        }
    }
}

/**
 * Backward-compatible overload accepting raw string labels.
 */
@Composable
@JvmName("AppActiveFiltersSummaryStrings")
fun AppActiveFiltersSummary(
    activeFilters: List<String>,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeFilters.isEmpty()) return
    AppActiveFiltersSummary(
        chips = activeFilters.map { label -> ActiveFilterChip(label = label, onRemove = onClearAll) },
        onClearAll = onClearAll,
        modifier = modifier
    )
}

/**
 * Reusable Material 3 Filter Bottom Sheet (24dp top corners, drag handle, 16dp padding,
 * 18sp title, Reset action, grouped options, and sticky Apply button).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppFilterBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Filters",
    hasActiveFilters: Boolean = false,
    onResetAll: (() -> Unit)? = null,
    onApply: (() -> Unit)? = null,
    primaryFilterContent: (@Composable () -> Unit)? = null,
    detailedFiltersContent: (@Composable () -> Unit)? = null
) {
    if (!visible) return
    val s = AppThemeTokens.semantic
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = s.surface,
        contentColor = s.ink,
        tonalElevation = 0.dp,
        dragHandle = { BottomSheetDefaults.DragHandle(color = s.borderStrong) },
        modifier = modifier.testTag("app_filter_bottom_sheet")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AppControlSheetHeader(
                title = title,
                showReset = hasActiveFilters,
                onReset = onResetAll
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                primaryFilterContent?.invoke()
                detailedFiltersContent?.invoke()
            }

            AppControlSheetApplyFooter(
                onApply = {
                    onApply?.invoke()
                    onDismiss()
                },
                applyLabel = "Apply filters"
            )
        }
    }
}

/**
 * Backward-compatible alias delegating to [AppFilterBottomSheet].
 */
@Composable
fun AppFilterDrawer(
    visible: Boolean,
    modifier: Modifier = Modifier,
    hasActiveFilters: Boolean = false,
    onResetAll: (() -> Unit)? = null,
    onApply: (() -> Unit)? = null,
    onDismiss: () -> Unit = {},
    primaryFilterContent: (@Composable () -> Unit)? = null,
    detailedFiltersContent: (@Composable () -> Unit)? = null
) {
    AppFilterBottomSheet(
        visible = visible,
        onDismiss = onDismiss,
        modifier = modifier,
        hasActiveFilters = hasActiveFilters,
        onResetAll = onResetAll,
        onApply = onApply,
        primaryFilterContent = primaryFilterContent,
        detailedFiltersContent = detailedFiltersContent
    )
}

/**
 * Standardized two-line inline-label dropdown selector for Filter Bottom Sheets.
 */
@Composable
fun AppDropdownFilterButton(
    label: String,
    selectedValue: String,
    options: List<Pair<String, String>>, // code to display label
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isHighlighted: Boolean = false
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    var menuExpanded by remember { mutableStateOf(false) }

    val displayLabel = options.find { it.first.equals(selectedValue, ignoreCase = true) }?.second
        ?: selectedValue
    val fieldShape = RoundedCornerShape(12.dp)
    val containerColor = if (isHighlighted) {
        if (s.isDark) s.primarySoft.copy(alpha = 0.5f) else s.primarySoft.copy(alpha = 0.35f)
    } else {
        s.surface
    }
    val borderColor = if (isHighlighted) s.primary else s.borderStrong

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(fieldShape)
                .background(containerColor)
                .border(1.dp, borderColor, fieldShape)
                .semantics { contentDescription = "$label, $displayLabel" }
                .clickable(
                    role = Role.DropdownList,
                    onClick = { menuExpanded = true }
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = label,
                    style = typo.description.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = s.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isHighlighted) s.primaryInk else s.muted,
                            modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                        )
                    }
                    Text(
                        text = displayLabel,
                        style = typo.body.copy(
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            fontWeight = if (isHighlighted) FontWeight.Medium else FontWeight.Normal
                        ),
                        color = s.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = s.primaryInk,
                modifier = Modifier.size(AppThemeTokens.IconSize.Chevron)
            )
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier.background(s.surface)
        ) {
            options.forEach { (code, title) ->
                val isSelected = code.equals(selectedValue, ignoreCase = true)
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = s.primaryInk,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = title,
                                style = typo.body.copy(
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (isSelected) s.primaryInk else s.ink
                            )
                        }
                    },
                    onClick = {
                        onOptionSelected(code)
                        menuExpanded = false
                    }
                )
            }
        }
    }
}

/**
 * Standardized High-Contrast Filter Chip Row.
 */
@Composable
fun AppFilterChipRow(
    options: List<Pair<String, String>>, // code to display label
    selectedKey: String,
    onKeySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { (code, label) ->
            val isSelected = code.equals(selectedKey, ignoreCase = true)
            FilterChip(
                selected = isSelected,
                onClick = { onKeySelected(code) },
                label = {
                    Text(
                        text = label,
                        style = com.example.ui.theme.AppThemeTypography.typography.chip,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                shape = RoundedCornerShape(10.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = extended.line,
                    selectedBorderColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .tactileBounce()
            )
        }
    }
}
