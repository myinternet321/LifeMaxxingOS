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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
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
import androidx.compose.material.icons.filled.Tune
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
    val fieldShape = AppThemeTokens.Shape.HeaderAction
    val textStyle = typo.inputValue.copy(color = s.ink)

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
                        width = if (isFocused) 1.5.dp else 1.dp,
                        color = if (isFocused) s.primary else s.border,
                        shape = fieldShape
                    )
                    .padding(start = 14.dp, end = if (value.isNotEmpty()) 4.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.Search,
                    contentDescription = null,
                    tint = s.muted,
                    modifier = Modifier.size(AppThemeTokens.IconSize.SearchFilterSort)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = typo.searchPlaceholder.copy(color = s.placeholder),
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
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(AppShapes.Full)
                                .background(s.surfaceTrack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AppIcons.Clear,
                                contentDescription = null,
                                tint = s.ink2,
                                modifier = Modifier.size(14.dp)
                            )
                        }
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
 * Compact drag handle for Filter & Sort bottom sheets without M3's excessive 44dp vertical padding.
 */
@Composable
internal fun AppControlSheetDragHandle() {
    val s = AppThemeTokens.semantic
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .heightIn(min = 4.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(s.borderStrong)
        )
    }
}

/**
 * Shared header for Filter & Sort bottom sheets (16sp SemiBold title + optional Reset action).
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
            .padding(start = 16.dp, end = 8.dp, top = 0.dp, bottom = 0.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = typo.sectionHeading,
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
                    style = typo.buttonLabel,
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
                shape = AppThemeTokens.Shape.ActionButton,
                colors = ButtonDefaults.buttonColors(
                    containerColor = s.primary,
                    contentColor = s.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = AppThemeTokens.Form.ButtonHeight)
                    .testTag("sheet_apply_button")
            ) {
                Text(
                    text = applyLabel,
                    style = typo.buttonLabel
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
        dragHandle = { AppControlSheetDragHandle() },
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
                    .padding(horizontal = 16.dp, vertical = 8.dp),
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
 * Header Search action button for expandable app-bar search.
 */
@Composable
fun AppHeaderSearchAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasActiveQuery: Boolean = false,
    testTag: String = "header_search_button"
) {
    AppCircularIconButton(
        icon = AppIcons.Search,
        contentDescription = "Search",
        onClick = onClick,
        style = if (hasActiveQuery) CircularButtonStyle.Tinted else CircularButtonStyle.Neutral,
        showDot = hasActiveQuery,
        shape = IconButtonShape.RoundedSquare,
        modifier = modifier.testTag(testTag)
    )
}

/**
 * Combined Filter & Sort header action button.
 * Shows an active indicator dot and accessibility state when filters or non-default sorting are applied.
 */
@Composable
fun AppFilterSortAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeFilterCount: Int = 0,
    isSortActive: Boolean = false,
    isOpen: Boolean = false,
    testTag: String = "filter_toggle_button"
) {
    val totalActive = activeFilterCount + if (isSortActive) 1 else 0
    val isActive = isOpen || totalActive > 0
    AppCircularIconButton(
        icon = Icons.Default.Tune,
        contentDescription = if (isOpen) "Close filter and sort" else "Filter and sort",
        onClick = onClick,
        style = if (isActive) CircularButtonStyle.Tinted else CircularButtonStyle.Neutral,
        showDot = totalActive > 0 && !isOpen,
        shape = IconButtonShape.RoundedSquare,
        modifier = modifier
            .semantics { stateDescription = "$totalActive active" }
            .testTag(testTag)
    )
}

