package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Surface
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LocalExtendedColors
import com.example.util.HashtagUtils

/**
 * Compact hashtag badge/chip with optional deletion action.
 */
@Composable
fun HashtagChip(
    tag: String,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onRemove: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    count: Int? = null,
    testTag: String? = null
) {
    val extended = LocalExtendedColors.current
    val display = HashtagUtils.formatDisplay(tag)
    if (display.isBlank()) return

    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        extended.line
    }

    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(containerColor)
            .border(BorderStroke(1.dp, borderColor), MaterialTheme.shapes.small)
            .then(
                if (onClick != null) {
                    Modifier.semantics { selected = isSelected }
                        .clickable(role = Role.Button, onClick = onClick)
                } else Modifier
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = display,
            modifier = if (onRemove != null) Modifier.weight(1f, fill = false) else Modifier,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                fontSize = 11.5.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (count != null && count > 0) {
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.15f))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = contentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        if (onRemove != null) {
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove $display",
                    tint = contentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

/**
 * Compact content-width blue tag chip for form editors.
 * Background #EAF1FF, text #1D4ED8 (Light), 8dp radius, 13sp Medium, optional remove X.
 */
@Composable
fun AppTagChip(
    tag: String,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
    testTag: String? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val cleanLabel = HashtagUtils.normalize(tag).ifBlank { tag.trim().removePrefix("#") }
    if (cleanLabel.isBlank()) return

    val chipBg = s.primarySoft
    val chipInk = s.primaryInk
    val chipBorder = s.primary.copy(alpha = 0.25f)
    val chipShape = RoundedCornerShape(8.dp)

    Row(
        modifier = modifier
            .heightIn(min = 30.dp)
            .clip(chipShape)
            .background(chipBg)
            .border(BorderStroke(1.dp, chipBorder), chipShape)
            .padding(start = 10.dp, end = if (onRemove != null) 4.dp else 10.dp, top = 4.dp, bottom = 4.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = cleanLabel,
            style = typo.supportingText.copy(
                fontSize = 12.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium
            ),
            color = chipInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (onRemove != null) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .semantics { contentDescription = "Remove $cleanLabel" }
                    .clickable(role = Role.Button, onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LucideIcons.X,
                    contentDescription = null,
                    tint = chipInk,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Reusable Tag Picker field for forms:
 * - Header row: "Tags" label on left + "+ Add tag" blue button on right (48dp target)
 * - Wrapping FlowRow of compact content-width blue AppTagChips with inline remove X
 * - Tapping "+ Add tag" opens the "Manage tags" ModalBottomSheet supporting search,
 *   multi-select, and inline "+ Create \"...\"" draft tag creation.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HashtagPickerField(
    selectedHashtags: List<String>,
    onHashtagsChange: (List<String>) -> Unit,
    availableHashtags: List<String>,
    modifier: Modifier = Modifier,
    label: String = "Tags",
    placeholder: String = "Search or create a tag",
    testTag: String = "hashtag_picker_field"
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    var showManageSheet by remember { mutableStateOf(false) }

    fun removeTag(tag: String) {
        val norm = HashtagUtils.normalize(tag)
        onHashtagsChange(selectedHashtags.filter { HashtagUtils.normalize(it) != norm })
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AppFormLabel(text = label, optional = true)

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            selectedHashtags.forEach { tag ->
                AppTagChip(
                    tag = tag,
                    onRemove = { removeTag(tag) },
                    testTag = "selected_hashtag_$tag"
                )
            }
            AppOptionalAction(
                label = "Add",
                onClick = { showManageSheet = true },
                modifier = Modifier.testTag(testTag)
            )
        }
    }

    if (showManageSheet) {
        AppTagPickerSheet(
            selectedTags = selectedHashtags,
            availableTags = availableHashtags,
            searchPlaceholder = placeholder,
            onDismiss = { showManageSheet = false },
            onApply = { updatedTags ->
                onHashtagsChange(updatedTags)
                showManageSheet = false
            }
        )
    }
}

/**
 * Reusable "Manage tags" Modal Bottom Sheet supporting search, multi-select, and
 * inline "+ Create \"...\"" draft tag creation without leaving orphaned tags on Cancel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTagPickerSheet(
    selectedTags: List<String>,
    availableTags: List<String>,
    onDismiss: () -> Unit,
    onApply: (List<String>) -> Unit,
    searchPlaceholder: String = "Search or create a tag"
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var searchQuery by remember { mutableStateOf("") }
    var draftSelected by remember(selectedTags) {
        mutableStateOf(selectedTags.map { HashtagUtils.normalize(it) }.filter { it.isNotBlank() }.distinct())
    }
    var draftCreated by remember { mutableStateOf<List<String>>(emptyList()) }

    val allKnownTags = remember(availableTags, draftSelected, draftCreated) {
        (availableTags.map { HashtagUtils.normalize(it) } + draftSelected + draftCreated)
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
    }

    val normalizedQuery = remember(searchQuery) { HashtagUtils.normalize(searchQuery) }
    val filteredTags = remember(allKnownTags, normalizedQuery) {
        if (normalizedQuery.isBlank()) {
            allKnownTags
        } else {
            allKnownTags.filter { it.contains(normalizedQuery, ignoreCase = true) }
        }
    }

    val hasExactMatch = remember(allKnownTags, normalizedQuery) {
        normalizedQuery.isNotBlank() && allKnownTags.any { it.equals(normalizedQuery, ignoreCase = true) }
    }
    val canCreate = normalizedQuery.isNotBlank() && !hasExactMatch

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = s.surface,
        contentColor = s.ink,
        tonalElevation = 0.dp,
        dragHandle = { AppControlSheetDragHandle() },
        modifier = Modifier.testTag("manage_tags_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Header: "Manage tags" + Close X
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Manage tags",
                    style = typo.sectionHeading.copy(fontSize = 18.sp, lineHeight = 24.sp),
                    color = s.ink,
                    modifier = Modifier.semantics { heading() }
                )
                Box(
                    modifier = Modifier
                        .size(AppThemeTokens.Control.TouchTarget)
                        .semantics { contentDescription = "Close" }
                        .clickable(role = Role.Button, onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = LucideIcons.X,
                        contentDescription = null,
                        tint = s.ink2,
                        modifier = Modifier.size(AppThemeTokens.IconSize.Toolbar)
                    )
                }
            }

            // Search or create input
            AppSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = searchPlaceholder,
                testTag = "manage_tags_search_input",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Inline "+ Create \"...\"" action when query has no exact match
            if (canCreate) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = AppThemeTokens.Control.TouchTarget)
                        .clickable(role = Role.Button) {
                            draftCreated = (draftCreated + normalizedQuery).distinctBy { it.lowercase() }
                            if (!draftSelected.any { it.equals(normalizedQuery, ignoreCase = true) }) {
                                draftSelected = draftSelected + normalizedQuery
                            }
                            searchQuery = ""
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("create_new_tag_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = LucideIcons.Plus,
                        contentDescription = null,
                        tint = s.primaryInk,
                        modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                    )
                    Text(
                        text = "Create \"$normalizedQuery\"",
                        style = typo.buttonLabel,
                        color = s.primaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                HorizontalDivider(
                    thickness = 1.dp,
                    color = s.border,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Selectable tag rows
            if (filteredTags.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "No matching tags",
                        style = typo.supportingText,
                        color = s.muted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    items(filteredTags, key = { it.lowercase() }) { tag ->
                        val isChecked = draftSelected.any { it.equals(tag, ignoreCase = true) }
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = AppThemeTokens.Control.TouchTarget)
                                    .toggleable(
                                        value = isChecked,
                                        role = Role.Checkbox,
                                        onValueChange = { checked ->
                                            draftSelected = if (checked) {
                                                (draftSelected + tag).distinctBy { it.lowercase() }
                                            } else {
                                                draftSelected.filterNot { it.equals(tag, ignoreCase = true) }
                                            }
                                        }
                                    )
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = LucideIcons.Tag,
                                    contentDescription = null,
                                    tint = s.primary,
                                    modifier = Modifier.size(AppThemeTokens.IconSize.Toolbar)
                                )
                                Text(
                                    text = tag,
                                    style = typo.body,
                                    color = s.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = null,
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = s.primary,
                                        checkmarkColor = s.onPrimary,
                                        uncheckedColor = s.borderStrong
                                    )
                                )
                            }
                            HorizontalDivider(thickness = 1.dp, color = s.border)
                        }
                    }
                }
            }

            // Pinned "Apply tags" button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = { onApply(draftSelected) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = s.primary,
                        contentColor = s.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("apply_tags_button")
                ) {
                    Text(
                        text = "Apply tags",
                        style = typo.buttonLabel
                    )
                }
            }
        }
    }
}

/**
 * Compact, reusable Tag Filter control + searchable multi-select bottom sheet.
 * - Default state: [ <TagIcon> Tags v ] (36dp visual / 48dp touch, 10dp radius)
 * - Applied state: [ <TagIcon> Tags · N v ] (blue tonal) + "Clear tags" action
 * - Independent of tag creation; draft selection commits only on Apply.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTagFilter(
    availableTags: List<String>,
    selectedTags: Set<String>,
    onApplyTags: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "app_tag_filter_button"
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    var showSheet by remember { mutableStateOf(false) }

    val activeNormalized = remember(availableTags, selectedTags) {
        val valid = availableTags.map { HashtagUtils.normalize(it) }.toSet()
        selectedTags.map { HashtagUtils.normalize(it) }.filter { it in valid }.toSet()
    }
    val hasSelection = activeNormalized.isNotEmpty()

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CompactInteractiveTarget(
            onClick = { showSheet = true },
            role = Role.Button,
            modifier = Modifier.testTag(testTag)
        ) {
            Surface(
                shape = AppThemeTokens.Shape.Pill,
                color = if (hasSelection) s.primarySoft else s.surface,
                border = BorderStroke(
                    width = if (hasSelection) 1.5.dp else 1.dp,
                    color = if (hasSelection) s.primary else s.border
                ),
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 36.dp)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = LucideIcons.Tag,
                        contentDescription = null,
                        tint = if (hasSelection) s.primaryInk else s.ink2,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (hasSelection) "Tags · ${activeNormalized.size}" else "Tags",
                        style = typo.supportingText.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = if (hasSelection) s.primaryInk else s.ink,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (hasSelection) s.primaryInk else s.muted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (hasSelection) {
            CompactInteractiveTarget(
                onClick = { onApplyTags(emptySet()) },
                role = Role.Button,
                modifier = Modifier.testTag("clear_tag_filter_button")
            ) {
                Text(
                    text = "Clear tags",
                    style = typo.supportingText.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = s.primary
                )
            }
        }
    }

    if (showSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var searchQuery by remember { mutableStateOf("") }
        var draftSelection by remember(activeNormalized) { mutableStateOf(activeNormalized) }

        val normalizedTags = remember(availableTags) {
            availableTags
                .map { HashtagUtils.normalize(it) }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
        }
        val filteredTags = remember(normalizedTags, searchQuery) {
            val q = searchQuery.trim().lowercase()
            if (q.isBlank()) normalizedTags else normalizedTags.filter { it.contains(q) }
        }

        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            containerColor = s.surface,
            contentColor = s.ink,
            tonalElevation = 0.dp,
            dragHandle = { AppControlSheetDragHandle() },
            modifier = Modifier.testTag("app_tag_filter_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .keyboardAwareFooterInsets()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Filter by tags",
                    style = typo.sectionHeading.copy(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = s.ink,
                    modifier = Modifier
                        .padding(top = 4.dp, bottom = 12.dp)
                        .semantics { heading() }
                )

                AppSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search tags...",
                    testTag = "tag_filter_search_input",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (filteredTags.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (normalizedTags.isEmpty()) "No tags available" else "No matching tags",
                            style = typo.supportingText,
                            color = s.muted
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                    ) {
                        items(filteredTags, key = { it }) { tag ->
                            val isChecked = tag in draftSelection
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .toggleable(
                                            value = isChecked,
                                            role = Role.Checkbox,
                                            onValueChange = { checked ->
                                                draftSelection = if (checked) draftSelection + tag else draftSelection - tag
                                            }
                                        )
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = null,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = s.primary,
                                            uncheckedColor = s.borderStrong,
                                            checkmarkColor = s.onPrimary
                                        )
                                    )
                                    Text(
                                        text = tag,
                                        style = typo.body.copy(
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.Normal
                                        ),
                                        color = s.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                HorizontalDivider(thickness = 1.dp, color = s.divider)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { draftSelection = emptySet() },
                        enabled = draftSelection.isNotEmpty(),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tag_filter_clear_button")
                    ) {
                        Text(
                            text = "Clear",
                            style = typo.buttonLabel.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                            color = if (draftSelection.isNotEmpty()) s.primary else s.muted
                        )
                    }
                    Button(
                        onClick = {
                            onApplyTags(draftSelection)
                            showSheet = false
                        },
                        shape = AppThemeTokens.Shape.Control,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = s.primary,
                            contentColor = s.onPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tag_filter_apply_button")
                    ) {
                        Text(
                            text = "Apply",
                            style = typo.buttonLabel.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Filter Strip of Hashtags with interactive multi-filter toggling.
 */
@Composable
fun HashtagFilterStrip(
    availableTags: List<String>,
    selectedTag: String?,
    onSelectTag: (String?) -> Unit,
    modifier: Modifier = Modifier,
    countsMap: Map<String, Int> = emptyMap()
) {
    if (availableTags.isEmpty()) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = selectedTag == null,
            label = { Text("All tags") },
            onClick = { onSelectTag(null) }
        )

        availableTags.forEach { tag ->
            val isSelected = selectedTag != null && HashtagUtils.normalize(selectedTag) == HashtagUtils.normalize(tag)
            HashtagChip(
                tag = tag,
                isSelected = isSelected,
                count = countsMap[HashtagUtils.normalize(tag)],
                onClick = {
                    if (isSelected) onSelectTag(null) else onSelectTag(tag)
                },
                testTag = "hashtag_filter_chip_$tag"
            )
        }
    }
}
