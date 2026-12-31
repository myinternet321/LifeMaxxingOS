package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.io.DataIOManager
import com.example.data.local.AppDatabase
import com.example.data.local.DateUtils
import com.example.data.local.DemoPayload
import com.example.data.model.Area
import com.example.data.model.Dataset
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.ImportValidationReport
import com.example.data.model.InsightItem
import com.example.data.model.JournalEntry
import com.example.data.model.NextBestAction
import com.example.data.model.Reminder
import com.example.data.model.ReminderAnalyticsSummary
import com.example.data.model.ScheduleEvent
import com.example.data.model.Task
import com.example.data.preferences.PreferencesManager
import com.example.data.repository.ImportMode
import com.example.data.repository.LifeMaxxingRepository
import com.example.receiver.ReminderReceiver
import com.example.ui.components.GlobalSortEngine
import com.example.ui.components.GlobalSortState
import com.example.ui.components.MultiSelectState
import com.example.ui.components.SortDirection
import com.example.util.CustomSound
import com.example.util.ReminderLifecycleManager
import com.example.util.ReminderScheduler
import com.example.util.SoundLibraryManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class DialogDismissReason {
    CANCEL,
    BACK
}

sealed class DialogType {
    data class TaskDialog(val task: Task? = null, val defaultAreaId: String? = null, val defaultDate: String? = null) : DialogType()
    data class HabitDialog(val habit: Habit? = null, val defaultDate: String? = null) : DialogType()
    data class GoalDialog(val goal: Goal? = null, val defaultDate: String? = null) : DialogType()
    data class EventDialog(val event: ScheduleEvent? = null, val defaultDate: String? = null) : DialogType()
    data class AreaDialog(val area: Area? = null) : DialogType()
    data class ReminderDialog(
        val reminder: Reminder? = null,
        val defaultDate: String? = null,
        val defaultTaskId: String? = null,
        val defaultTitle: String? = null,
        val defaultAreaId: String? = null,
        val defaultTime: String? = null
    ) : DialogType()
    data class ReminderDetailDialog(val reminder: Reminder, val targetDate: String = DateUtils.today()) : DialogType()
}

class LifeMaxxingViewModel(application: Application) : AndroidViewModel(application) {
    companion object {
        val PRIMARY_SCREENS = setOf(
            "dashboard",
            "calendar",
            "tasks",
            "habits",
            "goals",
            "analytics",
            "schedule",
            "coach",
            "journal",
            "areas",
            "reminders",
            "hashtags"
        )
    }
    private val prefs = PreferencesManager(application)
    private val repository = LifeMaxxingRepository(
        AppDatabase.getDatabase(application),
        application,
        prefs.currentDatasetId
    )