/**
 * Unified Filter & Sort Modal Bottom Sheet:
 * - Drag handle, 18sp Semibold "Filter & sort" header + rounded close button
 * - Sort by dropdown + Order segmented control (using module's exact SortFieldDefinitions)
 * - Module-specific Filters section
 * - Sticky 2-column Reset (outlined) + Apply (primary blue) footer (52dp height, 12dp radius)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AppFilterSortSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Filter & sort",
    sortOptions: List<SortFieldDefinition<T>> = emptyList(),
    draftSortState: GlobalSortState = GlobalSortState(),
    onDraftSortChange: ((GlobalSortState) -> Unit)? = null,
    onResetDraft: () -> Unit,
    onApply: () -> Unit,
    filtersContent: (@Composable () -> Unit)? = null
) {
    if (!visible) return
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = s.surface,
        contentColor = s.ink,
        tonalElevation = 0.dp,
        dragHandle = { AppControlSheetDragHandle() },
        modifier = modifier.testTag("app_filter_bottom_sheet")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header: Title + Close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 14.dp, top = 4.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = typo.sectionHeading.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
                    color = s.ink,
                    modifier = Modifier.semantics { heading() }
                )
                AppCircularIconButton(
                    icon = Icons.Default.Close,
                    contentDescription = "Close",
                    onClick = onDismiss,
                    style = CircularButtonStyle.Neutral,
                    shape = IconButtonShape.RoundedSquare,
                    size = 38.dp,
                    modifier = Modifier.testTag("sheet_close_button")
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (sortOptions.isNotEmpty() && onDraftSortChange != null) {
                    val activeOption = sortOptions.find { it.id == draftSortState.fieldId } ?: sortOptions.first()
                    AppSortSelector(
                        options = sortOptions,
                        selectedFieldId = activeOption.id,
                        onSelectField = { newId ->
                            val picked = sortOptions.find { it.id == newId } ?: activeOption
                            onDraftSortChange(GlobalSortState(fieldId = picked.id, direction = picked.defaultDirection))
                        }
                    )
                    AppSortOrderControl(
                        direction = draftSortState.direction,
                        descLabel = activeOption.descLabel,
                        ascLabel = activeOption.ascLabel,
                        onDirectionChange = { dir ->
                            onDraftSortChange(draftSortState.copy(direction = dir))
                        }
                    )
                }

                if (filtersContent != null) {
                    Text(
                        text = "Filters",
                        style = typo.subsectionHeading.copy(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
                        color = s.ink,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .semantics { heading() }
                    )
                    filtersContent()
                }
            }

            AppFilterSheetFooter(
                onReset = onResetDraft,
                onApply = {
                    onApply()
                    onDismiss()
                }
            )
        }
    }
}

@Composable
fun <T> AppSortSelector(
    options: List<SortFieldDefinition<T>>,
    selectedFieldId: String,
    onSelectField: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.find { it.id == selectedFieldId }?.label ?: options.firstOrNull()?.label ?: ""

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Sort by",
            style = typo.supportingText.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
            color = s.muted
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.Control,
                color = s.field,
                border = BorderStroke(1.dp, s.border),
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.DropdownList) { expanded = true }
                        .semantics { contentDescription = "Sort by, $selectedLabel" }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedLabel,
                        style = typo.inputValue.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                        color = s.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = s.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            AppSelectionMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                items = options.map { AppSelectionMenuItem(key = it.id, label = it.label) },
                selectedKey = selectedFieldId,
                onSelect = onSelectField
            )
        }
    }
}

@Composable
fun AppSortOrderControl(
    direction: SortDirection,
    descLabel: String,
    ascLabel: String,
    onDirectionChange: (SortDirection) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val items = listOf(
        SortDirection.DESCENDING to descLabel,
        SortDirection.ASCENDING to ascLabel
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Order",
            style = typo.supportingText.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
            color = s.muted
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .heightIn(min = 48.dp)
                .selectableGroup()
                .clip(AppShapes.Control)
                .background(s.surfaceTrack)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (dir, label) ->
                val isSelected = dir == direction
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(AppShapes.Pill)
                        .background(if (isSelected) (if (s.isDark) s.surface2 else s.surface) else Color.Transparent)
                        .selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            onClick = { onDirectionChange(dir) }
                        )
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = s.ink,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = label,
                            style = typo.supportingText.copy(
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = if (isSelected) s.ink else s.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppFilterChoiceGroup(
    label: String,
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = typo.supportingText.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
            color = s.muted
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (key, display) ->
                val isSelected = key.equals(selectedKey, ignoreCase = true)
                CompactInteractiveTarget(
                    onClick = { onSelect(key) },
                    role = Role.RadioButton,
                    selected = isSelected
                ) {
                    Surface(
                        shape = AppShapes.Pill,
                        color = if (isSelected) s.primarySoft else s.field,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) s.primary else s.border
                        ),
                        shadowElevation = 0.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = display,
                                style = typo.supportingText.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                                ),
                                color = if (isSelected) s.primaryInk else s.ink2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppFilterSheetFooter(
    onReset: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier,
    resetLabel: String = "Reset",
    applyLabel: String = "Apply"
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val btnStyle = typo.buttonLabel.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
    Column(modifier = modifier.fillMaxWidth().background(s.surface)) {
        HorizontalDivider(thickness = 1.dp, color = s.divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onReset,
                shape = AppShapes.Control,
                border = BorderStroke(1.dp, s.borderStrong),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = s.surface,
                    contentColor = s.ink
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .testTag("sheet_reset_button")
            ) {
                Text(text = resetLabel, style = btnStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Button(
                onClick = onApply,
                shape = AppShapes.Control,
                colors = ButtonDefaults.buttonColors(
                    containerColor = s.primary,
                    contentColor = s.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .testTag("sheet_apply_button")
            ) {
                Text(text = applyLabel, style = btnStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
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
                    style = typo.supportingText.copy(fontSize = 12.sp, lineHeight = 16.sp),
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
                        style = typo.inputValue.copy(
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

        val isPriorityMenu = label.equals("Priority", ignoreCase = true)
        val selectionItems = options.map { (code, title) ->
            val dotIndicator = if (isPriorityMenu && !code.equals("all", ignoreCase = true)) {
                AppMenuIndicator.Dot(priorityMenuDotColor(code))
            } else null
            AppSelectionMenuItem(
                key = code.lowercase(),
                label = title,
                indicator = dotIndicator
            )
        }
        AppSelectionMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            items = selectionItems,
            selectedKey = selectedValue.lowercase(),
            onSelect = { selectedLower ->
                val originalCode = options.find { it.first.equals(selectedLower, ignoreCase = true) }?.first
                    ?: selectedLower
                onOptionSelected(originalCode)
            }
        )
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
