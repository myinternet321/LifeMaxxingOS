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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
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
 * Universal Hashtag Picker & Input Field for creation and edit forms.
 * - Exact placeholder: "Add tag"
 * - Compact "+" button at END/right side (disabled when input is empty/whitespace only)
 * - Retains input focus & keeps soft keyboard open
 * - Filters existing hashtags in a non-focusable dropdown menu without "Create New" item
 * - Prevents duplicates & normalizes tags
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HashtagPickerField(
    selectedHashtags: List<String>,
    onHashtagsChange: (List<String>) -> Unit,
    availableHashtags: List<String>,
    modifier: Modifier = Modifier,
    label: String = "Tags",
    placeholder: String = "Add tag",
    testTag: String = "hashtag_picker_field"
) {
    val extended = LocalExtendedColors.current
    var inputText by remember { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }
    var isDropdownOpen by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val normalizedInput = HashtagUtils.normalize(inputText)
    val isAddEnabled = inputText.trim().isNotEmpty()

    // Filter available tags matching current input that are NOT already selected
    val matchingExisting = remember(inputText, availableHashtags, selectedHashtags) {
        val normSelected = selectedHashtags.map { HashtagUtils.normalize(it) }.toSet()
        val distinctAvailable = availableHashtags.map { HashtagUtils.normalize(it) }.distinct()
        if (normalizedInput.isBlank()) {
            distinctAvailable.filter { !normSelected.contains(it) }
        } else {
            distinctAvailable.filter {
                it.contains(normalizedInput, ignoreCase = true) && !normSelected.contains(it)
            }
        }
    }

    val showDropdown = isFocused && isDropdownOpen && matchingExisting.isNotEmpty()

    fun addCurrentTag(rawTag: String) {
        val norm = HashtagUtils.normalize(rawTag)
        if (norm.isNotBlank() && !selectedHashtags.any { HashtagUtils.normalize(it) == norm }) {
            onHashtagsChange(selectedHashtags + norm)
        }
        inputText = ""
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    fun removeTag(tag: String) {
        val norm = HashtagUtils.normalize(tag)
        onHashtagsChange(selectedHashtags.filter { HashtagUtils.normalize(it) != norm })
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Label Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            if (selectedHashtags.isNotEmpty()) {
                Text(
                    text = "${selectedHashtags.size} selected",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = extended.muted,
                        fontSize = 11.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Selected Hashtag Chips Flow
        if (selectedHashtags.isNotEmpty()) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                selectedHashtags.forEach { tag ->
                    HashtagChip(
                        tag = tag,
                        isSelected = true,
                        onRemove = { removeTag(tag) },
                        testTag = "selected_hashtag_$tag"
                    )
                }
            }
        }

        // Input Box Container
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = if (isFocused) MaterialTheme.colorScheme.primary else extended.line,
                        shape = MaterialTheme.shapes.medium
                    )
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Tag,
                    contentDescription = null,
                    tint = if (isFocused || inputText.isNotBlank()) MaterialTheme.colorScheme.primary else extended.muted,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = extended.muted,
                                fontSize = 13.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    BasicTextField(
                        value = inputText,
                        onValueChange = {
                            inputText = it
                            isDropdownOpen = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = placeholder }
                            .focusRequester(focusRequester)
                            .onFocusChanged {
                                isFocused = it.isFocused
                                isDropdownOpen = it.isFocused
                            }
                            .testTag(testTag),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (isAddEnabled) {
                                    addCurrentTag(inputText)
                                }
                            }
                        )
                    )
                }

                // Compact '+' button on the right side
                IconButton(
                    onClick = {
                        if (isAddEnabled) {
                            addCurrentTag(inputText)
                        }
                    },
                    enabled = isAddEnabled,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add tag",
                        tint = if (isAddEnabled) MaterialTheme.colorScheme.primary else extended.muted.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Dropdown Menu for existing tags only
            // PopupProperties(focusable = false, dismissOnClickOutside = true) closes on outside click while keeping IME open
            DropdownMenu(
                expanded = showDropdown,
                onDismissRequest = { isDropdownOpen = false },
                properties = PopupProperties(
                    focusable = false,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                ),
                modifier = Modifier
                    .widthIn(min = 200.dp, max = 300.dp)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                matchingExisting.take(6).forEach { tag ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = HashtagUtils.formatDisplay(tag),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                )
                            }
                        },
                        onClick = {
                            addCurrentTag(tag)
                        }
                    )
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