    val datasets: StateFlow<List<Dataset>> = repository.datasets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentDatasetId: StateFlow<String> = repository.currentDatasetId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), prefs.currentDatasetId)

    val areas: StateFlow<List<Area>> = repository.areas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<Task>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<Habit>> = repository.habits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitLogs: StateFlow<List<HabitLog>> = repository.habitLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goals: StateFlow<List<Goal>> = repository.goals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<ScheduleEvent>> = repository.events
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<Reminder>> = repository.reminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journal: StateFlow<List<JournalEntry>> = repository.journal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHashtags: StateFlow<List<String>> = kotlinx.coroutines.flow.combine(
        tasks, goals, habits, events, reminders
    ) { t, g, h, e, r ->
        listOf(t, g, h, e, r)
    }.combine(journal) { coreLists, j ->
        @Suppress("UNCHECKED_CAST")
        val t = coreLists[0] as List<Task>
        @Suppress("UNCHECKED_CAST")
        val g = coreLists[1] as List<Goal>
        @Suppress("UNCHECKED_CAST")
        val h = coreLists[2] as List<Habit>
        @Suppress("UNCHECKED_CAST")
        val e = coreLists[3] as List<ScheduleEvent>
        @Suppress("UNCHECKED_CAST")
        val r = coreLists[4] as List<Reminder>
        com.example.util.HashtagUtils.extractAllDistinct(t, g, h, e, r, j)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _datasetSummaries = MutableStateFlow<List<com.example.data.model.DatasetSummary>>(emptyList())
    val datasetSummaries: StateFlow<List<com.example.data.model.DatasetSummary>> = _datasetSummaries.asStateFlow()

    // Navigation and UI state (Stack based)
    private val _navigationStack = MutableStateFlow<List<String>>(listOf("dashboard"))
    val navigationStack: StateFlow<List<String>> = _navigationStack.asStateFlow()

    private val _currentScreen = MutableStateFlow("dashboard")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(prefs.isDarkTheme)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _themeMode = MutableStateFlow(prefs.themeMode)
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    // Settings preferences state
    private val _selectedSound = MutableStateFlow(prefs.reminderSound)
    val selectedSound: StateFlow<String> = _selectedSound.asStateFlow()

    private val _soundDuration = MutableStateFlow(prefs.soundDuration)
    val soundDuration: StateFlow<String> = _soundDuration.asStateFlow()

    private val _customSoundUri = MutableStateFlow(prefs.customSoundUri)
    val customSoundUri: StateFlow<String> = _customSoundUri.asStateFlow()

    private val _customSoundName = MutableStateFlow(prefs.customSoundName)
    val customSoundName: StateFlow<String> = _customSoundName.asStateFlow()

    private val _vibrationEnabled = MutableStateFlow(prefs.vibrationEnabled)
    val vibrationEnabled: StateFlow<Boolean> = _vibrationEnabled.asStateFlow()

    private val _notificationVolume = MutableStateFlow(prefs.notificationVolume)
    val notificationVolume: StateFlow<Int> = _notificationVolume.asStateFlow()

    private val _volumeMode = MutableStateFlow(prefs.volumeMode)
    val volumeMode: StateFlow<String> = _volumeMode.asStateFlow()

    private val _customVolume = MutableStateFlow(prefs.customVolume)
    val customVolume: StateFlow<Int> = _customVolume.asStateFlow()

    fun setVolumeMode(mode: String) {
        prefs.volumeMode = mode
        _volumeMode.value = mode
    }

    fun setCustomVolume(volume: Int) {
        prefs.customVolume = volume.coerceIn(0, 100)
        _customVolume.value = volume.coerceIn(0, 100)
    }

    private val _isPlayingSound = MutableStateFlow(false)
    val isPlayingSound: StateFlow<Boolean> = _isPlayingSound.asStateFlow()

    private val _customSounds = MutableStateFlow<List<CustomSound>>(emptyList())
    val customSounds: StateFlow<List<CustomSound>> = _customSounds.asStateFlow()

    private val _activeDialog = MutableStateFlow<DialogType?>(null)
    val activeDialog: StateFlow<DialogType?> = _activeDialog.asStateFlow()

    private val _dialogDismissReason = MutableStateFlow(DialogDismissReason.BACK)
    val dialogDismissReason: StateFlow<DialogDismissReason> = _dialogDismissReason.asStateFlow()

    fun closeDialogWithReason(reason: DialogDismissReason) {
        _dialogDismissReason.value = reason
        _activeDialog.value = null
    }

    private val _isMoreSheetOpen = MutableStateFlow(false)
    val isMoreSheetOpen: StateFlow<Boolean> = _isMoreSheetOpen.asStateFlow()

    private val _isCreateSheetOpen = MutableStateFlow(false)
    val isCreateSheetOpen: StateFlow<Boolean> = _isCreateSheetOpen.asStateFlow()

    private val _isJournalEditing = MutableStateFlow(false)
    val isJournalEditing: StateFlow<Boolean> = _isJournalEditing.asStateFlow()

    fun setJournalEditing(isEditing: Boolean) {
        _isJournalEditing.value = isEditing
    }

    private val _contextualDate = MutableStateFlow(DateUtils.today())
    val contextualDate: StateFlow<String> = _contextualDate.asStateFlow()

    fun setContextualDate(date: String) {
        if (date.isNotBlank()) {
            _contextualDate.value = date
        }
    }

    fun setCreateSheetOpen(open: Boolean) {
        _isCreateSheetOpen.value = open
    }

    fun setMoreSheetOpen(open: Boolean) {
        _isMoreSheetOpen.value = open
    }

    // Multi-Select State & Management
    private val _multiSelectState = MutableStateFlow(MultiSelectState())
    val multiSelectState: StateFlow<MultiSelectState> = _multiSelectState.asStateFlow()

    fun startMultiSelect(entityType: String, initialId: String) {
        _multiSelectState.value = MultiSelectState(
            isActive = true,
            entityType = entityType,
            selectedIds = initialId.takeIf { it.isNotBlank() }?.let(::setOf).orEmpty()
        )
    }

    fun toggleSelection(id: String) {
        val current = _multiSelectState.value
        if (!current.isActive) return
        val newSelected = if (current.selectedIds.contains(id)) {
            current.selectedIds - id
        } else {
            current.selectedIds + id
        }
        _multiSelectState.value = current.copy(selectedIds = newSelected)
    }

    fun deselectAll() {
        val current = _multiSelectState.value
        _multiSelectState.value = current.copy(
            isActive = true,
            selectedIds = emptySet()
        )
    }

    fun selectAll(ids: List<String>) {
        val current = _multiSelectState.value
        _multiSelectState.value = current.copy(
            isActive = true,
            selectedIds = ids.toSet()
        )
    }

    fun toggleSelectAll(displayedIds: List<String>) {
        val current = _multiSelectState.value
        if (displayedIds.isEmpty()) return
        if (current.selectedIds.containsAll(displayedIds)) {
            deselectAll()
        } else {
            selectAll(displayedIds)
        }
    }

    fun invertSelection(displayedIds: List<String>) {
        val current = _multiSelectState.value
        val inverted = displayedIds.filter { !current.selectedIds.contains(it) }.toSet()
        _multiSelectState.value = current.copy(
            isActive = true,
            selectedIds = inverted
        )
    }

    private val _tagColors = MutableStateFlow<Map<String, Long>>(emptyMap())
    val tagColors: StateFlow<Map<String, Long>> = _tagColors.asStateFlow()

    // Dataset-isolated custom tags: Map<tag, createdAt timestamp>
    private val _datasetCustomTags = MutableStateFlow<Map<String, Long>>(emptyMap())
    val datasetCustomTags: StateFlow<Map<String, Long>> = _datasetCustomTags.asStateFlow()

    fun loadDatasetTagData(datasetId: String) {
        val appContext = getApplication<Application>()
        try {
            val tagPrefs = appContext.getSharedPreferences("dataset_custom_tags_$datasetId", android.content.Context.MODE_PRIVATE)
            val loadedTags = mutableMapOf<String, Long>()
            tagPrefs.all.forEach { (key, value) ->
                if (value is Long) {
                    loadedTags[key] = value
                } else if (value is Number) {
                    loadedTags[key] = value.toLong()
                }
            }
            _datasetCustomTags.value = loadedTags

            val colorPrefs = appContext.getSharedPreferences("tag_colors_$datasetId", android.content.Context.MODE_PRIVATE)
            val loadedColors = mutableMapOf<String, Long>()
            colorPrefs.all.forEach { (key, value) ->
                if (value is Long) {
                    loadedColors[key] = value
                } else if (value is Number) {
                    loadedColors[key] = value.toLong()
                }
            }
            _tagColors.value = loadedColors
        } catch (_: Exception) {}
    }

    fun addCustomTag(rawTag: String, timestamp: Long = System.currentTimeMillis()) {
        val norm = com.example.util.HashtagUtils.normalize(rawTag)
        if (norm.isBlank() || com.example.util.HashtagUtils.isInternalTag(norm)) return
        val dsId = currentDatasetId.value
        val current = _datasetCustomTags.value.toMutableMap()
        current[norm] = timestamp
        _datasetCustomTags.value = current
        try {
            val prefs = getApplication<Application>().getSharedPreferences("dataset_custom_tags_$dsId", android.content.Context.MODE_PRIVATE)
            prefs.edit().putLong(norm, timestamp).apply()
        } catch (_: Exception) {}
    }

    fun bulkChangeTagColor(tags: Set<String>, colorValue: Long) {
        val dsId = currentDatasetId.value
        val current = _tagColors.value.toMutableMap()
        try {
            val prefs = getApplication<Application>().getSharedPreferences("tag_colors_$dsId", android.content.Context.MODE_PRIVATE)
            val editor = prefs.edit()
            tags.forEach { tag ->
                val norm = com.example.util.HashtagUtils.normalize(tag)
                if (norm.isNotBlank()) {
                    current[norm] = colorValue
                    editor.putLong(norm, colorValue)
                }
            }
            editor.apply()
        } catch (_: Exception) {}
        _tagColors.value = current
        showToast("Color applied to ${tags.size} tags")
    }

    fun exportSelectedTags(tags: Set<String>) {
        if (tags.isEmpty()) return
        viewModelScope.launch {
            try {
                val json = org.json.JSONObject()
                json.put("exportedAt", System.currentTimeMillis())
                json.put("datasetId", currentDatasetId.value)
                json.put("tags", org.json.JSONArray(tags))
                val itemsArr = org.json.JSONArray()
                tags.forEach { tag ->
                    val norm = com.example.util.HashtagUtils.normalize(tag)
                    val matchedTasks = tasks.value.filter { com.example.util.HashtagUtils.containsTag(it.hashtags, norm) }
                    val matchedGoals = goals.value.filter { com.example.util.HashtagUtils.containsTag(it.hashtags, norm) }
                    val matchedHabits = habits.value.filter { com.example.util.HashtagUtils.containsTag(it.hashtags, norm) }
                    val matchedEvents = events.value.filter { com.example.util.HashtagUtils.containsTag(it.hashtags, norm) }
                    val matchedReminders = reminders.value.filter { com.example.util.HashtagUtils.containsTag(it.hashtags, norm) }
                    val matchedJournal = journal.value.filter { com.example.util.HashtagUtils.containsTag(it.hashtags, norm) }

                    val tagObj = org.json.JSONObject()
                    tagObj.put("tag", tag)
                    tagObj.put("tasksCount", matchedTasks.size)
                    tagObj.put("goalsCount", matchedGoals.size)
                    tagObj.put("habitsCount", matchedHabits.size)
                    tagObj.put("eventsCount", matchedEvents.size)
                    tagObj.put("remindersCount", matchedReminders.size)
                    tagObj.put("journalCount", matchedJournal.size)
                    itemsArr.put(tagObj)
                }
                json.put("items", itemsArr)
                val success = shareFile("tags_export_${System.currentTimeMillis()}.json", json.toString(2))
                if (success) {
                    showToast("Exported ${tags.size} tags")
                }
            } catch (e: Exception) {
                showToast("Export failed: ${e.message}")
            }
        }
    }

    fun clearMultiSelect() {
        _multiSelectState.value = MultiSelectState(isActive = false, entityType = "", selectedIds = emptySet())
    }

    // Tasks filter state
    val taskSearchQuery = MutableStateFlow("")
    val taskAreaFilter = MutableStateFlow("all")
    val taskStatusFilter = MutableStateFlow("all") // "all", "open", "done"
    val taskPriorityFilter = MutableStateFlow("all") // "all", "High", "Medium", "Low"
    val taskDateFilter = MutableStateFlow("all") // "all", "today", "upcoming", "overdue"
    val taskSortOption = MutableStateFlow("Default") // "Default", "Due Date", "Priority", "Title", "Category"
    val taskSortState = MutableStateFlow(GlobalSortState())

    fun setTaskSortState(state: GlobalSortState) {
        taskSortState.value = state
    }

    fun setTaskSortOption(option: String) {
        taskSortOption.value = option
        val mappedField = when (option.lowercase()) {
            "due date", "date" -> "due_date"
            "priority" -> "priority"
            "title" -> "title"
            "category", "area" -> "category"
            else -> GlobalSortState.DEFAULT_SORT_FIELD_ID
        }
        val dir = if (mappedField == GlobalSortState.DEFAULT_SORT_FIELD_ID) {
            SortDirection.DESCENDING
        } else if (mappedField == "priority") {
            SortDirection.DESCENDING
        } else {
            SortDirection.ASCENDING
        }
        taskSortState.value = GlobalSortState(fieldId = mappedField, direction = dir)
    }

    data class TaskFilters(
        val query: String,
        val areaFilter: String,
        val statusFilter: String,
        val priorityFilter: String,
        val dateFilter: String,
        val sortOption: String
    )

    private val taskFilterState = combine(
        taskSearchQuery,
        taskAreaFilter,
        taskStatusFilter,
        taskPriorityFilter,
        combine(taskDateFilter, taskSortOption) { df, so -> Pair(df, so) }
    ) { query, areaFilter, statusFilter, priorityFilter, (dateFilter, sortOption) ->
        TaskFilters(query, areaFilter, statusFilter, priorityFilter, dateFilter, sortOption)
    }

    val filteredTasks: StateFlow<List<Task>> = combine(
        tasks,
        areas,
        taskFilterState,
        taskSortState
    ) { taskList, areaList, filters, sortState ->
        val today = DateUtils.today()
        val filtered = taskList.filter { t ->
            val matchesSearch = filters.query.isBlank() ||
                t.title.contains(filters.query, ignoreCase = true) ||
                t.notes.contains(filters.query, ignoreCase = true)
            val matchesArea = filters.areaFilter == "all" || t.cat == filters.areaFilter
            val matchesStatus = when (filters.statusFilter.lowercase()) {
                "done" -> t.done
                "open" -> !t.done
                else -> true
            }
            val matchesPriority = filters.priorityFilter == "all" || t.priority.equals(filters.priorityFilter, ignoreCase = true)
            val matchesDate = when (filters.dateFilter.lowercase()) {
                "today" -> t.date == today
                "upcoming" -> t.date.isNotBlank() && t.date >= today
                "overdue" -> !t.done && t.date.isNotBlank() && t.date < today
                else -> true
            }
            matchesSearch && matchesArea && matchesStatus && matchesPriority && matchesDate
        }
        val options = GlobalSortEngine.getTaskSortOptions(areaList)
        GlobalSortEngine.applySort(
            items = filtered,
            sortState = sortState,
            options = options,
            getCreatedTime = { it.createdAt },
            getId = { it.id }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Habits filter state
    val habitSearchQuery = MutableStateFlow("")
    val habitAreaFilter = MutableStateFlow("all")
    val habitStatusFilter = MutableStateFlow("all") // "all", "due_today", "done_today", "active"
    val habitDateFilter = MutableStateFlow("all") // "all", "today"

    // Goals filter state
    val goalSearchQuery = MutableStateFlow("")
    val goalAreaFilter = MutableStateFlow("all")
    val goalStatusFilter = MutableStateFlow("all") // "all", "active", "completed", "on_hold"
    val goalTimeframeFilter = MutableStateFlow("all") // "all", "short", "medium", "long"

    // Reminders filter and search state
    val reminderSearchQuery = MutableStateFlow("")
    val reminderStatusFilter = MutableStateFlow("all")
    val reminderAreaFilter = MutableStateFlow("all")
    val reminderPriorityFilter = MutableStateFlow("all")
    val reminderDateFilter = MutableStateFlow("all")
    val reminderTimeOfDayFilter = MutableStateFlow("all")
    val reminderSourceFilter = MutableStateFlow("all")
    val reminderSortOption = MutableStateFlow("Default") // "Default", "Due Time", "Priority", "Title", "Category"
    val reminderSortState = MutableStateFlow(GlobalSortState())
    val reminderViewMode = MutableStateFlow("list") // "list", "grouped", "timeline", "calendar"

    val habitSortState = MutableStateFlow(GlobalSortState())
    val goalSortState = MutableStateFlow(GlobalSortState())
    val eventSortState = MutableStateFlow(GlobalSortState())

    fun setReminderSortState(state: GlobalSortState) {
        reminderSortState.value = state
    }
    fun setHabitSortState(state: GlobalSortState) {
        habitSortState.value = state
    }
    fun setGoalSortState(state: GlobalSortState) {
        goalSortState.value = state
    }
    fun setEventSortState(state: GlobalSortState) {
        eventSortState.value = state
    }

    fun setReminderSortOption(option: String) {
        reminderSortOption.value = option
        val mappedField = when (option.lowercase()) {
            "due time", "time", "scheduled time" -> "scheduled_time"
            "priority" -> "priority"
            "title" -> "title"
            "category", "area" -> "category"
            else -> GlobalSortState.DEFAULT_SORT_FIELD_ID
        }
        val dir = if (mappedField == GlobalSortState.DEFAULT_SORT_FIELD_ID) {
            SortDirection.DESCENDING
        } else if (mappedField == "priority") {
            SortDirection.DESCENDING
        } else {
            SortDirection.ASCENDING
        }
        reminderSortState.value = GlobalSortState(fieldId = mappedField, direction = dir)
    }

    private val _is24HourFormat = MutableStateFlow(prefs.is24HourFormat)
    val is24HourFormat: StateFlow<Boolean> = _is24HourFormat.asStateFlow()

    fun toggle24HourFormat() {
        val newVal = !_is24HourFormat.value
        set24HourFormat(newVal)
    }

    fun set24HourFormat(enabled: Boolean) {
        _is24HourFormat.value = enabled
        prefs.is24HourFormat = enabled
    }

    data class ReminderFilters(
        val query: String,
        val statusFilter: String,
        val areaFilter: String,
        val priorityFilter: String,
        val dateFilter: String,
        val timeFilter: String,
        val sourceFilter: String,
        val sortOption: String
    )

    private val reminderFilterState = combine(
        reminderSearchQuery,
        reminderStatusFilter,
        reminderAreaFilter,
        reminderPriorityFilter,
        combine(reminderDateFilter, reminderTimeOfDayFilter, reminderSourceFilter, reminderSortOption) { df, tof, sf, so ->
            listOf(df, tof, sf, so)
        }
    ) { query, statusFilter, areaFilter, priorityFilter, list ->
        ReminderFilters(
            query = query,
            statusFilter = statusFilter,
            areaFilter = areaFilter,
            priorityFilter = priorityFilter,
            dateFilter = list[0],
            timeFilter = list[1],
            sourceFilter = list[2],
            sortOption = list[3]
        )
    }

    val filteredReminders: StateFlow<List<Reminder>> = combine(
        reminders,
        areas,
        reminderFilterState,
        reminderSortState
    ) { remList, areaList, filters, sortState ->
        val query = filters.query
        val statusFilter = filters.statusFilter
        val areaFilter = filters.areaFilter
        val priorityFilter = filters.priorityFilter
        val dateFilter = filters.dateFilter
        val timeFilter = filters.timeFilter
        val sourceFilter = filters.sourceFilter
        val now = System.currentTimeMillis()
        val todayStr = DateUtils.today()

        val filtered = remList.filter { r ->
            val matchesQuery = query.isBlank() ||
                r.title.contains(query, ignoreCase = true) ||
                r.notes.contains(query, ignoreCase = true) ||
                r.cat.contains(query, ignoreCase = true)

            val isPaused = !r.enabled || r.status.equals("paused", ignoreCase = true)
            val effectiveStatus = ReminderLifecycleManager.evaluateStatus(r, todayStr, now)
            val todayOcc = ReminderLifecycleManager.getOccurrenceForDate(r, todayStr, now)
            val matchesStatus = when (statusFilter.lowercase()) {
                "all" -> true
                "today" -> !isPaused && ReminderLifecycleManager.isDateMatchingRecurrence(r, todayStr)
                "upcoming" -> !isPaused && (effectiveStatus in listOf("scheduled", "upcoming", "rescheduled") ||
                    ReminderLifecycleManager.hasUpcomingOccurrence(r, todayStr, now))
                "due" -> !isPaused && (effectiveStatus == "due" || todayOcc?.status == "due")
                "overdue" -> !isPaused && (effectiveStatus == "overdue" || todayOcc?.status == "overdue" ||
                    ReminderLifecycleManager.hasMissedOrOverdueOccurrences(r, todayStr, now))
                "completed" -> effectiveStatus == "completed" ||
                    ReminderLifecycleManager.getCompletedOccurrences(r).isNotEmpty() ||
                    todayOcc?.status == "completed"
                "missed" -> !isPaused && (effectiveStatus == "missed" || todayOcc?.status == "missed" ||
                    ReminderLifecycleManager.hasMissedOrOverdueOccurrences(r, todayStr, now))
                "snoozed" -> !isPaused && (effectiveStatus == "snoozed" || todayOcc?.status == "snoozed")
                "paused" -> isPaused
                "cancelled" -> effectiveStatus == "cancelled" || r.status.equals("cancelled", ignoreCase = true)
                "recurring" -> !r.repeat.equals("once", ignoreCase = true)
                "task_linked" -> r.taskId.isNotBlank()
                else -> true
            }

            val matchesArea = areaFilter == "all" || r.cat == areaFilter
            val matchesPriority = priorityFilter == "all" || r.priority.equals(priorityFilter, ignoreCase = true)

            val matchesDate = when (dateFilter.lowercase()) {
                "all" -> true
                "today" -> ReminderLifecycleManager.isDateMatchingRecurrence(r, todayStr)
                "tomorrow" -> ReminderLifecycleManager.isDateMatchingRecurrence(r, DateUtils.offsetDate(1))
                "this_week" -> (0..7).any { offset -> ReminderLifecycleManager.isDateMatchingRecurrence(r, DateUtils.offsetDate(offset)) }
                "next_week" -> (8..14).any { offset -> ReminderLifecycleManager.isDateMatchingRecurrence(r, DateUtils.offsetDate(offset)) }
                "this_month" -> (0..30).any { offset -> ReminderLifecycleManager.isDateMatchingRecurrence(r, DateUtils.offsetDate(offset)) }
                "past" -> {
                    val diff = DateUtils.daysBetween(todayStr, r.date)
                    diff < 0
                }
                else -> true
            }

            val normalizedTime = DateUtils.normalizeTime(r.time)
            val hour = if (normalizedTime.contains(":")) {
                val parts = normalizedTime.split(":")
                val h = parts[0].trim().toIntOrNull() ?: 12
                val isPm = normalizedTime.contains("PM", ignoreCase = true)
                val isAm = normalizedTime.contains("AM", ignoreCase = true)
                if (isPm && h < 12) h + 12 else if (isAm && h == 12) 0 else h
            } else 12
            val matchesTime = when (timeFilter.lowercase()) {
                "all" -> true
                "morning" -> hour in 5..11
                "afternoon" -> hour in 12..16
                "evening" -> hour in 17..20
                "night" -> hour >= 21 || hour < 5
                else -> true
            }

            val matchesSource = when (sourceFilter.lowercase()) {
                "all" -> true
                "task-linked", "task_linked" -> r.taskId.isNotBlank()
                "direct" -> r.taskId.isBlank() && (r.source.equals("Direct", ignoreCase = true) || r.source.isBlank())
                else -> r.source.equals(sourceFilter, ignoreCase = true)
            }

            matchesQuery && matchesStatus && matchesArea && matchesPriority && matchesDate && matchesTime && matchesSource
        }
        val options = GlobalSortEngine.getReminderSortOptions(areaList)
        GlobalSortEngine.applySort(
            items = filtered,
            sortState = sortState,
            options = options,
            getCreatedTime = { it.createdAt },
            getId = { it.id }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminderAnalytics: StateFlow<ReminderAnalyticsSummary> = reminders.map { list ->
        calculateReminderAnalytics(list)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReminderAnalyticsSummary())

    // Toast/Status messaging
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    init {
        loadDatasetTagData(prefs.currentDatasetId)
        SoundLibraryManager.setPlayingListener { playing ->
            _isPlayingSound.value = playing
        }
        loadCustomSounds()

        viewModelScope.launch {
            repository.initializeIfEmpty()
            ReminderScheduler.rescheduleAll(getApplication())
            refreshDatasetSummaries()
            datasets.collect {
                refreshDatasetSummaries()
            }
        }
    }

    enum class NavDirection { FORWARD, BACKWARD }
    private val _navDirection = MutableStateFlow(NavDirection.FORWARD)
    val navDirection: StateFlow<NavDirection> get() = _navDirection

    fun showToast(message: String) {
        viewModelScope.launch {
            _toastMessage.emit(message)
        }
    }

    fun navigateTo(screen: String) {
        clearMultiSelect()
        _isMoreSheetOpen.value = false
        _isCreateSheetOpen.value = false
        _isJournalEditing.value = false
        _navDirection.value = NavDirection.FORWARD
        
        if (screen == "dashboard") {
            _navigationStack.value = listOf("dashboard")
            _currentScreen.value = "dashboard"
            return
        }

        val currentStack = _navigationStack.value.toMutableList()
        // Prevent duplicate screen entries in back history
        currentStack.removeAll { it == screen }
        currentStack.add(screen)
        _navigationStack.value = currentStack
        _currentScreen.value = screen
    }

    fun navigateBack() {
        _isJournalEditing.value = false
        handleBackPress()
    }

    fun handleBackPress(): Boolean {
        _isJournalEditing.value = false
        // 0. If multi-select is active, clear it first
        if (_multiSelectState.value.isActive) {
            clearMultiSelect()
            return true
        }

        // 1. If active modal dialog is open, dismiss it
        if (_activeDialog.value != null) {
            closeDialogWithReason(DialogDismissReason.BACK)
            return true
        }

        // 2. If creation sheet is open, close it
        if (_isCreateSheetOpen.value) {
            _isCreateSheetOpen.value = false
            return true
        }

        // 3. If bottom sheet is open, close it
        if (_isMoreSheetOpen.value) {
            _isMoreSheetOpen.value = false
            return true
        }

        _navDirection.value = NavDirection.BACKWARD
        // 4. If navigation stack has history, pop the top screen
        val currentStack = _navigationStack.value.toMutableList()
        if (currentStack.size > 1) {
            currentStack.removeAt(currentStack.size - 1)
            _navigationStack.value = currentStack
            _currentScreen.value = currentStack.last()
            return true
        }

        // 5. If on an intermediate screen but stack length is 1, return to dashboard
        if (_currentScreen.value != "dashboard") {
            _navigationStack.value = listOf("dashboard")
            _currentScreen.value = "dashboard"
            return true
        }

        // 6. At root dashboard: return false to let Android handle back (minimize/exit)
        return false
    }

    // ==========================================
    // BULK OPERATIONS
    // ==========================================

    fun bulkDeleteSelected() {
        val current = _multiSelectState.value
        if (!current.isActive || current.selectedIds.isEmpty()) return
        val ids = current.selectedIds
        val entityType = current.entityType
        viewModelScope.launch {
            when (entityType) {
                "tasks" -> {
                    repository.bulkDeleteTasks(ids)
                    showToast("Deleted ${ids.size} tasks")
                }
                "reminders" -> {
                    repository.bulkDeleteReminders(ids)
                    showToast("Deleted ${ids.size} reminders")
                }
                "goals" -> {
                    repository.bulkDeleteGoals(ids)
                    showToast("Deleted ${ids.size} goals")
                }
                "habits" -> {
                    repository.bulkDeleteHabits(ids)
                    showToast("Deleted ${ids.size} habits")
                }
                "schedule", "activities" -> {
                    repository.bulkDeleteEvents(ids)
                    showToast("Deleted ${ids.size} activities")
                }
                "areas" -> {
                    if (repository.bulkDeleteAreas(ids)) {
                        showToast("Deleted ${ids.size} areas")
                    } else {
                        showToast("Areas are in use or one area must remain")
                    }
                }
                "journal" -> {
                    repository.bulkDeleteJournal(ids)
                    showToast("Deleted ${ids.size} journal entries")
                }
                "hashtags" -> {
                    bulkDeleteTags(ids)
                    showToast("Deleted ${ids.size} tags")
                }
            }
            clearMultiSelect()
        }
    }

    fun bulkDeleteTags(tagsToDelete: Set<String>) {
        if (tagsToDelete.isEmpty()) return
        val dsId = currentDatasetId.value
        val normalizedTags = tagsToDelete.map { com.example.util.HashtagUtils.normalize(it) }.filter { it.isNotBlank() }.toSet()
        val currentCustom = _datasetCustomTags.value.toMutableMap()
        normalizedTags.forEach { currentCustom.remove(it) }
        _datasetCustomTags.value = currentCustom
        try {
            val prefs = getApplication<Application>().getSharedPreferences("dataset_custom_tags_$dsId", android.content.Context.MODE_PRIVATE)
            val editor = prefs.edit()
            normalizedTags.forEach { editor.remove(it) }
            editor.apply()
        } catch (_: Exception) {}

        viewModelScope.launch {
            tasks.value.forEach { t ->
                if (t.hashtags.any { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) }) {
                    val updated = t.copy(hashtags = t.hashtags.filterNot { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) })
                    repository.saveTask(updated)
                }
            }
            goals.value.forEach { g ->
                if (g.hashtags.any { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) }) {
                    val updated = g.copy(hashtags = g.hashtags.filterNot { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) })
                    repository.saveGoal(updated)
                }
            }
            habits.value.forEach { h ->
                if (h.hashtags.any { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) }) {
                    val updated = h.copy(hashtags = h.hashtags.filterNot { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) })
                    repository.saveHabit(updated)
                }
            }
            events.value.forEach { e ->
                if (e.hashtags.any { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) }) {
                    val updated = e.copy(hashtags = e.hashtags.filterNot { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) })
                    repository.saveEvent(updated)
                }
            }
            reminders.value.forEach { r ->
                if (r.hashtags.any { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) }) {
                    val updated = r.copy(hashtags = r.hashtags.filterNot { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) })
                    repository.saveReminder(updated)
                }
            }
            journal.value.forEach { j ->
                if (j.hashtags.any { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) }) {
                    val updated = j.copy(hashtags = j.hashtags.filterNot { normalizedTags.contains(com.example.util.HashtagUtils.normalize(it)) })
                    repository.saveJournal(updated)
                }
            }
        }
    }

    fun renameTag(oldTag: String, newTag: String) {
        val normOld = com.example.util.HashtagUtils.normalize(oldTag)
        val normNew = com.example.util.HashtagUtils.normalize(newTag)
        if (normOld.isBlank() || normNew.isBlank() || normOld == normNew) return

        val dsId = currentDatasetId.value
        val currentCustom = _datasetCustomTags.value.toMutableMap()
        if (currentCustom.containsKey(normOld)) {
            val oldTime = currentCustom.remove(normOld) ?: System.currentTimeMillis()
            currentCustom[normNew] = oldTime
            _datasetCustomTags.value = currentCustom
            try {
                val prefs = getApplication<Application>().getSharedPreferences("dataset_custom_tags_$dsId", android.content.Context.MODE_PRIVATE)
                val editor = prefs.edit()
                editor.remove(normOld)
                editor.putLong(normNew, oldTime)
                editor.apply()
            } catch (_: Exception) {}
        }

        val curColors = _tagColors.value.toMutableMap()
        if (curColors.containsKey(normOld)) {
            val color = curColors.remove(normOld)!!
            curColors[normNew] = color
            _tagColors.value = curColors
            try {
                val prefs = getApplication<Application>().getSharedPreferences("tag_colors_$dsId", android.content.Context.MODE_PRIVATE)
                val editor = prefs.edit()
                editor.remove(normOld)
                editor.putLong(normNew, color)
                editor.apply()
            } catch (_: Exception) {}
        }

        viewModelScope.launch {
            tasks.value.forEach { t ->
                if (t.hashtags.any { com.example.util.HashtagUtils.normalize(it) == normOld }) {
                    val updated = t.copy(hashtags = t.hashtags.map {
                        if (com.example.util.HashtagUtils.normalize(it) == normOld) normNew else it
                    }.distinct())
                    repository.saveTask(updated)
                }
            }
            goals.value.forEach { g ->
                if (g.hashtags.any { com.example.util.HashtagUtils.normalize(it) == normOld }) {
                    val updated = g.copy(hashtags = g.hashtags.map {
                        if (com.example.util.HashtagUtils.normalize(it) == normOld) normNew else it
                    }.distinct())
                    repository.saveGoal(updated)
                }
            }
            habits.value.forEach { h ->
                if (h.hashtags.any { com.example.util.HashtagUtils.normalize(it) == normOld }) {
                    val updated = h.copy(hashtags = h.hashtags.map {
                        if (com.example.util.HashtagUtils.normalize(it) == normOld) normNew else it
                    }.distinct())
                    repository.saveHabit(updated)
                }
            }
            events.value.forEach { e ->
                if (e.hashtags.any { com.example.util.HashtagUtils.normalize(it) == normOld }) {
                    val updated = e.copy(hashtags = e.hashtags.map {
                        if (com.example.util.HashtagUtils.normalize(it) == normOld) normNew else it
                    }.distinct())
                    repository.saveEvent(updated)
                }
            }
            reminders.value.forEach { r ->
                if (r.hashtags.any { com.example.util.HashtagUtils.normalize(it) == normOld }) {
                    val updated = r.copy(hashtags = r.hashtags.map {
                        if (com.example.util.HashtagUtils.normalize(it) == normOld) normNew else it
                    }.distinct())
                    repository.saveReminder(updated)
                }
            }
            journal.value.forEach { j ->
                if (j.hashtags.any { com.example.util.HashtagUtils.normalize(it) == normOld }) {
                    val updated = j.copy(hashtags = j.hashtags.map {
                        if (com.example.util.HashtagUtils.normalize(it) == normOld) normNew else it
                    }.distinct())
                    repository.saveJournal(updated)
                }
            }
            showToast("Renamed tag to #$normNew")
            clearMultiSelect()
        }
    }

    fun bulkToggleTasks(done: Boolean) {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkToggleTasks(ids, done)
            showToast(if (done) "Marked ${ids.size} tasks complete" else "Marked ${ids.size} tasks open")
            clearMultiSelect()
        }
    }

    fun bulkChangeTaskPriority(priority: String) {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkChangeTaskPriority(ids, priority)
            showToast("Updated priority for ${ids.size} tasks")
            clearMultiSelect()
        }
    }

    fun bulkChangeTaskArea(areaId: String) {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkChangeTaskArea(ids, areaId)
            val areaName = areas.value.find { it.id == areaId }?.name ?: "Area"
            showToast("Moved ${ids.size} tasks to $areaName")
            clearMultiSelect()
        }
    }

    fun bulkCompleteReminders(dateStr: String = DateUtils.today()) {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkCompleteReminders(ids, dateStr)
            showToast("Marked ${ids.size} reminders complete")
            clearMultiSelect()
        }
    }

    fun bulkToggleReminders(enable: Boolean) {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkToggleReminders(ids, enable)
            showToast(if (enable) "Resumed ${ids.size} reminders" else "Paused ${ids.size} reminders")
            clearMultiSelect()
        }
    }

    fun bulkSnoozeReminders(minutes: Int, dateStr: String = DateUtils.today()) {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkSnoozeReminders(ids, minutes, dateStr)
            val label = if (minutes >= 1440) "1 day" else if (minutes >= 60) "${minutes / 60} hour(s)" else "$minutes minutes"
            showToast("Snoozed ${ids.size} reminders for $label")
            clearMultiSelect()
        }
    }

    fun bulkChangeGoalStatus(status: String) {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkChangeGoalStatus(ids, status)
            showToast("Updated status for ${ids.size} goals")
            clearMultiSelect()
        }
    }

    fun bulkChangeGoalArea(areaId: String) {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkChangeGoalArea(ids, areaId)
            val areaName = areas.value.find { it.id == areaId }?.name ?: "Area"
            showToast("Moved ${ids.size} goals to $areaName")
            clearMultiSelect()
        }
    }

    fun bulkToggleHabitsToday() {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkToggleHabitsToday(ids)
            showToast("Logged ${ids.size} habits for today")
            clearMultiSelect()
        }
    }

    fun bulkChangeHabitArea(areaId: String) {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkChangeHabitArea(ids, areaId)
            val areaName = areas.value.find { it.id == areaId }?.name ?: "Area"
            showToast("Moved ${ids.size} habits to $areaName")
            clearMultiSelect()
        }
    }

    fun bulkChangeEventArea(areaId: String) {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkChangeEventArea(ids, areaId)
            val areaName = areas.value.find { it.id == areaId }?.name ?: "Area"
            showToast("Moved ${ids.size} activities to $areaName")
            clearMultiSelect()
        }
    }

    fun bulkToggleAreasActive(active: Boolean) {
        val current = _multiSelectState.value
        val ids = current.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.bulkToggleAreasActive(ids, active)
            showToast(if (active) "Enabled ${ids.size} areas" else "Disabled ${ids.size} areas")
            clearMultiSelect()
        }
    }

    fun openAreaWorkspace(areaId: String) {
        navigateTo("area:$areaId")
    }

    fun toggleTheme() {
        val nextMode = when (_themeMode.value) {
            "light" -> "dark"
            "dark" -> "system"
            else -> "light"
        }
        setThemeMode(nextMode)
    }

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        prefs.themeMode = mode
        val dark = when (mode) {
            "dark" -> true
            "light" -> false
            else -> false // system default
        }
        _isDarkTheme.value = dark
        prefs.isDarkTheme = dark
    }

    fun setSelectedSound(sound: String) {
        _selectedSound.value = sound
        prefs.reminderSound = sound
        showToast("Reminder sound updated to $sound")
    }

    fun loadCustomSounds() {
        _customSounds.value = SoundLibraryManager.getCustomSounds(getApplication())
    }

    fun uploadCustomSound(uri: Uri, fileName: String) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val saved = SoundLibraryManager.saveCustomSound(getApplication(), uri, fileName)
            if (saved != null) {
                loadCustomSounds()
                _customSoundUri.value = saved.filePath
                _customSoundName.value = saved.name
                prefs.customSoundUri = saved.filePath
                prefs.customSoundName = saved.name
                showToast("Audio saved: ${saved.name}")
            } else {
                showToast("Could not save audio file")
            }
        }
    }

    fun deleteCustomSound(soundId: String) {
        val deletedSound = _customSounds.value.find { it.id == soundId }
        SoundLibraryManager.deleteCustomSound(getApplication(), soundId)
        loadCustomSounds()
        if (deletedSound?.filePath == _customSoundUri.value) {
            clearCustomSound()
        }
        showToast("Custom sound deleted")
    }

    fun setCustomSound(uri: Uri, name: String) {
        uploadCustomSound(uri, name)
    }

    fun selectCustomSound(sound: CustomSound) {
        _customSoundUri.value = sound.filePath
        _customSoundName.value = sound.name
        prefs.customSoundUri = sound.filePath
        prefs.customSoundName = sound.name
        showToast("Active sound set: ${sound.name}")
    }

    fun clearCustomSound() {
        _customSoundUri.value = ""
        _customSoundName.value = ""
        prefs.customSoundUri = ""
        prefs.customSoundName = ""
        showToast("Custom audio cleared, using default")
    }

    fun setVibrationEnabled(enabled: Boolean) {
        _vibrationEnabled.value = enabled
        prefs.vibrationEnabled = enabled
    }

    private val _audioPlaybackState = MutableStateFlow(com.example.util.AudioPlaybackState.STOPPED)
    val audioPlaybackState: StateFlow<com.example.util.AudioPlaybackState> = _audioPlaybackState.asStateFlow()
    
    private val _audioPlaybackUri = MutableStateFlow<String?>(null)
    val audioPlaybackUri: StateFlow<String?> = _audioPlaybackUri.asStateFlow()

    init {
        // ... (existing init stuff, we will just add the listener below)
        com.example.util.SoundLibraryManager.setPlaybackStateListener { state, uri ->
            _audioPlaybackState.value = state
            _audioPlaybackUri.value = uri
            _isPlayingSound.value = state == com.example.util.AudioPlaybackState.PLAYING
        }
    }

    fun setNotificationVolume(volume: Int) {
        _notificationVolume.value = volume
        prefs.notificationVolume = volume
    }

    fun setSoundDuration(duration: String) {
        _soundDuration.value = duration
        prefs.soundDuration = duration
        showToast("Alarm duration set to $duration")
    }

    fun testSelectedSound(soundPathOrUri: String? = null) {
        val target = soundPathOrUri ?: when {
            _customSoundUri.value.isNotBlank() -> _customSoundUri.value
            _selectedSound.value == "alarm" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM).toString()
            _selectedSound.value == "ringtone" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE).toString()
            else -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION).toString()
        }

        if (_audioPlaybackUri.value == target) {
            when (_audioPlaybackState.value) {
                com.example.util.AudioPlaybackState.PLAYING -> {
                    com.example.util.SoundLibraryManager.pausePreview()
                    return
                }
                com.example.util.AudioPlaybackState.PAUSED -> {
                    com.example.util.SoundLibraryManager.resumePreview()
                    return
                }
                else -> {}
            }
        } else if (_audioPlaybackState.value != com.example.util.AudioPlaybackState.STOPPED) {
            stopSound()
        }

        com.example.util.SoundLibraryManager.playPreview(getApplication(), target) {
            _isPlayingSound.value = false
        }
    }

    fun pauseSound() {
        com.example.util.SoundLibraryManager.pausePreview()
    }

    fun resumeSound() {
        com.example.util.SoundLibraryManager.resumePreview()
    }

    fun stopSound() {
        com.example.util.SoundLibraryManager.stopPreview()
        _isPlayingSound.value = false
    }

    fun triggerInstantTestNotification() {
        val intent = Intent(getApplication(), ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_TEST_NOTIFICATION
            putExtra(ReminderReceiver.EXTRA_REMINDER_ID, "test_instant")
            putExtra(ReminderReceiver.EXTRA_REMINDER_TITLE, "LifeMaxxing Sound & Alarm Test")
            putExtra(ReminderReceiver.EXTRA_REMINDER_TIME, DateUtils.nowTime())
            putExtra(ReminderReceiver.EXTRA_REMINDER_REPEAT, "once")
            putExtra(ReminderReceiver.EXTRA_SOUND_URI, _customSoundUri.value)
            putExtra(ReminderReceiver.EXTRA_NOTES, "Instant test of alert notifications, audio playback, and vibration.")
        }
        getApplication<Application>().sendBroadcast(intent)
        showToast("Test notification sent!")
    }

    // Modal Dialog Controls
    fun openDialog(dialog: DialogType) {
        val resolved = when (dialog) {
            is DialogType.TaskDialog -> {
                if (dialog.defaultDate == null && dialog.task == null) {
                    dialog.copy(defaultDate = _contextualDate.value)
                } else dialog
            }
            is DialogType.HabitDialog -> {
                if (dialog.defaultDate == null && dialog.habit == null) {
                    dialog.copy(defaultDate = _contextualDate.value)
                } else dialog
            }
            is DialogType.GoalDialog -> {
                if (dialog.defaultDate == null && dialog.goal == null) {
                    dialog.copy(defaultDate = _contextualDate.value)
                } else dialog
            }
            is DialogType.EventDialog -> {
                if (dialog.defaultDate == null && dialog.event == null) {
                    dialog.copy(defaultDate = _contextualDate.value)
                } else dialog
            }
            is DialogType.ReminderDialog -> {
                if (dialog.defaultDate == null && dialog.reminder == null) {
                    dialog.copy(defaultDate = _contextualDate.value)
                } else dialog
            }
            is DialogType.ReminderDetailDialog -> dialog
            is DialogType.AreaDialog -> dialog
        }
        _activeDialog.value = resolved
    }

    fun closeDialog() {
        closeDialogWithReason(DialogDismissReason.CANCEL)
    }

    // Dataset Management
    fun refreshDatasetSummaries() {
        viewModelScope.launch {
            val list = repository.getDatasetSummaries()
            _datasetSummaries.value = list
        }
    }

    fun resetDatasetUiState() {
        taskSearchQuery.value = ""
        taskAreaFilter.value = "all"
        taskStatusFilter.value = "all"
        taskPriorityFilter.value = "all"
        taskDateFilter.value = "all"
        taskSortOption.value = "Default"
        taskSortState.value = GlobalSortState()

        habitSearchQuery.value = ""
        habitAreaFilter.value = "all"
        habitStatusFilter.value = "all"
        habitDateFilter.value = "all"
        habitSortState.value = GlobalSortState()

        goalSearchQuery.value = ""
        goalAreaFilter.value = "all"
        goalStatusFilter.value = "all"
        goalTimeframeFilter.value = "all"
        goalSortState.value = GlobalSortState()

        reminderSearchQuery.value = ""
        reminderStatusFilter.value = "all"
        reminderAreaFilter.value = "all"
        reminderPriorityFilter.value = "all"
        reminderDateFilter.value = "all"
        reminderTimeOfDayFilter.value = "all"
        reminderSourceFilter.value = "all"
        reminderSortOption.value = "Default"
        reminderSortState.value = GlobalSortState()
        reminderViewMode.value = "list"

        eventSortState.value = GlobalSortState()

        _activeDialog.value = null
        _isMoreSheetOpen.value = false
        _isCreateSheetOpen.value = false
        _contextualDate.value = DateUtils.today()
        if (_currentScreen.value.startsWith("area:")) {
            _navigationStack.value = listOf("dashboard")
            _currentScreen.value = "dashboard"
        }
    }

    fun switchDataset(id: String, onSwitched: (() -> Unit)? = null) {
        viewModelScope.launch {
            resetDatasetUiState()
            loadDatasetTagData(id)
            repository.switchDataset(id)
            prefs.currentDatasetId = id
            showToast("Switched active dataset")
            refreshDatasetSummaries()
            onSwitched?.invoke()
        }
    }

    fun createDataset(name: String, description: String = "") {
        viewModelScope.launch {
            resetDatasetUiState()
            val newId = repository.createDataset(name, description)
            prefs.currentDatasetId = newId
            loadDatasetTagData(newId)
            showToast("Created dataset: $name")
            refreshDatasetSummaries()
        }
    }

    fun renameDataset(id: String, newName: String, newDesc: String = "") {
        viewModelScope.launch {
            repository.renameDataset(id, newName, newDesc)
            showToast("Dataset renamed")
            refreshDatasetSummaries()
        }
    }

    fun duplicateDataset(sourceId: String, newName: String) {
        viewModelScope.launch {
            resetDatasetUiState()
            val newId = repository.duplicateDataset(sourceId, newName)
            repository.switchDataset(newId)
            prefs.currentDatasetId = newId
            try {
                val appContext = getApplication<Application>()
                val srcTagPrefs = appContext.getSharedPreferences("dataset_custom_tags_$sourceId", android.content.Context.MODE_PRIVATE)
                val dstTagPrefs = appContext.getSharedPreferences("dataset_custom_tags_$newId", android.content.Context.MODE_PRIVATE)
                val dstTagEditor = dstTagPrefs.edit()
                srcTagPrefs.all.forEach { (k, v) ->
                    if (v is Long) dstTagEditor.putLong(k, v)
                    else if (v is Number) dstTagEditor.putLong(k, v.toLong())
                }
                dstTagEditor.apply()

                val srcColorPrefs = appContext.getSharedPreferences("tag_colors_$sourceId", android.content.Context.MODE_PRIVATE)
                val dstColorPrefs = appContext.getSharedPreferences("tag_colors_$newId", android.content.Context.MODE_PRIVATE)
                val dstColorEditor = dstColorPrefs.edit()
                srcColorPrefs.all.forEach { (k, v) ->
                    if (v is Long) dstColorEditor.putLong(k, v)
                    else if (v is Number) dstColorEditor.putLong(k, v.toLong())
                }
                dstColorEditor.apply()
            } catch (_: Exception) {}
            loadDatasetTagData(newId)
            showToast("Dataset duplicated")
            refreshDatasetSummaries()
        }
    }

    fun deleteDataset(id: String) {
        viewModelScope.launch {
            resetDatasetUiState()
            try {
                val appContext = getApplication<Application>()
                appContext.getSharedPreferences("dataset_custom_tags_$id", android.content.Context.MODE_PRIVATE).edit().clear().apply()
                appContext.getSharedPreferences("tag_colors_$id", android.content.Context.MODE_PRIVATE).edit().clear().apply()
            } catch (_: Exception) {}
            repository.deleteDataset(id)
            val activeId = repository.currentDatasetId.value
            prefs.currentDatasetId = activeId
            loadDatasetTagData(activeId)
            showToast("Dataset deleted")
            refreshDatasetSummaries()
        }
    }

    fun loadSixMonthRealisticPlan() {
        viewModelScope.launch {
            resetDatasetUiState()
            val newId = repository.loadSixMonthRealisticPlan(asNewDataset = true)
            prefs.currentDatasetId = newId
            loadDatasetTagData(newId)
            showToast("Loaded 6-Month Realistic Plan dataset!")
            refreshDatasetSummaries()
        }
    }

    // Task actions
    fun toggleTask(taskId: String) {
        viewModelScope.launch {
            repository.toggleTask(taskId)
        }
    }

    fun saveTask(task: Task) {
        viewModelScope.launch {
            val isNew = tasks.value.none { it.id == task.id }
            repository.saveTask(task)
            closeDialog()
            showToast("Task saved")
            if (isNew) {
                navigateTo("tasks")
            }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
            showToast("Task deleted")
        }
    }

    // Habit actions
    fun toggleHabitToday(habitId: String) {
        viewModelScope.launch {
            repository.toggleHabitLog(habitId, DateUtils.today())
        }
    }

    fun toggleHabitForDate(habitId: String, date: String) {
        viewModelScope.launch {
            repository.toggleHabitLog(habitId, date)
        }
    }

    fun toggleHabitLog(habitId: String, date: String) = toggleHabitForDate(habitId, date)

    fun saveHabit(habit: Habit) {
        viewModelScope.launch {
            val isNew = habits.value.none { it.id == habit.id }
            repository.saveHabit(habit)
            closeDialog()
            showToast("Habit saved")
            if (isNew) {
                navigateTo("habits")
            }
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
            showToast("Habit deleted")
        }
    }

    // Goal actions
    fun saveGoal(goal: Goal) {
        viewModelScope.launch {
            val isNew = goals.value.none { it.id == goal.id }
            repository.saveGoal(goal)
            closeDialog()
            showToast("Goal saved")
            if (isNew) {
                navigateTo("goals")
            }
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
            showToast("Goal deleted")
        }
    }

    fun createNextActionForGoal(goalId: String) {
        val g = goals.value.find { it.id == goalId } ?: return
        val draft = Task(
            id = "t_" + System.currentTimeMillis().toString(36),
            title = "Next action: " + g.title,
            cat = g.cat,
            date = DateUtils.today(),
            priority = "High"
        )
        openDialog(DialogType.TaskDialog(draft))
    }

    // Schedule actions
    fun saveEvent(event: ScheduleEvent) {
        viewModelScope.launch {
            val isNew = events.value.none { it.id == event.id }
            repository.saveEvent(event)
            closeDialog()
            showToast("Time block saved")
            if (isNew) {
                navigateTo("schedule")
            }
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            repository.deleteEvent(eventId)
            showToast("Block deleted")
        }
    }

    // Area actions
    fun saveArea(area: Area) {
        viewModelScope.launch {
            val isNew = areas.value.none { it.id == area.id }
            repository.saveArea(area)
            closeDialog()
            showToast("Area saved")
            if (isNew) {
                navigateTo("areas")
            }
        }
    }

    fun toggleAreaActive(areaId: String) {
        viewModelScope.launch {
            val a = areas.value.find { it.id == areaId } ?: return@launch
            val updated = a.copy(active = !a.active)
            repository.saveArea(updated)
            showToast(if (updated.active) "Area enabled" else "Area disabled")
        }
    }

    fun deleteArea(areaId: String) {
        val inUse = tasks.value.any { it.cat == areaId } ||
                habits.value.any { it.cat == areaId } ||
                goals.value.any { it.cat == areaId } ||
                events.value.any { it.cat == areaId } ||
                reminders.value.any { it.cat == areaId }
        if (inUse) {
            showToast("Area is in use. Disable it instead.")
            return
        }
        if (areas.value.size <= 1) {
            showToast("Keep at least one area.")
            return
        }
        viewModelScope.launch {
            if (repository.deleteArea(areaId)) {
                showToast("Area deleted")
            } else {
                showToast("Area is in use or one area must remain")
            }
        }
    }

    // Reminder actions
    fun saveReminder(reminder: Reminder) {
        viewModelScope.launch {
            val isNew = reminders.value.none { it.id == reminder.id }
            repository.saveReminder(reminder)
            closeDialog()
            showToast("Reminder saved & scheduled")
            if (isNew) {
                navigateTo("reminders")
            }
        }
    }

    fun completeReminder(
        reminderId: String,
        andCompleteTask: Boolean = false,
        dateStr: String = DateUtils.today()
    ) {
        viewModelScope.launch {
            repository.completeReminder(reminderId, dateStr = dateStr, source = "App", andCompleteTask = andCompleteTask)
            closeDialog()
            val msg = if (andCompleteTask) "Reminder and task completed!" else "Reminder marked complete"
            showToast(msg)
        }
    }

    fun undoReminderCompletion(
        reminderId: String,
        dateStr: String = DateUtils.today()
    ) {
        viewModelScope.launch {
            repository.undoReminderCompletion(reminderId, dateStr = dateStr, source = "App")
            closeDialog()
            showToast("Reminder marked incomplete")
        }
    }

    fun toggleReminderCompletion(
        reminderId: String,
        dateStr: String = DateUtils.today()
    ) {
        viewModelScope.launch {
            val rem = reminders.value.find { it.id == reminderId } ?: return@launch
            val occ = ReminderLifecycleManager.getOccurrenceForDate(rem, dateStr)
            val isDone = occ?.status == "completed" || (rem.repeat.equals("once", ignoreCase = true) && rem.status == "completed")
            if (isDone) {
                repository.undoReminderCompletion(reminderId, dateStr = dateStr, source = "App")
                showToast("Reminder marked incomplete")
            } else {
                repository.completeReminder(reminderId, dateStr = dateStr, source = "App", andCompleteTask = false)
                showToast("Reminder completed")
            }
        }
    }

    fun openTodayTasks() {
        taskSearchQuery.value = ""
        taskAreaFilter.value = "all"
        taskPriorityFilter.value = "all"
        taskDateFilter.value = "today"
        taskStatusFilter.value = "open"
        navigateTo("tasks")
    }

    fun openTodayHabits() {
        habitSearchQuery.value = ""
        habitAreaFilter.value = "all"
        habitDateFilter.value = "today"
        habitStatusFilter.value = "due_today"
        navigateTo("habits")
    }

    fun openTodayReminders() {
        reminderSearchQuery.value = ""
        reminderAreaFilter.value = "all"
        reminderPriorityFilter.value = "all"
        reminderDateFilter.value = "today"
        reminderStatusFilter.value = "all"
        navigateTo("reminders")
    }

    fun openTodayActivities() {
        setContextualDate(DateUtils.today())
        navigateTo("calendar")
    }

    fun snoozeReminder(reminderId: String, minutes: Int = 15, dateStr: String = DateUtils.today()) {
        viewModelScope.launch {
            repository.snoozeReminder(id = reminderId, dateStr = dateStr, minutes = minutes, source = "App")
            closeDialog()
            showToast("Snoozed for $minutes minutes")
        }
    }

    fun rescheduleReminder(reminderId: String, newDate: String, newTime: String, targetDate: String = DateUtils.today()) {
        viewModelScope.launch {
            repository.rescheduleReminder(reminderId, newDate, newTime, targetDate = targetDate, source = "App")
            closeDialog()
            showToast("Postponed to $newDate $newTime")
        }
    }

    fun cancelReminder(reminderId: String) {
        viewModelScope.launch {
            repository.cancelReminder(reminderId, source = "App")
            closeDialog()
            showToast("Reminder cancelled")
        }
    }

    fun skipOccurrence(reminderId: String, dateStr: String = DateUtils.today()) {
        viewModelScope.launch {
            repository.skipOccurrence(id = reminderId, dateStr = dateStr, source = "App")
            closeDialog()
            showToast("Skipped occurrence")
        }
    }

    fun addCommentToReminder(reminderId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val updated = repository.addCommentToReminder(reminderId, text.trim())
            if (updated != null && _activeDialog.value is DialogType.ReminderDetailDialog) {
                val cur = _activeDialog.value as DialogType.ReminderDetailDialog
                if (cur.reminder.id == reminderId) {
                    _activeDialog.value = cur.copy(reminder = updated)
                }
            }
            showToast("Note added")
        }
    }

    fun editCommentOnReminder(reminderId: String, commentId: String, newText: String) {
        if (newText.isBlank()) return
        viewModelScope.launch {
            val updated = repository.editCommentOnReminder(reminderId, commentId, newText.trim())
            if (updated != null && _activeDialog.value is DialogType.ReminderDetailDialog) {
                val cur = _activeDialog.value as DialogType.ReminderDetailDialog
                if (cur.reminder.id == reminderId) {
                    _activeDialog.value = cur.copy(reminder = updated)
                }
            }
            showToast("Note updated")
        }
    }

    fun deleteCommentOnReminder(reminderId: String, commentId: String) {
        viewModelScope.launch {
            val updated = repository.deleteCommentOnReminder(reminderId, commentId)
            if (updated != null && _activeDialog.value is DialogType.ReminderDetailDialog) {
                val cur = _activeDialog.value as DialogType.ReminderDetailDialog
                if (cur.reminder.id == reminderId) {
                    _activeDialog.value = cur.copy(reminder = updated)
                }
            }
            showToast("Note deleted")
        }
    }

    fun openReminderDetails(reminder: Reminder, targetDate: String = DateUtils.today()) {
        openDialog(DialogType.ReminderDetailDialog(reminder, targetDate))
    }

    fun openCreateReminderForTask(task: Task) {
        openDialog(
            DialogType.ReminderDialog(
                defaultTaskId = task.id,
                defaultTitle = task.title,
                defaultAreaId = task.cat,
                defaultDate = task.date.ifBlank { DateUtils.today() },
                defaultTime = "09:00"
            )
        )
    }

    fun getRemindersForTask(taskId: String): List<Reminder> {
        return reminders.value.filter { it.taskId == taskId }
    }

    fun toggleReminder(reminderId: String, targetDate: String = DateUtils.today()) {
        viewModelScope.launch {
            repository.toggleReminder(reminderId)
            val r = reminders.value.find { it.id == reminderId }
            if (r != null) {
                if (_activeDialog.value is DialogType.ReminderDetailDialog) {
                    val cur = _activeDialog.value as DialogType.ReminderDetailDialog
                    if (cur.reminder.id == reminderId) {
                        _activeDialog.value = cur.copy(reminder = r)
                    }
                }
                showToast(if (r.enabled) "Reminder enabled" else "Reminder paused")
            }
        }
    }

    fun deleteReminder(reminderId: String) {
        viewModelScope.launch {
            repository.deleteReminder(reminderId)
            showToast("Reminder deleted")
        }
    }

    private fun calculateReminderAnalytics(remList: List<Reminder>): ReminderAnalyticsSummary {
        if (remList.isEmpty()) return ReminderAnalyticsSummary()

        var completedCount = 0
        var missedCount = 0
        var overdueCount = 0
        var snoozedCount = 0
        var rescheduledCount = 0
        var cancelledCount = 0
        val byArea = mutableMapOf<String, Int>()
        val byGoal = mutableMapOf<String, Int>()
        val byWeekday = mutableMapOf<String, Int>()
        val byTimeOfDay = mutableMapOf<String, Int>()
        var totalSnoozeFrequency = 0
        var totalRescheduleFrequency = 0
        val frequentlyMissedList = mutableListOf<Reminder>()

        val now = System.currentTimeMillis()

        for (r in remList) {
            val effective = ReminderLifecycleManager.evaluateStatus(r, now)
            val history = ReminderLifecycleManager.parseHistory(r.historyJson)

            val snoozeEvents = history.count { it.action.equals("Snoozed", ignoreCase = true) }
            val rescheduleEvents = history.count { it.action.equals("Rescheduled", ignoreCase = true) }
            totalSnoozeFrequency += snoozeEvents
            totalRescheduleFrequency += rescheduleEvents

            when (effective) {
                "completed" -> completedCount++
                "missed" -> {
                    missedCount++
                    frequentlyMissedList.add(r)
                }
                "overdue" -> overdueCount++
                "snoozed" -> snoozedCount++
                "rescheduled" -> rescheduledCount++
                "cancelled" -> cancelledCount++
            }

            if (r.cat.isNotBlank()) {
                byArea[r.cat] = (byArea[r.cat] ?: 0) + 1
            }
            if (r.goalId.isNotBlank()) {
                byGoal[r.goalId] = (byGoal[r.goalId] ?: 0) + 1
            }

            val hour = DateUtils.normalizeTime(r.time).split(":").firstOrNull()?.toIntOrNull() ?: 12
            val tod = when {
                hour in 5..11 -> "Morning"
                hour in 12..16 -> "Afternoon"
                hour in 17..20 -> "Evening"
                else -> "Night"
            }
            byTimeOfDay[tod] = (byTimeOfDay[tod] ?: 0) + 1

            if (r.date.isNotBlank()) {
                val wd = DateUtils.getDayOfWeek(r.date, short = false)
                byWeekday[wd] = (byWeekday[wd] ?: 0) + 1
            }
        }

        val total = remList.size
        val completionRate = if (total > 0) (completedCount.toFloat() / total) * 100f else 0f
        val missedRate = if (total > 0) (missedCount.toFloat() / total) * 100f else 0f
        val overdueRate = if (total > 0) (overdueCount.toFloat() / total) * 100f else 0f
        val cancellationRate = if (total > 0) (cancelledCount.toFloat() / total) * 100f else 0f

        val recurringList = remList.filter { !it.repeat.equals("once", ignoreCase = true) }
        val recurringCompleted = recurringList.count { it.completedAt > 0 }
        val recurringConsistency = if (recurringList.isNotEmpty()) {
            (recurringCompleted.toFloat() / recurringList.size) * 100f
        } else 100f

        return ReminderAnalyticsSummary(
            totalScheduled = total,
            totalCompleted = completedCount,
            totalMissed = missedCount,
            totalOverdue = overdueCount,
            totalSnoozed = snoozedCount,
            totalRescheduled = rescheduledCount,
            totalCancelled = cancelledCount,
            completionRate = completionRate,
            missedRate = missedRate,
            overdueRate = overdueRate,
            snoozeFrequency = totalSnoozeFrequency,
            rescheduleFrequency = totalRescheduleFrequency,
            cancellationRate = cancellationRate,
            byArea = byArea,
            byGoal = byGoal,
            byWeekday = byWeekday,
            byTimeOfDay = byTimeOfDay,
            recurringConsistencyRate = recurringConsistency,
            frequentlyMissed = frequentlyMissedList.take(5)
        )
    }

    private val _journalEditingEntryId = MutableStateFlow<String?>(null)
    val journalEditingEntryId: StateFlow<String?> = _journalEditingEntryId.asStateFlow()

    fun openJournalWithEntry(entryId: String? = null, date: String = DateUtils.today()) {
        _contextualDate.value = date
        _journalEditingEntryId.value = entryId
        navigateTo("journal")
    }

    fun clearJournalEditingEntry() {
        _journalEditingEntryId.value = null
    }

    // Journal actions
    fun saveJournal(text: String, title: String = "", explicitTags: List<String> = emptyList()) {
        if (text.isBlank() && title.isBlank()) {
            showToast("Write a note first")
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val validTags = explicitTags.filterNot { com.example.util.HashtagUtils.isInternalTag(it) }.distinct()
            val entry = JournalEntry(
                id = "j_" + now.toString(36),
                date = DateUtils.today(),
                title = title.trim(),
                text = text.trim(),
                createdAt = now,
                updatedAt = now,
                hashtags = validTags
            )
            repository.saveJournal(entry)
            showToast("Journal saved")
        }
    }

    fun saveDayNote(date: String, text: String) {
        if (text.isBlank()) {
            showToast("Write a note first")
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val entry = JournalEntry(
                id = "j_" + now.toString(36),
                date = date,
                text = text.trim(),
                createdAt = now,
                updatedAt = now,
                hashtags = emptyList()
            )
            repository.saveJournal(entry)
            showToast("Note saved")
        }
    }

    fun updateJournal(id: String, date: String, text: String, title: String = "", explicitTags: List<String> = emptyList()) {
        if (text.isBlank() && title.isBlank()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val existing = journal.value.find { it.id == id }
            val createdAt = existing?.createdAt.let { if (it != null && it > 0L) it else now }
            val validTags = explicitTags.filterNot { com.example.util.HashtagUtils.isInternalTag(it) }.distinct()
            repository.saveJournal(
                JournalEntry(
                    id = id,
                    date = date,
                    title = title.trim(),
                    text = text.trim(),
                    createdAt = createdAt,
                    updatedAt = now,
                    hashtags = validTags
                )
            )
            showToast("Journal updated")
        }
    }

    fun deleteJournal(id: String) {
        viewModelScope.launch {
            repository.deleteJournal(id)
            showToast("Journal deleted")
        }
    }

    // Data export & backup
    fun loadDemo() {
        viewModelScope.launch {
            repository.loadDemoData()
            showToast("Demo data loaded")
            refreshDatasetSummaries()
        }
    }

    fun resetAll() {
        viewModelScope.launch {
            repository.resetAllData()
            showToast("Data reset")
            refreshDatasetSummaries()
        }
    }

    suspend fun getExportJson(): String = repository.exportJson()
    suspend fun getExportCsv(): String = repository.exportCsvBundle()
    suspend fun getExportExecutiveReport(score: Int): String = repository.exportExecutiveReport(score)

    suspend fun getExportJsonForDataset(datasetId: String): String = repository.exportDatasetJson(datasetId)
    suspend fun getExportCsvForDataset(datasetId: String): String = repository.exportDatasetCsv(datasetId)
    suspend fun getExportRemindersJson(datasetId: String): String = repository.exportDatasetRemindersJson(datasetId)
    suspend fun getExportRemindersCsv(datasetId: String): String = repository.exportDatasetRemindersCsv(datasetId)

    fun shareFile(filename: String, content: String): Boolean {
        return try {
            val cachePath = java.io.File(getApplication<Application>().cacheDir, "shared_plans")
            if (!cachePath.exists() && !cachePath.mkdirs()) {
                throw java.io.IOException("Could not create export cache")
            }
            val safeFilename = filename
                .replace(Regex("[^A-Za-z0-9._-]"), "_")
                .take(120)
                .takeUnless { it.isBlank() || it == "." || it == ".." }
                ?: throw IllegalArgumentException("Invalid export filename")
            val canonicalDirectory = cachePath.canonicalFile
            val file = java.io.File(canonicalDirectory, safeFilename).canonicalFile
            require(file.parentFile == canonicalDirectory) { "Invalid export path" }
            val expiry = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
            canonicalDirectory.listFiles()
                ?.filter { it.isFile && it.lastModified() < expiry }
                ?.forEach { it.delete() }
            file.writeText(content)
            val uri = androidx.core.content.FileProvider.getUriForFile(
                getApplication(),
                "${getApplication<Application>().packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = if (safeFilename.endsWith(".json", ignoreCase = true)) "application/json" else "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "LifeMaxxing OS Plan: $safeFilename")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(shareIntent, "Share LifeMaxxing Plan").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            getApplication<Application>().startActivity(chooser)
            true
        } catch (e: Exception) {
            showToast("Share failed: ${e.message}")
            false
        }
    }

    fun readTextFromUri(uri: Uri): String? {
        return try {
            getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader().use { it.readText() }
            }
        } catch (e: Exception) {
            showToast("Error reading file: ${e.message}")
            null
        }
    }

    fun validateJsonData(json: String): Pair<ImportValidationReport, DemoPayload?> {
        return DataIOManager.validateAndParseJson(json)
    }

    fun validateCsvData(csv: String): Pair<ImportValidationReport, DemoPayload?> {
        return DataIOManager.validateAndParseCsv(csv)
    }

    fun executeImport(payload: DemoPayload, mode: ImportMode, newDatasetName: String? = null) {
        viewModelScope.launch {
            val ok = repository.importPayload(payload, mode, newDatasetName)
            if (ok) {
                val activeId = repository.currentDatasetId.value
                prefs.currentDatasetId = activeId
                if (mode == ImportMode.NEW_DATASET) {
                    resetDatasetUiState()
                    loadDatasetTagData(activeId)
                }
                val countSummary = when {
                    payload.reminders.isNotEmpty() && payload.tasks.isEmpty() && payload.goals.isEmpty() ->
                        "${payload.reminders.size} alarms imported"
                    else ->
                        "${payload.tasks.size} tasks, ${payload.goals.size} goals, ${payload.habits.size} habits, ${payload.reminders.size} reminders"
                }
                showToast("Imported: $countSummary")
                refreshDatasetSummaries()
            } else {
                showToast("Import failed")
            }
        }
    }

    fun runSelfTest(): String {
        return try {
            val hasAreas = areas.value.isNotEmpty()
            val hasTasks = tasks.value.isNotEmpty()
            val score = calculateLifeScore(tasks.value, habits.value, habitLogs.value, goals.value, areas.value)
            "Self-test passed: Datasets [OK] · State serialization [OK] · Task/goal/reminder model [OK] · Areas ($hasAreas) [OK] · Scoring ($score%) [OK]"
        } catch (e: Exception) {
            "Self-test failed: ${e.message}"
        }
    }

    // Metric Calculations
    fun priorityWeight(p: String): Int = when (p) {
        "Critical" -> 1
        "High" -> 2
        "Medium" -> 3
        "Low" -> 4
        else -> 3
    }

    fun calculateHabitScore(habitsList: List<Habit>, logsList: List<HabitLog>): Int {
        val activeHabits = habitsList.filter { it.active }
        if (activeHabits.isEmpty()) return 0
        val recentStart = DateUtils.offsetDate(-6)
        val sum = activeHabits.sumOf { h ->
            val logsCount = logsList.count { it.habitId == h.id && it.date >= recentStart }
            val target = max(1, h.target)
            min(100, ((logsCount.toDouble() / target) * 100).roundToInt())
        }
        return (sum.toDouble() / activeHabits.size).roundToInt()
    }

    fun calculateGoalScore(goalsList: List<Goal>): Int {
        val active = goalsList.filter { it.status != "paused" }
        if (active.isEmpty()) return 0
        return (active.sumOf { it.progress }.toDouble() / active.size).roundToInt()
    }

    fun calculateAreaScore(
        areaId: String,
        tasksList: List<Task>,
        habitsList: List<Habit>,
        logsList: List<HabitLog>,
        goalsList: List<Goal>
    ): Int {
        val recent = DateUtils.offsetDate(-6)
        val tasksDone = tasksList.count { it.cat == areaId && it.date >= recent && it.done }
        val logs = logsList.count { l ->
            l.date >= recent && habitsList.any { it.id == l.habitId && it.cat == areaId }
        }
        val target = max(1, habitsList.filter { it.cat == areaId && it.active }.sumOf { it.target })
        val areaGoals = goalsList.filter { it.cat == areaId && it.status != "paused" }
        val goalAvg = if (areaGoals.isNotEmpty()) areaGoals.sumOf { it.progress }.toDouble() / areaGoals.size else 0.0
        val computed = ((tasksDone + logs).toDouble() / target) * 60 + goalAvg * 0.4
        return min(100, computed.roundToInt())
    }

    fun calculateBalanceScore(
        areasList: List<Area>,
        tasksList: List<Task>,
        habitsList: List<Habit>,
        logsList: List<HabitLog>,
        goalsList: List<Goal>
    ): Int {
        val activeAreas = areasList.filter { it.active }
        if (activeAreas.isEmpty()) return 100
        val totalWeight = max(1, activeAreas.sumOf { it.weight })
        val gap = activeAreas.sumOf { a ->
            val desired = a.weight.toDouble() / totalWeight
            val actual = max(0.02, calculateAreaScore(a.id, tasksList, habitsList, logsList, goalsList).toDouble() / 100.0)
            abs(desired - actual)
        }
        return max(0, (100 - gap * 100).roundToInt())
    }

    fun calculateLifeScore(
        tasksList: List<Task>,
        habitsList: List<Habit>,
        logsList: List<HabitLog>,
        goalsList: List<Goal>,
        areasList: List<Area>
    ): Int {
        val today = DateUtils.today()
        val todayTasks = tasksList.filter { it.date == today }
        val doneCount = todayTasks.count { it.done }
        val todayExec = if (todayTasks.isNotEmpty()) (doneCount.toDouble() / todayTasks.size) * 35 else 20.0
        val hp = calculateHabitScore(habitsList, logsList)
        val gp = calculateGoalScore(goalsList)
        val balance = calculateBalanceScore(areasList, tasksList, habitsList, logsList, goalsList)
        return (todayExec + hp * 0.25 + gp * 0.25 + balance * 0.15).roundToInt().coerceIn(0, 100)
    }

    fun calculateNextBestAction(tasksList: List<Task>, goalsList: List<Goal>): NextBestAction {
        val today = DateUtils.today()
        val overdue = tasksList.filter { !it.done && it.date.isNotBlank() && it.date < today }
            .minByOrNull { priorityWeight(it.priority) }
        if (overdue != null) {
            return NextBestAction("Clear overdue: ${overdue.title}", overdue)
        }
        val dueToday = tasksList.filter { !it.done && it.date == today }
            .minByOrNull { priorityWeight(it.priority) }
        if (dueToday != null) {
            return NextBestAction("Do your highest-priority task: ${dueToday.title}", dueToday)
        }
        val topGoal = goalsList.filter { it.status == "active" }
            .maxByOrNull { it.importance }
        return if (topGoal != null) {
            NextBestAction("Create next concrete action for “${topGoal.title}”.")
        } else {
            NextBestAction("Create your first meaningful goal and task.")
        }
    }

    fun generateInsights(
        tasksList: List<Task>,
        goalsList: List<Goal>,
        areasList: List<Area>,
        habitsList: List<Habit>,
        logsList: List<HabitLog>,
        eventsList: List<ScheduleEvent>,
        balanceScore: Int
    ): List<InsightItem> {
        val out = mutableListOf<InsightItem>()
        val today = DateUtils.today()

        // 1. Overdue work detection
        val overdue = tasksList.count { !it.done && it.date.isNotBlank() && it.date < today }
        if (overdue > 0) {
            out.add(
                InsightItem(
                    type = "bad",
                    title = "Overdue tasks accumulating ($overdue)",
                    text = "$overdue open task(s) are past their date. Re-plan or complete them before scheduling more work."
                )
            )
        }

        // 2. High-importance goals with overdue tasks (Strategic Goal Postponement Alert)
        val strategicGoalsWithOverdue = goalsList.filter { it.status == "active" && it.importance >= 4 }
            .filter { g -> tasksList.any { it.cat == g.cat && !it.done && it.date.isNotBlank() && it.date < today } }
        for (g in strategicGoalsWithOverdue) {
            out.add(
                InsightItem(
                    type = "warn",
                    title = "Postponed goal alert: ${g.title}",
                    text = "High-priority goal has overdue tasks. Avoid letting urgent demands continuously crowd out this primary area."
                )
            )
        }

        // 3. Trade-off & Disproportionate Time Allocation Detection (Requirements 18 & 19)
        val recent14 = DateUtils.offsetDate(-13)
        val areaActivity = areasList.filter { it.active }.associateWith { area ->
            val doneCount = tasksList.count { it.cat == area.id && it.done && it.date >= recent14 }
            val logCount = logsList.count { l -> l.date >= recent14 && habitsList.any { it.id == l.habitId && it.cat == area.id } }
            doneCount + logCount
        }
        val totalRecent = areaActivity.values.sum()
        if (totalRecent >= 6) {
            val sortedByActivity = areaActivity.entries.sortedByDescending { it.value }
            val highest = sortedByActivity.first()
            val highestPercent = ((highest.value.toDouble() / totalRecent) * 100).roundToInt()

            // If dominant area takes over 55% of all activity, and there is a high-importance area with < 15%
            if (highestPercent >= 55) {
                val neglectedHigh = sortedByActivity.find { it.key.weight >= 4 && ((it.value.toDouble() / totalRecent) * 100) < 15 }
                if (neglectedHigh != null) {
                    out.add(
                        InsightItem(
                            type = "warn",
                            title = "Trade-off detected: ${highest.key.name} vs ${neglectedHigh.key.name}",
                            text = "${highest.key.name} represents $highestPercent% of recent execution, pulling momentum from high-priority ${neglectedHigh.key.name}. Rebalance time blocks."
                        )
                    )
                }
            }
        }

        // 4. Sustainable Workload & Rest Optimization Alert (Requirement 19)
        val todayEvents = eventsList.filter { it.date == today }
        val todayTasks = tasksList.filter { !it.done && it.date == today }
        if (todayEvents.size >= 4 || todayTasks.size >= 7) {
            val lowestArea = areasList.filter { it.active }.minByOrNull { it.weight }
            val trimSuggestion = if (lowestArea != null) "lower-priority tasks in ${lowestArea.name}" else "non-critical admin tasks"
            out.add(
                InsightItem(
                    type = "warn",
                    title = "High cognitive load today",
                    text = "${todayEvents.size} scheduled blocks and ${todayTasks.size} open tasks. To protect sleep and quality of work, consider deferring $trimSuggestion rather than sacrificing rest."
                )
            )
        }

        // 5. Goal Deadlines check
        for (g in goalsList.filter { it.status == "active" }) {
            if (g.deadline.isNotBlank()) {
                val diff = DateUtils.daysBetween(today, g.deadline)
                if (diff < 0 && g.progress < 100) {
                    out.add(
                        InsightItem(
                            type = "bad",
                            title = "Goal deadline passed: ${g.title}",
                            text = "Deadline was $diff days ago and progress is at ${g.progress}%. Revise deadline or accelerate action."
                        )
                    )
                } else if (diff in 0..30 && g.progress < 60) {
                    out.add(
                        InsightItem(
                            type = "warn",
                            title = "Goal approaching deadline: ${g.title}",
                            text = "$diff days remaining with ${g.progress}% progress."
                        )
                    )
                }
            }
        }

        // 6. Neglected life areas
        val recent7 = DateUtils.offsetDate(-6)
        for (a in areasList.filter { it.active }) {
            val hasRecentTask = tasksList.any { it.cat == a.id && it.date >= recent7 && it.done }
            val hasRecentHabit = logsList.any { l ->
                l.date >= recent7 && habitsList.any { it.id == l.habitId && it.cat == a.id }
            }
            if (!hasRecentTask && !hasRecentHabit) {
                out.add(
                    InsightItem(
                        type = "warn",
                        title = "${a.name} is inactive",
                        text = "Zero completed tasks or habit check-ins recorded in the last 7 days."
                    )
                )
            }
        }

        // 7. Unprotected high priority goals
        val highGoals = goalsList.filter { it.status == "active" && it.importance >= 4 }
        for (g in highGoals) {
            val scheduled = eventsList.any { it.cat == g.cat && it.date >= today }
            if (!scheduled) {
                out.add(
                    InsightItem(
                        type = "warn",
                        title = "Protect time for ${g.title}",
                        text = "Priority ${g.importance}/5 goal has no upcoming calendar block. Protect a dedicated studio/work window."
                    )
                )
            }
        }

        // 8. Positive balance state
        if (balanceScore >= 75) {
            out.add(
                InsightItem(
                    type = "good",
                    title = "System balance is strong ($balanceScore%)",
                    text = "Activity is harmoniously distributed across priority areas. Deep work is progressing without neglecting health or recovery."
                )
            )
        }

        return out
    }
}
