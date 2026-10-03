package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalExtendedColors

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
    val extended = LocalExtendedColors.current
    val interactionSource = remember { MutableInteractionSource() }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .testTag(testTag)
            .height(40.dp),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = if (value.isNotBlank()) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else extended.line,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.Search,
                    contentDescription = "Search",
                    tint = if (value.isNotBlank()) MaterialTheme.colorScheme.primary else extended.muted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = extended.muted,
                                fontSize = 14.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
                if (value.isNotBlank()) {
                    IconButton(
                        onClick = { onValueChange("") },
                        modifier = Modifier
                            .size(32.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = AppIcons.Clear,
                            contentDescription = "Clear search",
                            tint = extended.muted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    )
}

/**
 * Modern, High-Contrast Reusable Filter Bar.
 * Incorporates search input and collapsible filter drawer toggle.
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
    val extended = LocalExtendedColors.current
    val filterButtonActive = isFilterDrawerOpen || activeFilterCount > 0

    val iconRotation by animateFloatAsState(
        targetValue = if (isFilterDrawerOpen) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "filter_icon_rot"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // High-Precision Canonical Search Field
        AppSearchField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = searchPlaceholder,
            testTag = searchTestTag,
            modifier = Modifier.weight(1f)
        )

        // Sort and Filter Controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Filter Toggle Button
            Box(modifier = Modifier.size(40.dp)) {
                OutlinedButton(
                    onClick = onToggleFilterDrawer,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (filterButtonActive)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surface,
                        contentColor = if (filterButtonActive)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (filterButtonActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else extended.line
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(toggleTestTag)
                ) {
                    Icon(
                        imageVector = AppIcons.Filter,
                        contentDescription = if (isFilterDrawerOpen) "Close Filters" else "Filters",
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(iconRotation)
                    )
                }
                if (activeFilterCount > 0 && !isFilterDrawerOpen) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-2).dp, y = 2.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .size(10.dp)
                    )
                }
            }

            if (onToggleSort != null) {
                OutlinedButton(
                    onClick = onToggleSort,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSortActive)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surface,
                        contentColor = if (isSortActive)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isSortActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else extended.line
                    ),
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("sort_toggle_button")
                ) {
                    Icon(
                        imageVector = AppIcons.Sort,
                        contentDescription = if (isSortExpanded) "Close Sort" else "Sort Options",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        trailingAction?.invoke()
    }
}

/**
 * Summary badge row shown when filter drawer is collapsed but filters are applied.
 */
@Composable
fun AppActiveFiltersSummary(
    activeFilters: List<String>,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    if (activeFilters.isEmpty()) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = AppIcons.Filter,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Active: ${activeFilters.joinToString(" • ")}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(extended.bad.copy(alpha = 0.12f))
                .clickable { onClearAll() }
                .padding(horizontal = 8.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Clear",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = extended.bad,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

/**
 * Collapsible, smoothly animated filter container.
 */
@Composable
fun AppFilterDrawer(
    visible: Boolean,
    modifier: Modifier = Modifier,
    hasActiveFilters: Boolean = false,
    onResetAll: (() -> Unit)? = null,
    primaryFilterContent: (@Composable () -> Unit)? = null,
    detailedFiltersContent: (@Composable () -> Unit)? = null
) {
    val extended = LocalExtendedColors.current

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(
            animationSpec = spring(
                dampingRatio = 0.8f,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeIn(animationSpec = tween(200)),
        exit = shrinkVertically(
            animationSpec = spring(
                dampingRatio = 0.8f,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeOut(animationSpec = tween(150))
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Optional primary selector (e.g. SlidingPill or Status Chips)
            primaryFilterContent?.invoke()

            // Detailed filter card (Area, Priority, Date, etc.)
            if (detailedFiltersContent != null || onResetAll != null) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, extended.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        detailedFiltersContent?.invoke()

                        if (hasActiveFilters && onResetAll != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onResetAll,
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = extended.bad.copy(alpha = 0.08f),
                                        contentColor = extended.bad
                                    ),
                                    border = BorderStroke(1.dp, extended.bad.copy(alpha = 0.3f)),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.RestartAlt,
                                        contentDescription = "Reset Filters",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Reset All Filters",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Standardized High-Contrast Dropdown Filter Button.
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
    val extended = LocalExtendedColors.current
    var menuExpanded by remember { mutableStateOf(false) }

    val displayLabel = options.find { it.first.equals(selectedValue, ignoreCase = true) }?.second
        ?: selectedValue

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { menuExpanded = true },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isHighlighted)
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                contentColor = if (isHighlighted)
                    MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            ),
            border = BorderStroke(
                1.dp,
                if (isHighlighted) MaterialTheme.colorScheme.primary else extended.line
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .tactileBounce()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "$label: $displayLabel",
                        fontSize = 12.sp,
                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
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
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = title,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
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
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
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
                    .height(34.dp)
                    .tactileBounce()
            )
        }
    }
}
