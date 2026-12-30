package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import com.example.ui.components.GlobalScreenTransitions
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.JournalEntry
import com.example.data.model.Reminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.ui.components.AppActiveFiltersSummary
import com.example.ui.components.AppActiveSortSummary
import com.example.ui.components.AppCardEditButton
import com.example.ui.components.AppDropdownFilterButton
import com.example.ui.components.AppFilterBar
import com.example.ui.components.AppFilterChipRow
import com.example.ui.components.AppFilterDrawer
import com.example.ui.components.AppTopBar
import com.example.ui.components.GlobalSortDrawer
import com.example.ui.components.GlobalSortEngine
import com.example.ui.components.GlobalSortState
import com.example.ui.components.SortDirection
import com.example.ui.components.SortFieldDefinition
import com.example.ui.theme.LocalExtendedColors
import com.example.util.HashtagAssociatedItems
import com.example.util.HashtagUsage
import com.example.util.HashtagUtils

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalView
import com.example.ui.components.AppCardSelectionBadge
import com.example.ui.components.MultiSelectState

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HashtagsScreen(
    tasks: List<Task>,
    goals: List<Goal>,
    habits: List<Habit>,
    events: List<ScheduleEvent>,
    reminders: List<Reminder>,
    journal: List<JournalEntry>,
    areas: List<Area>,
    multiSelectState: MultiSelectState = MultiSelectState(),
    onStartMultiSelect: (String, String) -> Unit = { _, _ -> },
    onToggleSelection: (String) -> Unit = {},
    onSelectAll: ((List<String>) -> Unit)? = null,
    onInvertSelection: ((List<String>) -> Unit)? = null,
    onClearMultiSelect: (() -> Unit)? = null,
    onDeleteSelectedTags: ((Set<String>) -> Unit)? = null,
    onBulkChangeTagColor: ((Set<String>, Long) -> Unit)? = null,
    onBulkExportTags: ((Set<String>) -> Unit)? = null,
    tagColors: Map<String, Long> = emptyMap(),
    datasetId: String = "default",
    customTags: Map<String, Long> = emptyMap(),
    onAddCustomTag: ((String) -> Unit)? = null,
    onToggleTask: (String, Boolean) -> Unit,
    onToggleHabit: (String) -> Unit,
    onEditTask: (Task) -> Unit,
    onEditGoal: (Goal) -> Unit,
    onEditHabit: (Habit) -> Unit,
    onEditEvent: (ScheduleEvent) -> Unit,
    onEditReminder: (Reminder) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val view = LocalView.current
    val inSelectionMode = multiSelectState.isActive && multiSelectState.entityType == "hashtags"
    val activeAreas = remember(areas) { areas.filter { it.active } }

    // Directory-level Search, Filter & Sort state
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var entityTypeFilter by rememberSaveable { mutableStateOf("all") }
    var areaFilter by rememberSaveable { mutableStateOf("all") }
    var usageFilter by rememberSaveable { mutableStateOf("all") }
    var showFilterDrawer by rememberSaveable { mutableStateOf(false) }
    var isSortExpanded by rememberSaveable { mutableStateOf(false) }
    var sortState by remember { mutableStateOf(GlobalSortState()) }

    // Drilldown state
    var selectedTagForDetail by rememberSaveable { mutableStateOf<String?>(null) }
    var detailSearchQuery by rememberSaveable { mutableStateOf("") }
    var detailTypeFilter by rememberSaveable { mutableStateOf("all") }
    var detailAreaFilter by rememberSaveable { mutableStateOf("all") }
    var detailStatusFilter by rememberSaveable { mutableStateOf("all") }
    var showDetailFilterDrawer by rememberSaveable { mutableStateOf(false) }
    var isDetailSortExpanded by rememberSaveable { mutableStateOf(false) }
    var detailSortState by remember { mutableStateOf(GlobalSortState()) }

    // Intercept back action when looking at a specific tag's drilldown or multi-select
    BackHandler {
        if (inSelectionMode) {
            onClearMultiSelect?.invoke()
        } else if (selectedTagForDetail != null) {
            selectedTagForDetail = null
        } else {
            onBack()
        }
    }

    var showAddTagDialog by remember { mutableStateOf(false) }
    var newTagInput by remember { mutableStateOf("") }

    val entityTypeOptions = remember {
        listOf(
            "all" to "All Types",
            "tasks" to "Tasks",
            "goals" to "Goals",
            "habits" to "Habits",
            "events" to "Schedule",
            "reminders" to "Reminders",
            "journal" to "Notes"
        )
    }

    val usageFilterOptions = remember {
        listOf(
            "all" to "All Counts",
            "high" to "3+ Items",
            "multiple" to "2+ Items",
            "single" to "1 Item"
        )
    }

    val areaOptions = remember(activeAreas) {
        listOf("all" to "All Areas") + activeAreas.map { it.id to it.name }
    }

    val sortOptions = remember { GlobalSortEngine.getHashtagSortOptions() }

    // Scoped entities when Area filter is active
    val scopedTasks = remember(tasks, areaFilter) {
        if (areaFilter == "all") tasks else tasks.filter { it.cat == areaFilter }
    }
    val scopedGoals = remember(goals, areaFilter) {
        if (areaFilter == "all") goals else goals.filter { it.cat == areaFilter }
    }
    val scopedHabits = remember(habits, areaFilter) {
        if (areaFilter == "all") habits else habits.filter { it.cat == areaFilter }
    }
    val scopedEvents = remember(events, areaFilter) {
        if (areaFilter == "all") events else events.filter { it.cat == areaFilter }
    }
    val scopedReminders = remember(reminders, areaFilter) {
        if (areaFilter == "all") reminders else reminders.filter { it.cat == areaFilter }
    }
    val scopedJournal = remember(journal, areaFilter) {
        if (areaFilter == "all") journal else emptyList()
    }

    val computedUsages = remember(scopedTasks, scopedGoals, scopedHabits, scopedEvents, scopedReminders, scopedJournal) {
        HashtagUtils.computeUsage(
            tasks = scopedTasks,
            goals = scopedGoals,
            habits = scopedHabits,
            events = scopedEvents,
            reminders = scopedReminders,
            journal = scopedJournal
        )
    }

    val usageList = remember(computedUsages, customTags) {
        val existingNormTags = computedUsages.map { it.tag }.toSet()
        val customUsages = customTags
            .filterKeys { it !in existingNormTags }
            .map { (normTag, timestamp) ->
                HashtagUsage(
                    tag = normTag,
                    totalCount = 0,
                    createdAt = timestamp
                )
            }
        computedUsages + customUsages
    }

    if (showAddTagDialog) {
        val normCandidate = HashtagUtils.normalize(newTagInput)
        val allTags = remember(usageList, customTags) {
            (usageList.map { it.tag } + customTags.keys).toSet()
        }
        val isDuplicate = allTags.contains(normCandidate)
        val isInputValid = newTagInput.isNotBlank() && normCandidate.isNotBlank() && !isDuplicate

        val focusRequester = remember { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current

        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(100)
            focusRequester.requestFocus()
            keyboardController?.show()
        }

        AlertDialog(
            onDismissRequest = {
                showAddTagDialog = false
                newTagInput = ""
            },
            title = { Text("Add New Tag", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter tag name (e.g. work, health, urgent):",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = newTagInput,
                        onValueChange = { newTagInput = it },
                        singleLine = true,
                        placeholder = { Text("tag name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("tag_input_field"),
                        isError = newTagInput.isNotBlank() && isDuplicate,
                        supportingText = if (newTagInput.isNotBlank() && isDuplicate) {
                            { Text("Tag already exists", color = MaterialTheme.colorScheme.error) }
                        } else null
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val norm = HashtagUtils.normalize(newTagInput)
                        if (norm.isNotBlank()) {
                            onAddCustomTag?.invoke(norm)
                        }
                        newTagInput = ""
                        showAddTagDialog = false
                    },
                    enabled = isInputValid,
                    modifier = Modifier.testTag("confirm_add_tag_button")
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddTagDialog = false
                        newTagInput = ""
                    },
                    modifier = Modifier.testTag("cancel_add_tag_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    val activeFilterCount = (if (entityTypeFilter != "all") 1 else 0) +
            (if (areaFilter != "all") 1 else 0) +
            (if (usageFilter != "all") 1 else 0)
    val isFilterActive = searchQuery.isNotBlank() || activeFilterCount > 0

    val activeFiltersSummary = remember(entityTypeFilter, areaFilter, usageFilter, areas) {
        val list = mutableListOf<String>()
        if (entityTypeFilter != "all") {
            list.add(entityTypeOptions.find { it.first == entityTypeFilter }?.second ?: entityTypeFilter)
        }
        if (areaFilter != "all") {
            list.add(areas.find { it.id == areaFilter }?.name ?: areaFilter)
        }
        if (usageFilter != "all") {
            list.add(usageFilterOptions.find { it.first == usageFilter }?.second ?: usageFilter)
        }
        list
    }

    val filteredUsageList = remember(usageList, searchQuery, entityTypeFilter, usageFilter) {
        val normQuery = HashtagUtils.normalize(searchQuery)
        usageList.filter { usage ->
            val matchesSearch = searchQuery.isBlank() ||
                    usage.tag.contains(normQuery, ignoreCase = true) ||
                    usage.displayTag.contains(searchQuery.trim(), ignoreCase = true)

            val matchesType = when (entityTypeFilter) {
                "tasks" -> usage.taskCount > 0
                "goals" -> usage.goalCount > 0
                "habits" -> usage.habitCount > 0
                "events" -> usage.eventCount > 0
                "reminders" -> usage.reminderCount > 0
                "journal" -> usage.journalCount > 0
                else -> true
            }

            val matchesUsage = when (usageFilter) {
                "high" -> usage.totalCount >= 3
                "multiple" -> usage.totalCount >= 2
                "single" -> usage.totalCount == 1
                else -> true
            }

            matchesSearch && matchesType && matchesUsage
        }
    }

    val sortedUsageList = remember(filteredUsageList, sortState, sortOptions) {
        GlobalSortEngine.applySort(
            items = filteredUsageList,
            sortState = sortState,
            options = sortOptions,
            getCreatedTime = { it.createdAt },
            getId = { it.tag }
        )
    }

    val associatedItems: HashtagAssociatedItems? = remember(
        selectedTagForDetail,
        tasks,
        goals,
        habits,
        events,
        reminders,
        journal
    ) {
        selectedTagForDetail?.let { tag ->
            HashtagUtils.getAssociatedItems(tag, tasks, goals, habits, events, reminders, journal)
        }
    }

    val displayedTagIds = remember(sortedUsageList) { sortedUsageList.map { it.tag } }
    val isAllSelected = displayedTagIds.isNotEmpty() && multiSelectState.selectedIds.containsAll(displayedTagIds)

    Column(
        modifier = modifier.screenCanvas()
    ) {
        // Sticky Header pinned at the very top of the screen
        AppTopBar(
            title = if (selectedTagForDetail == null) "Tags" else HashtagUtils.formatDisplay(selectedTagForDetail!!),
            subtitle = null,
            onBack = if (selectedTagForDetail == null) onBack else ({ selectedTagForDetail = null }),
            multiSelectState = if (selectedTagForDetail == null) multiSelectState else null,
            allDisplayedIds = displayedTagIds,
            onSelectAllToggle = {
                if (isAllSelected) {
                    onClearMultiSelect?.invoke()
                } else {
                    onSelectAll?.invoke(displayedTagIds)
                }
            },
            onClearMultiSelect = onClearMultiSelect,
            actions = {
                if (selectedTagForDetail == null && multiSelectState.isActive != true) {
                    IconButton(
                        onClick = { showAddTagDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("add_tag_header_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Tag",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        )

        AnimatedContent(
            targetState = selectedTagForDetail,
            transitionSpec = {
                GlobalScreenTransitions.subScreenTransitionSpec(isForward = targetState != null)
            },
            label = "HashtagScreenTransition",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { detailTagState ->
            if (detailTagState == null) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
            // Unified Search, Filter & Sort Bar
            AppFilterBar(
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                isFilterDrawerOpen = showFilterDrawer,
                onToggleFilterDrawer = { showFilterDrawer = !showFilterDrawer },
                activeFilterCount = activeFilterCount,
                searchPlaceholder = "Search tags...",
                searchTestTag = "hashtag_directory_search",
                toggleTestTag = "filter_toggle_button",
                isSortExpanded = isSortExpanded,
                onToggleSort = { isSortExpanded = !isSortExpanded },
                isSortActive = !sortState.isDefault()
            )

            val activeFilterChips = buildList {
                if (entityTypeFilter != "all") {
                    val label = entityTypeOptions.find { it.first == entityTypeFilter }?.second ?: entityTypeFilter
                    add(com.example.ui.components.ActiveFilterChip(label) { entityTypeFilter = "all" })
                }
                if (areaFilter != "all") {
                    add(com.example.ui.components.ActiveFilterChip(areas.find { it.id == areaFilter }?.name ?: areaFilter) {
                        areaFilter = "all"
                    })
                }
                if (usageFilter != "all") {
                    add(com.example.ui.components.ActiveFilterChip("Usage: ${usageFilter.replaceFirstChar { it.uppercase() }}") {
                        usageFilter = "all"
                    })
                }
            }
            AppActiveFiltersSummary(
                chips = activeFilterChips,
                onClearAll = {
                    entityTypeFilter = "all"
                    areaFilter = "all"
                    usageFilter = "all"
                    searchQuery = ""
                }
            )

            var draftEntityTypeFilter by remember(showFilterDrawer, entityTypeFilter) { mutableStateOf(entityTypeFilter) }
            var draftAreaFilter by remember(showFilterDrawer, areaFilter) { mutableStateOf(areaFilter) }
            var draftUsageFilter by remember(showFilterDrawer, usageFilter) { mutableStateOf(usageFilter) }
            val hasDraftTagFilters = draftEntityTypeFilter != "all" || draftAreaFilter != "all" || draftUsageFilter != "all"

            AppFilterDrawer(
                visible = showFilterDrawer,
                hasActiveFilters = hasDraftTagFilters,
                onDismiss = { showFilterDrawer = false },
                onResetAll = {
                    draftEntityTypeFilter = "all"
                    draftAreaFilter = "all"
                    draftUsageFilter = "all"
                },
                onApply = {
                    entityTypeFilter = draftEntityTypeFilter
                    areaFilter = draftAreaFilter
                    usageFilter = draftUsageFilter
                },
                detailedFiltersContent = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppDropdownFilterButton(
                            label = "Area",
                            selectedValue = draftAreaFilter,
                            options = areaOptions,
                            onOptionSelected = { draftAreaFilter = it },
                            isHighlighted = draftAreaFilter != "all",
                            modifier = Modifier.weight(1f)
                        )

                        AppDropdownFilterButton(
                            label = "Usage",
                            selectedValue = draftUsageFilter,
                            options = usageFilterOptions,
                            onOptionSelected = { draftUsageFilter = it },
                            isHighlighted = draftUsageFilter != "all",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    AppDropdownFilterButton(
                        label = "Type",
                        selectedValue = draftEntityTypeFilter,
                        options = entityTypeOptions,
                        onOptionSelected = { draftEntityTypeFilter = it },
                        isHighlighted = draftEntityTypeFilter != "all",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            )

            GlobalSortDrawer(
                visible = isSortExpanded,
                sortState = sortState,
                options = sortOptions,
                onSortStateChange = { sortState = it },
                onClose = { isSortExpanded = false },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            AppActiveSortSummary(
                sortState = sortState,
                options = sortOptions,
                onResetSort = { sortState = GlobalSortState() }
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (sortedUsageList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tag,
                                    contentDescription = null,
                                    tint = extended.muted,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (isFilterActive) "No tags match your filters" else "No tags yet",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isFilterActive)
                                    "Try adjusting your search or resetting active filters."
                                else
                                    "Add custom tags (e.g. #deepwork, #q3, #finance) to your Tasks, Goals, Habits, Reminders, and Reflections to cross-filter across all life pillars.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = extended.muted,
                                    lineHeight = 18.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { showAddTagDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.testTag("create_tag_empty_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Tag", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(sortedUsageList, key = { it.tag }) { usage ->
                            val isSelected = multiSelectState.isSelected(usage.tag)
                            val colorVal = tagColors[usage.tag] ?: tagColors[com.example.util.HashtagUtils.normalize(usage.tag)]
                            val tagColor = colorVal?.let { Color(it) }
                            HashtagUsageCard(
                                usage = usage,
                                isSelected = isSelected,
                                inSelectionMode = inSelectionMode,
                                tagColor = tagColor,
                                onClick = {
                                    if (inSelectionMode) {
                                        onToggleSelection(usage.tag)
                                    } else {
                                        selectedTagForDetail = usage.tag
                                    }
                                },
                                onLongClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    if (!inSelectionMode) {
                                        onStartMultiSelect("hashtags", usage.tag)
                                    } else {
                                        onToggleSelection(usage.tag)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Tag Drilldown Detail View
            val detailTag = detailTagState

            val detailSortOptions = remember {
                listOf(
                    SortFieldDefinition<String>(
                        id = GlobalSortState.DEFAULT_SORT_FIELD_ID,
                        label = "Default Order",
                        defaultDirection = SortDirection.DESCENDING,
                        ascLabel = "Reverse",
                        descLabel = "Standard",
                        comparator = compareBy { it }
                    ),
                    SortFieldDefinition<String>(
                        id = "title",
                        label = "Title / Name",
                        defaultDirection = SortDirection.ASCENDING,
                        ascLabel = "A → Z",
                        descLabel = "Z → A",
                        comparator = compareBy { it.lowercase() }
                    )
                )
            }

            val detailStatusOptions = remember {
                listOf(
                    "all" to "All Statuses",
                    "pending" to "Active / Pending",
                    "completed" to "Completed"
                )
            }

            val detailActiveFilterCount = (if (detailTypeFilter != "all") 1 else 0) +
                    (if (detailAreaFilter != "all") 1 else 0) +
                    (if (detailStatusFilter != "all") 1 else 0)
            val isDetailFilterActive = detailSearchQuery.isNotBlank() || detailActiveFilterCount > 0

            val detailFiltersSummary = remember(detailTypeFilter, detailAreaFilter, detailStatusFilter, areas) {
                val list = mutableListOf<String>()
                if (detailTypeFilter != "all") {
                    list.add(entityTypeOptions.find { it.first == detailTypeFilter }?.second ?: detailTypeFilter)
                }
                if (detailAreaFilter != "all") {
                    list.add(areas.find { it.id == detailAreaFilter }?.name ?: detailAreaFilter)
                }
                if (detailStatusFilter != "all") {
                    list.add(detailStatusOptions.find { it.first == detailStatusFilter }?.second ?: detailStatusFilter)
                }
                list
            }

            val filteredTasks = remember(associatedItems, detailSearchQuery, detailTypeFilter, detailAreaFilter, detailStatusFilter, detailSortState) {
                if (detailTypeFilter != "all" && detailTypeFilter != "tasks") emptyList()
                else {
                    val base = (associatedItems?.tasks ?: emptyList()).filter { t ->
                        val matchesSearch = detailSearchQuery.isBlank() ||
                                t.title.contains(detailSearchQuery, ignoreCase = true) ||
                                t.notes.contains(detailSearchQuery, ignoreCase = true)
                        val matchesArea = detailAreaFilter == "all" || t.cat == detailAreaFilter
                        val matchesStatus = when (detailStatusFilter) {
                            "pending" -> !t.done
                            "completed" -> t.done
                            else -> true
                        }
                        matchesSearch && matchesArea && matchesStatus
                    }
                    if (detailSortState.fieldId == "title") {
                        if (detailSortState.direction == SortDirection.ASCENDING) base.sortedBy { it.title.lowercase() }
                        else base.sortedByDescending { it.title.lowercase() }
                    } else base
                }
            }

            val filteredGoals = remember(associatedItems, detailSearchQuery, detailTypeFilter, detailAreaFilter, detailStatusFilter, detailSortState) {
                if (detailTypeFilter != "all" && detailTypeFilter != "goals") emptyList()
                else {
                    val base = (associatedItems?.goals ?: emptyList()).filter { g ->
                        val matchesSearch = detailSearchQuery.isBlank() ||
                                g.title.contains(detailSearchQuery, ignoreCase = true) ||
                                g.notes.contains(detailSearchQuery, ignoreCase = true)
                        val matchesArea = detailAreaFilter == "all" || g.cat == detailAreaFilter
                        val isDone = g.progress >= 100 || g.status.equals("completed", ignoreCase = true)
                        val matchesStatus = when (detailStatusFilter) {
                            "pending" -> !isDone
                            "completed" -> isDone
                            else -> true
                        }
                        matchesSearch && matchesArea && matchesStatus
                    }
                    if (detailSortState.fieldId == "title") {
                        if (detailSortState.direction == SortDirection.ASCENDING) base.sortedBy { it.title.lowercase() }
                        else base.sortedByDescending { it.title.lowercase() }
                    } else base
                }
            }

            val filteredHabits = remember(associatedItems, detailSearchQuery, detailTypeFilter, detailAreaFilter, detailStatusFilter, detailSortState) {
                if (detailTypeFilter != "all" && detailTypeFilter != "habits") emptyList()
                else {
                    val base = (associatedItems?.habits ?: emptyList()).filter { h ->
                        val matchesSearch = detailSearchQuery.isBlank() || h.name.contains(detailSearchQuery, ignoreCase = true)
                        val matchesArea = detailAreaFilter == "all" || h.cat == detailAreaFilter
                        val matchesStatus = when (detailStatusFilter) {
                            "pending" -> h.active
                            "completed" -> !h.active
                            else -> true
                        }
                        matchesSearch && matchesArea && matchesStatus
                    }
                    if (detailSortState.fieldId == "title") {
                        if (detailSortState.direction == SortDirection.ASCENDING) base.sortedBy { it.name.lowercase() }
                        else base.sortedByDescending { it.name.lowercase() }
                    } else base
                }
            }

            val filteredEvents = remember(associatedItems, detailSearchQuery, detailTypeFilter, detailAreaFilter, detailSortState) {
                if (detailTypeFilter != "all" && detailTypeFilter != "events") emptyList()
                else {
                    val base = (associatedItems?.events ?: emptyList()).filter { e ->
                        val matchesSearch = detailSearchQuery.isBlank() ||
                                e.title.contains(detailSearchQuery, ignoreCase = true) ||
                                e.notes.contains(detailSearchQuery, ignoreCase = true)
                        val matchesArea = detailAreaFilter == "all" || e.cat == detailAreaFilter
                        matchesSearch && matchesArea
                    }
                    if (detailSortState.fieldId == "title") {
                        if (detailSortState.direction == SortDirection.ASCENDING) base.sortedBy { it.title.lowercase() }
                        else base.sortedByDescending { it.title.lowercase() }
                    } else base
                }
            }

            val filteredReminders = remember(associatedItems, detailSearchQuery, detailTypeFilter, detailAreaFilter, detailStatusFilter, detailSortState) {
                if (detailTypeFilter != "all" && detailTypeFilter != "reminders") emptyList()
                else {
                    val base = (associatedItems?.reminders ?: emptyList()).filter { r ->
                        val matchesSearch = detailSearchQuery.isBlank() ||
                                r.title.contains(detailSearchQuery, ignoreCase = true) ||
                                r.notes.contains(detailSearchQuery, ignoreCase = true)
                        val matchesArea = detailAreaFilter == "all" || r.cat == detailAreaFilter
                        val isDone = r.status.equals("completed", ignoreCase = true) || r.completedAt > 0L
                        val matchesStatus = when (detailStatusFilter) {
                            "pending" -> !isDone
                            "completed" -> isDone
                            else -> true
                        }
                        matchesSearch && matchesArea && matchesStatus
                    }
                    if (detailSortState.fieldId == "title") {
                        if (detailSortState.direction == SortDirection.ASCENDING) base.sortedBy { it.title.lowercase() }
                        else base.sortedByDescending { it.title.lowercase() }
                    } else base
                }
            }

            val filteredJournal = remember(associatedItems, detailSearchQuery, detailTypeFilter, detailAreaFilter, detailSortState) {
                if ((detailTypeFilter != "all" && detailTypeFilter != "journal") || detailAreaFilter != "all") emptyList()
                else {
                    val base = (associatedItems?.journalEntries ?: emptyList()).filter { j ->
                        detailSearchQuery.isBlank() || j.text.contains(detailSearchQuery, ignoreCase = true)
                    }
                    if (detailSortState.fieldId == "title") {
                        if (detailSortState.direction == SortDirection.ASCENDING) base.sortedBy { it.text.lowercase() }
                        else base.sortedByDescending { it.text.lowercase() }
                    } else base
                }
            }

            val totalFilteredDetailItems = filteredTasks.size + filteredGoals.size + filteredHabits.size +
                    filteredEvents.size + filteredReminders.size + filteredJournal.size

            AppFilterBar(
                searchQuery = detailSearchQuery,
                onSearchChange = { detailSearchQuery = it },
                isFilterDrawerOpen = showDetailFilterDrawer,
                onToggleFilterDrawer = { showDetailFilterDrawer = !showDetailFilterDrawer },
                activeFilterCount = detailActiveFilterCount,
                searchPlaceholder = "Search items in ${HashtagUtils.formatDisplay(detailTag)}...",
                searchTestTag = "hashtag_detail_search",
                toggleTestTag = "detail_filter_toggle_button",
                isSortExpanded = isDetailSortExpanded,
                onToggleSort = { isDetailSortExpanded = !isDetailSortExpanded },
                isSortActive = !detailSortState.isDefault()
            )

            val detailFilterChips = buildList {
                if (detailTypeFilter != "all") {
                    val label = entityTypeOptions.find { it.first == detailTypeFilter }?.second ?: detailTypeFilter
                    add(com.example.ui.components.ActiveFilterChip(label) { detailTypeFilter = "all" })
                }
                if (detailAreaFilter != "all") {
                    add(com.example.ui.components.ActiveFilterChip(areas.find { it.id == detailAreaFilter }?.name ?: detailAreaFilter) {
                        detailAreaFilter = "all"
                    })
                }
                if (detailStatusFilter != "all") {
                    add(com.example.ui.components.ActiveFilterChip(detailStatusFilter.replaceFirstChar { it.uppercase() }) {
                        detailStatusFilter = "all"
                    })
                }
            }
            AppActiveFiltersSummary(
                chips = detailFilterChips,
                onClearAll = {
                    detailTypeFilter = "all"
                    detailAreaFilter = "all"
                    detailStatusFilter = "all"
                    detailSearchQuery = ""
                }
            )

            var draftDetailTypeFilter by remember(showDetailFilterDrawer, detailTypeFilter) { mutableStateOf(detailTypeFilter) }
            var draftDetailAreaFilter by remember(showDetailFilterDrawer, detailAreaFilter) { mutableStateOf(detailAreaFilter) }
            var draftDetailStatusFilter by remember(showDetailFilterDrawer, detailStatusFilter) { mutableStateOf(detailStatusFilter) }
            val hasDraftDetailTagFilters = draftDetailTypeFilter != "all" || draftDetailAreaFilter != "all" || draftDetailStatusFilter != "all"

            AppFilterDrawer(
                visible = showDetailFilterDrawer,
                hasActiveFilters = hasDraftDetailTagFilters,
                onDismiss = { showDetailFilterDrawer = false },
                onResetAll = {
                    draftDetailTypeFilter = "all"
                    draftDetailAreaFilter = "all"
                    draftDetailStatusFilter = "all"
                },
                onApply = {
                    detailTypeFilter = draftDetailTypeFilter
                    detailAreaFilter = draftDetailAreaFilter
                    detailStatusFilter = draftDetailStatusFilter
                },
                detailedFiltersContent = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppDropdownFilterButton(
                            label = "Area",
                            selectedValue = draftDetailAreaFilter,
                            options = areaOptions,
                            onOptionSelected = { draftDetailAreaFilter = it },
                            isHighlighted = draftDetailAreaFilter != "all",
                            modifier = Modifier.weight(1f)
                        )

                        AppDropdownFilterButton(
                            label = "Status",
                            selectedValue = draftDetailStatusFilter,
                            options = detailStatusOptions,
                            onOptionSelected = { draftDetailStatusFilter = it },
                            isHighlighted = draftDetailStatusFilter != "all",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    AppDropdownFilterButton(
                        label = "Type",
                        selectedValue = draftDetailTypeFilter,
                        options = entityTypeOptions,
                        onOptionSelected = { draftDetailTypeFilter = it },
                        isHighlighted = draftDetailTypeFilter != "all",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            )

            GlobalSortDrawer(
                visible = isDetailSortExpanded,
                sortState = detailSortState,
                options = detailSortOptions,
                onSortStateChange = { detailSortState = it },
                onClose = { isDetailSortExpanded = false },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            AppActiveSortSummary(
                sortState = detailSortState,
                options = detailSortOptions,
                onResetSort = { detailSortState = GlobalSortState() }
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (totalFilteredDetailItems == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isDetailFilterActive) "No items match your filters" else "No items linked to #${detailTag}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = extended.muted)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Tasks Section
                        if (filteredTasks.isNotEmpty()) {
                            item {
                                SectionHeader(title = "Tasks (${filteredTasks.size})", icon = Icons.Default.CheckCircle)
                            }
                            items(filteredTasks, key = { "t_${it.id}" }) { task ->
                                LinkedTaskCard(
                                    task = task,
                                    onToggle = { onToggleTask(task.id, !task.done) },
                                    onEdit = { onEditTask(task) }
                                )
                            }
                        }

                        // Goals Section
                        if (filteredGoals.isNotEmpty()) {
                            item {
                                SectionHeader(title = "Goals (${filteredGoals.size})", icon = Icons.Default.Flag)
                            }
                            items(filteredGoals, key = { "g_${it.id}" }) { goal ->
                                LinkedGoalCard(
                                    goal = goal,
                                    onEdit = { onEditGoal(goal) }
                                )
                            }
                        }

                        // Habits Section
                        if (filteredHabits.isNotEmpty()) {
                            item {
                                SectionHeader(title = "Habits (${filteredHabits.size})", icon = Icons.Default.FitnessCenter)
                            }
                            items(filteredHabits, key = { "h_${it.id}" }) { habit ->
                                LinkedHabitCard(
                                    habit = habit,
                                    onToggleToday = { onToggleHabit(habit.id) },
                                    onEdit = { onEditHabit(habit) }
                                )
                            }
                        }

                        // Schedule Events Section
                        if (filteredEvents.isNotEmpty()) {
                            item {
                                SectionHeader(title = "Schedule Events (${filteredEvents.size})", icon = Icons.Default.Event)
                            }
                            items(filteredEvents, key = { "e_${it.id}" }) { event ->
                                LinkedEventCard(
                                    event = event,
                                    onEdit = { onEditEvent(event) }
                                )
                            }
                        }

                        // Reminders Section
                        if (filteredReminders.isNotEmpty()) {
                            item {
                                SectionHeader(title = "Reminders (${filteredReminders.size})", icon = Icons.Default.Alarm)
                            }
                            items(filteredReminders, key = { "r_${it.id}" }) { reminder ->
                                LinkedReminderCard(
                                    reminder = reminder,
                                    onEdit = { onEditReminder(reminder) }
                                )
                            }
                        }

                        // Journal Entries Section
                        if (filteredJournal.isNotEmpty()) {
                            item {
                                SectionHeader(title = "Journal & Reflections (${filteredJournal.size})", icon = Icons.Default.EditNote)
                            }
                            items(filteredJournal, key = { "j_${it.id}" }) { entry ->
                                LinkedJournalCard(entry = entry)
                            }
                        }
                    }
                }
            }
        }
    }
}
}
}

@Composable
private fun SectionHeader(title: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        ScreenSectionTitle(title)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HashtagUsageCard(
    usage: HashtagUsage,
    isSelected: Boolean,
    inSelectionMode: Boolean,
    tagColor: Color? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val extended = LocalExtendedColors.current
    val cardBorder = if (isSelected) {
        BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, extended.line)
    }
    val cardContainerColor = if (isSelected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(cardBorder, RoundedCornerShape(14.dp))
            .selectionState(inSelectionMode, isSelected)
            .combinedClickable(
                onLongClickLabel = "Select item",
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("hashtag_card_${usage.tag}"),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                AppCardSelectionBadge(
                    isSelected = isSelected,
                    inSelectionMode = inSelectionMode
                )

                if (inSelectionMode) {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                val badgeBg = tagColor?.copy(alpha = 0.18f) ?: MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                val iconTint = tagColor ?: MaterialTheme.colorScheme.primary

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tag,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = usage.displayTag,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    val breakdownParts = mutableListOf<String>()
                    if (usage.taskCount > 0) breakdownParts.add("${usage.taskCount} Tasks")
                    if (usage.goalCount > 0) breakdownParts.add("${usage.goalCount} Goals")
                    if (usage.habitCount > 0) breakdownParts.add("${usage.habitCount} Habits")
                    if (usage.eventCount > 0) breakdownParts.add("${usage.eventCount} Events")
                    if (usage.reminderCount > 0) breakdownParts.add("${usage.reminderCount} Reminders")
                    if (usage.journalCount > 0) breakdownParts.add("${usage.journalCount} Notes")

                    Text(
                        text = if (breakdownParts.isEmpty()) "No linked items" else breakdownParts.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall.copy(color = extended.muted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Total Count Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(BorderStroke(1.dp, extended.line), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${usage.totalCount} items",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        }
    }
}

@Composable
private fun LinkedTaskCard(
    task: Task,
    onToggle: () -> Unit,
    onEdit: () -> Unit
) {
    val extended = LocalExtendedColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(BorderStroke(1.dp, extended.line), RoundedCornerShape(12.dp))
            .clickable { onEdit() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggle,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Toggle task",
                        tint = if (task.done) extended.good else extended.line,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (task.done) extended.muted else MaterialTheme.colorScheme.onSurface
                        )
                    )
                    if (task.date.isNotBlank()) {
                        Text(
                            text = "${task.date}${if (task.time.isNotBlank()) " · ${task.time}" else ""}",
                            style = MaterialTheme.typography.labelSmall.copy(color = extended.muted)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkedGoalCard(
    goal: Goal,
    onEdit: () -> Unit
) {
    val extended = LocalExtendedColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(BorderStroke(1.dp, extended.line), RoundedCornerShape(12.dp))
            .clickable { onEdit() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Progress: ${goal.progress}% · Target: ${goal.weeklyHours} hrs/wk",
                    style = MaterialTheme.typography.labelSmall.copy(color = extended.muted)
                )
            }
        }
    }
}

@Composable
private fun LinkedHabitCard(
    habit: Habit,
    onToggleToday: () -> Unit,
    onEdit: () -> Unit
) {
    val extended = LocalExtendedColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(BorderStroke(1.dp, extended.line), RoundedCornerShape(12.dp))
            .clickable { onEdit() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Target: ${habit.target} ${habit.unit}",
                    style = MaterialTheme.typography.labelSmall.copy(color = extended.muted)
                )
            }
        }
    }
}

@Composable
private fun LinkedEventCard(
    event: ScheduleEvent,
    onEdit: () -> Unit
) {
    val extended = LocalExtendedColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(BorderStroke(1.dp, extended.line), RoundedCornerShape(12.dp))
            .clickable { onEdit() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${event.date} · ${event.start} – ${event.end}",
                    style = MaterialTheme.typography.labelSmall.copy(color = extended.muted)
                )
            }
        }
    }
}

@Composable
private fun LinkedReminderCard(
    reminder: Reminder,
    onEdit: () -> Unit
) {
    val extended = LocalExtendedColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(BorderStroke(1.dp, extended.line), RoundedCornerShape(12.dp))
            .clickable { onEdit() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Time: ${reminder.time} (${reminder.repeat}) · Priority: ${reminder.priority}",
                    style = MaterialTheme.typography.labelSmall.copy(color = extended.muted)
                )
            }
        }
    }
}

@Composable
private fun LinkedJournalCard(entry: JournalEntry) {
    val extended = LocalExtendedColors.current
    val cleanPreview = com.example.ui.screens.getCleanPreviewText(entry.text)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(BorderStroke(1.dp, extended.line), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.title.ifBlank { "Untitled Note" },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = entry.date,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = cleanPreview.ifBlank { "No additional text" },
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
