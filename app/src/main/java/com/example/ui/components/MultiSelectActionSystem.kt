package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Area
import com.example.ui.theme.LocalExtendedColors

data class MultiSelectState(
    val isActive: Boolean = false,
    val entityType: String = "", // "tasks", "reminders", "goals", "habits", "schedule", "areas", "journal"
    val selectedIds: Set<String> = emptySet()
) {
    val count: Int get() = selectedIds.size
    fun isSelected(id: String): Boolean = selectedIds.contains(id)
}

/**
 * Visual Selection Indicator Badge on cards in multi-select mode.
 */
@Composable
fun AppCardSelectionBadge(
    isSelected: Boolean,
    inSelectionMode: Boolean,
    modifier: Modifier = Modifier
) {
    if (!inSelectionMode) return

    val extended = LocalExtendedColors.current
    Box(
        modifier = modifier
            .size(24.dp)
            .semantics { selected = isSelected }
            .clip(CircleShape)
            .background(
                if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )
            .border(
                width = if (isSelected) 2.dp else 1.5.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else extended.muted.copy(alpha = 0.6f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Contextual Multi-Select Bottom Action Bar.
 * Replaces the main app bottom navigation bar while multi-select mode is active.
 * Respects system navigation/gesture insets smoothly.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContextualMultiSelectActionBar(
    state: MultiSelectState,
    areas: List<Area>,
    allDisplayedIds: List<String>,
    onClear: () -> Unit,
    onSelectAllToggle: () -> Unit,
    onDeleteRequest: () -> Unit,
    // Task actions
    onBulkToggleTasks: ((Boolean) -> Unit)? = null,
    onBulkChangeTaskPriority: ((String) -> Unit)? = null,
    onBulkChangeTaskArea: ((String) -> Unit)? = null,
    // Reminder actions
    onBulkCompleteReminders: (() -> Unit)? = null,
    onBulkSnoozeReminders: ((Int) -> Unit)? = null,
    onBulkToggleReminders: ((Boolean) -> Unit)? = null,
    // Goal actions
    onBulkChangeGoalStatus: ((String) -> Unit)? = null,
    onBulkChangeGoalArea: ((String) -> Unit)? = null,
    // Habit actions
    onBulkToggleHabitsToday: (() -> Unit)? = null,
    onBulkChangeHabitArea: ((String) -> Unit)? = null,
    // Schedule actions
    onBulkChangeEventArea: ((String) -> Unit)? = null,
    // Area actions
    onBulkToggleAreasActive: ((Boolean) -> Unit)? = null,
    // Tag / Hashtag actions
    onBulkChangeTagColor: ((Set<String>, Long) -> Unit)? = null,
    onBulkExportTags: ((Set<String>) -> Unit)? = null,
    onBulkRenameTag: ((String, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val isAllSelected = allDisplayedIds.isNotEmpty() && state.selectedIds.containsAll(allDisplayedIds)

    var showPriorityMenu by remember { mutableStateOf(false) }
    var showAreaMenu by remember { mutableStateOf(false) }
    var showSnoozeMenu by remember { mutableStateOf(false) }
    var showGoalStatusMenu by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    if (showDeleteConfirmDialog) {
        val isHashtags = state.entityType in listOf("hashtags", "tags")
        val countText = if (isHashtags) {
            "${state.count} tag${if (state.count > 1) "s" else ""}"
        } else {
            "${state.count} item${if (state.count > 1) "s" else ""}"
        }
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = {
                Text(
                    text = "Delete $countText?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = if (isHashtags) {
                        "Items with these tags will be kept."
                    } else {
                        "This cannot be undone."
                    },
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteRequest()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Delete", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteConfirmDialog = false },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cancel", fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Subtle top divider line
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    thickness = 1.dp
                )

                // Contextual Bulk Actions Bar (Equally spaced from left to right like bottom nav)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                val hasSelection = state.count > 0

                @Composable
                fun ActionItem(content: @Composable () -> Unit) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        content()
                    }
                }

                when (state.entityType) {
                    "tasks" -> {
                        ActionItem {
                            BulkActionButton(
                                text = "Done",
                                icon = Icons.Default.CheckCircle,
                                enabled = hasSelection,
                                onClick = { onBulkToggleTasks?.invoke(true) }
                            )
                        }
                        ActionItem {
                            BulkActionButton(
                                text = "Open",
                                icon = Icons.Default.RadioButtonUnchecked,
                                enabled = hasSelection,
                                onClick = { onBulkToggleTasks?.invoke(false) }
                            )
                        }
                        ActionItem {
                            Box {
                                BulkActionButton(
                                    text = "Priority",
                                    icon = Icons.Default.Flag,
                                    enabled = hasSelection,
                                    onClick = { showPriorityMenu = true }
                                )
                                DropdownMenu(
                                    expanded = showPriorityMenu,
                                    onDismissRequest = { showPriorityMenu = false }
                                ) {
                                    listOf("Critical", "High", "Medium", "Low").forEach { p ->
                                        DropdownMenuItem(
                                            text = { Text(p, fontWeight = FontWeight.SemiBold) },
                                            onClick = {
                                                showPriorityMenu = false
                                                onBulkChangeTaskPriority?.invoke(p)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        if (areas.isNotEmpty()) {
                            ActionItem {
                                Box {
                                    BulkActionButton(
                                        text = "Area",
                                        icon = Icons.Default.Folder,
                                        enabled = hasSelection,
                                        onClick = { showAreaMenu = true }
                                    )
                                    DropdownMenu(
                                        expanded = showAreaMenu,
                                        onDismissRequest = { showAreaMenu = false }
                                    ) {
                                        areas.forEach { area ->
                                            DropdownMenuItem(
                                                text = { Text(area.name) },
                                                onClick = {
                                                    showAreaMenu = false
                                                    onBulkChangeTaskArea?.invoke(area.id)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "reminders" -> {
                        ActionItem {
                            BulkActionButton(
                                text = "Done",
                                icon = Icons.Default.CheckCircle,
                                enabled = hasSelection,
                                onClick = { onBulkCompleteReminders?.invoke() }
                            )
                        }
                        ActionItem {
                            Box {
                                BulkActionButton(
                                    text = "Snooze",
                                    icon = Icons.Default.Snooze,
                                    enabled = hasSelection,
                                    onClick = { showSnoozeMenu = true }
                                )
                                DropdownMenu(
                                    expanded = showSnoozeMenu,
                                    onDismissRequest = { showSnoozeMenu = false }
                                ) {
                                    listOf(5 to "5 min", 15 to "15 min", 60 to "1 hour", 1440 to "1 day").forEach { (mins, label) ->
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = {
                                                showSnoozeMenu = false
                                                onBulkSnoozeReminders?.invoke(mins)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        ActionItem {
                            BulkActionButton(
                                text = "Resume",
                                icon = Icons.Default.PlayArrow,
                                enabled = hasSelection,
                                onClick = { onBulkToggleReminders?.invoke(true) }
                            )
                        }
                        ActionItem {
                            BulkActionButton(
                                text = "Pause",
                                icon = Icons.Default.Pause,
                                enabled = hasSelection,
                                onClick = { onBulkToggleReminders?.invoke(false) }
                            )
                        }
                    }

                    "goals" -> {
                        ActionItem {
                            BulkActionButton(
                                text = "Complete",
                                icon = Icons.Default.CheckCircle,
                                enabled = hasSelection,
                                onClick = { onBulkChangeGoalStatus?.invoke("completed") }
                            )
                        }
                        ActionItem {
                            Box {
                                BulkActionButton(
                                    text = "Status",
                                    icon = Icons.Default.TrackChanges,
                                    enabled = hasSelection,
                                    onClick = { showGoalStatusMenu = true }
                                )
                                DropdownMenu(
                                    expanded = showGoalStatusMenu,
                                    onDismissRequest = { showGoalStatusMenu = false }
                                ) {
                                    listOf("in-progress" to "In Progress", "completed" to "Completed", "on-hold" to "On Hold", "archived" to "Archived").forEach { (status, label) ->
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = {
                                                showGoalStatusMenu = false
                                                onBulkChangeGoalStatus?.invoke(status)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        if (areas.isNotEmpty()) {
                            ActionItem {
                                Box {
                                    BulkActionButton(
                                        text = "Area",
                                        icon = Icons.Default.Folder,
                                        enabled = hasSelection,
                                        onClick = { showAreaMenu = true }
                                    )
                                    DropdownMenu(
                                        expanded = showAreaMenu,
                                        onDismissRequest = { showAreaMenu = false }
                                    ) {
                                        areas.forEach { area ->
                                            DropdownMenuItem(
                                                text = { Text(area.name) },
                                                onClick = {
                                                    showAreaMenu = false
                                                    onBulkChangeGoalArea?.invoke(area.id)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "habits" -> {
                        ActionItem {
                            BulkActionButton(
                                text = "Log Today",
                                icon = Icons.Default.CheckCircle,
                                enabled = hasSelection,
                                onClick = { onBulkToggleHabitsToday?.invoke() }
                            )
                        }
                        if (areas.isNotEmpty()) {
                            ActionItem {
                                Box {
                                    BulkActionButton(
                                        text = "Area",
                                        icon = Icons.Default.Folder,
                                        enabled = hasSelection,
                                        onClick = { showAreaMenu = true }
                                    )
                                    DropdownMenu(
                                        expanded = showAreaMenu,
                                        onDismissRequest = { showAreaMenu = false }
                                    ) {
                                        areas.forEach { area ->
                                            DropdownMenuItem(
                                                text = { Text(area.name) },
                                                onClick = {
                                                    showAreaMenu = false
                                                    onBulkChangeHabitArea?.invoke(area.id)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "schedule", "activities" -> {
                        if (areas.isNotEmpty()) {
                            ActionItem {
                                Box {
                                    BulkActionButton(
                                        text = "Area",
                                        icon = Icons.Default.Folder,
                                        enabled = hasSelection,
                                        onClick = { showAreaMenu = true }
                                    )
                                    DropdownMenu(
                                        expanded = showAreaMenu,
                                        onDismissRequest = { showAreaMenu = false }
                                    ) {
                                        areas.forEach { area ->
                                            DropdownMenuItem(
                                                text = { Text(area.name) },
                                                onClick = {
                                                    showAreaMenu = false
                                                    onBulkChangeEventArea?.invoke(area.id)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "areas" -> {
                        ActionItem {
                            BulkActionButton(
                                text = "Enable",
                                icon = Icons.Default.Check,
                                enabled = hasSelection,
                                onClick = { onBulkToggleAreasActive?.invoke(true) }
                            )
                        }
                        ActionItem {
                            BulkActionButton(
                                text = "Disable",
                                icon = Icons.Default.Close,
                                enabled = hasSelection,
                                onClick = { onBulkToggleAreasActive?.invoke(false) }
                            )
                        }
                    }

                    "hashtags", "tags" -> {
                        var showTagColorDialog by remember { mutableStateOf(false) }
                        var showRenameDialog by remember { mutableStateOf(false) }
                        val canRename = state.selectedIds.size == 1
                        val selectedTagToRename = if (canRename) state.selectedIds.first() else ""
                        var renameInput by remember(selectedTagToRename, showRenameDialog) {
                            mutableStateOf(
                                androidx.compose.ui.text.input.TextFieldValue(
                                    text = selectedTagToRename,
                                    selection = androidx.compose.ui.text.TextRange(selectedTagToRename.length)
                                )
                            )
                        }

                        if (showRenameDialog && canRename) {
                            val focusRequester = remember { FocusRequester() }
                            val keyboardController = LocalSoftwareKeyboardController.current
                            LaunchedEffect(Unit) {
                                delay(100)
                                focusRequester.requestFocus()
                                keyboardController?.show()
                            }
                            AlertDialog(
                                onDismissRequest = { showRenameDialog = false },
                                title = { Text("Rename tag") },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Changes #$selectedTagToRename on all items.")
                                        OutlinedTextField(
                                            value = renameInput,
                                            onValueChange = { renameInput = it },
                                            label = { Text("Name") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .focusRequester(focusRequester)
                                                .testTag("rename_tag_input")
                                        )
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            val trimmed = renameInput.text.trim()
                                            if (trimmed.isNotBlank()) {
                                                onBulkRenameTag?.invoke(selectedTagToRename, trimmed)
                                                showRenameDialog = false
                                            }
                                        },
                                        enabled = renameInput.text.trim().isNotBlank() && renameInput.text.trim() != selectedTagToRename
                                    ) {
                                        Text("Rename")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showRenameDialog = false }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }

                        if (showTagColorDialog) {
                            val colorPalette = listOf(
                                0xFF2196F3 to "Blue",
                                0xFF4CAF50 to "Green",
                                0xFF9C27B0 to "Purple",
                                0xFFFF9800 to "Orange",
                                0xFFE91E63 to "Pink",
                                0xFF009688 to "Teal",
                                0xFFFFC107 to "Amber",
                                0xFF3F51B5 to "Indigo"
                            )
                            AlertDialog(
                                onDismissRequest = { showTagColorDialog = false },
                                title = { Text("Tag color") },
                                text = {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        colorPalette.forEach { (colorVal, name) ->
                                            OutlinedButton(onClick = {
                                                onBulkChangeTagColor?.invoke(state.selectedIds, colorVal)
                                                showTagColorDialog = false
                                            }, contentPadding = PaddingValues(horizontal = 12.dp)) {
                                                Box(Modifier.size(16.dp).clip(CircleShape).background(Color(colorVal)))
                                                Spacer(Modifier.width(6.dp))
                                                Text(name)
                                            }
                                        }
                                    }
                                },
                                confirmButton = {},
                                dismissButton = {
                                    TextButton(onClick = { showTagColorDialog = false }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }

                        if (state.selectedIds.size <= 1) {
                            ActionItem {
                                BulkActionButton(
                                    text = "Rename",
                                    icon = Icons.Default.Edit,
                                    enabled = canRename,
                                    onClick = {
                                        if (canRename) {
                                            renameInput = androidx.compose.ui.text.input.TextFieldValue(
                                                text = selectedTagToRename,
                                                selection = androidx.compose.ui.text.TextRange(selectedTagToRename.length)
                                            )
                                            showRenameDialog = true
                                        }
                                    },
                                    modifier = Modifier.testTag("bulk_rename_tag_button")
                                )
                            }
                        }
                        ActionItem {
                            BulkActionButton(
                                text = "Color",
                                icon = Icons.Default.Palette,
                                enabled = hasSelection,
                                onClick = { showTagColorDialog = true }
                            )
                        }
                        ActionItem {
                            BulkActionButton(
                                text = "Export",
                                icon = Icons.Default.Share,
                                enabled = hasSelection,
                                onClick = { onBulkExportTags?.invoke(state.selectedIds) }
                            )
                        }
                    }
                }

                // Destructive Delete Action (Available across all entities) with Icon on top, label at bottom
                ActionItem {
                    BulkActionButton(
                        text = "Delete",
                        icon = Icons.Default.Delete,
                        enabled = hasSelection,
                        isDestructive = true,
                        onClick = { showDeleteConfirmDialog = true },
                        modifier = Modifier.testTag("bulk_delete_button")
                    )
                }
            }
        }
    }
}
}

@Composable
fun BulkActionButton(
    text: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false
) {
    val extended = LocalExtendedColors.current
    val contentColor = if (enabled) {
        if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    } else {
        extended.muted.copy(alpha = 0.5f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            maxLines = 2,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Destructive Confirmation Dialog for Bulk Delete Operations.
 */
@Composable
fun BulkDeleteConfirmationDialog(
    count: Int,
    entityName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Delete $count $entityName?",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Text(
                text = "This cannot be undone.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_bulk_delete_button")
            ) {
                Text("Delete", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("cancel_bulk_delete_button")
            ) {
                Text("Cancel")
            }
        }
    )
}
