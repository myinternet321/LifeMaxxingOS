package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.annotation.SuppressLint
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.GlobalScreenTransitions
import com.example.ui.components.AreaDialog
import com.example.ui.components.ContextualMultiSelectActionBar
import com.example.ui.components.CreateBottomSheet
import com.example.ui.components.EventDialog
import com.example.ui.components.GoalDialog
import com.example.ui.components.HabitDialog
import com.example.ui.components.LifeMaxxingBottomNav
import com.example.ui.components.LifeMaxxingNavigationRail
import com.example.ui.components.LifeMaxxingHeader
import com.example.ui.components.MoreBottomSheet
import com.example.ui.components.MultiSelectState
import com.example.ui.components.ReminderDetailDialog
import com.example.ui.components.ReminderDialog
import com.example.ui.components.TaskDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AreaWorkspaceScreen
import com.example.ui.screens.AreasScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DataScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.HashtagsScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.RemindersScreen
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import android.app.Activity
import androidx.compose.runtime.SideEffect
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.LifeMaxxingTheme
import com.example.ui.viewmodel.DialogDismissReason
import com.example.ui.viewmodel.DialogType
import com.example.ui.viewmodel.LifeMaxxingViewModel
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val navTarget = intent.getStringExtra("navigate_to")
        val notificationDatasetId = intent.getStringExtra(com.example.receiver.ReminderReceiver.EXTRA_DATASET_ID)

        setContent {
            val viewModel: LifeMaxxingViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsState()
            val is24HourFormat by viewModel.is24HourFormat.collectAsState()
            val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> systemDark
            }

            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as Activity).window
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        window.isNavigationBarContrastEnforced = false
                    }
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    insetsController.isAppearanceLightStatusBars = !darkTheme
                    insetsController.isAppearanceLightNavigationBars = !darkTheme
                }
            }

            LaunchedEffect(navTarget, notificationDatasetId) {
                if (!notificationDatasetId.isNullOrBlank()) {
                    viewModel.switchDataset(notificationDatasetId) {
                        if (!navTarget.isNullOrBlank()) viewModel.navigateTo(navTarget)
                    }
                } else if (!navTarget.isNullOrBlank()) {
                    viewModel.navigateTo(navTarget)
                }
            }

            LifeMaxxingTheme(darkTheme = darkTheme) {
                androidx.compose.runtime.CompositionLocalProvider(com.example.ui.theme.LocalIs24HourFormat provides is24HourFormat) {
                    var showLaunchOverlay by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(true) }
                    Box(modifier = Modifier.fillMaxSize()) {
                        LifeMaxxingApp(viewModel = viewModel)
                        com.example.ui.components.LifeMaxxingLaunchOverlay(
                            visible = showLaunchOverlay,
                            onFinished = { showLaunchOverlay = false }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        com.example.receiver.ReminderReceiver.stopAlarmAudio()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (com.example.receiver.ReminderReceiver.isAlarmPlaying()) {
            when (keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP,
                KeyEvent.KEYCODE_VOLUME_DOWN,
                KeyEvent.KEYCODE_VOLUME_MUTE,
                KeyEvent.KEYCODE_POWER,
                KeyEvent.KEYCODE_HEADSETHOOK -> {
                    com.example.receiver.ReminderReceiver.stopAlarmAudio()
                    return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (com.example.receiver.ReminderReceiver.isAlarmPlaying()) {
            when (keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP,
                KeyEvent.KEYCODE_VOLUME_DOWN,
                KeyEvent.KEYCODE_VOLUME_MUTE,
                KeyEvent.KEYCODE_POWER,
                KeyEvent.KEYCODE_HEADSETHOOK -> {
                    com.example.receiver.ReminderReceiver.stopAlarmAudio()
                    return true
                }
            }
        }
        return super.onKeyUp(keyCode, event)
    }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (com.example.receiver.ReminderReceiver.isAlarmPlaying()) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP,
                KeyEvent.KEYCODE_VOLUME_DOWN,
                KeyEvent.KEYCODE_VOLUME_MUTE,
                KeyEvent.KEYCODE_POWER,
                KeyEvent.KEYCODE_HEADSETHOOK -> {
                    com.example.receiver.ReminderReceiver.stopAlarmAudio()
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus && com.example.receiver.ReminderReceiver.isAlarmPlaying()) {
            com.example.receiver.ReminderReceiver.stopAlarmAudio()
        }
    }
}

@Composable
fun LifeMaxxingApp(viewModel: LifeMaxxingViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val navigationStack by viewModel.navigationStack.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val is24HourFormat by viewModel.is24HourFormat.collectAsState()
    val isMoreSheetOpen by viewModel.isMoreSheetOpen.collectAsState()
    val isCreateSheetOpen by viewModel.isCreateSheetOpen.collectAsState()
    val contextualDate by viewModel.contextualDate.collectAsState()
    val activeDialog by viewModel.activeDialog.collectAsState()

    val datasets by viewModel.datasets.collectAsState()
    val datasetSummaries by viewModel.datasetSummaries.collectAsState()
    val currentDatasetId by viewModel.currentDatasetId.collectAsState()

    // Navigation architecture rule: Primary screens do NOT have back buttons.
    // Android system Back button handler: dismiss modals/sheets or pop stack back to Home.
    val isNestedScreen = currentScreen !in LifeMaxxingViewModel.PRIMARY_SCREENS
    val canGoBack = activeDialog != null || isCreateSheetOpen || isMoreSheetOpen || isNestedScreen || (currentScreen != "dashboard")
    BackHandler(enabled = canGoBack) {
        viewModel.handleBackPress()
    }

    val areas by viewModel.areas.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val habitLogs by viewModel.habitLogs.collectAsState()
    val goals by viewModel.goals.collectAsState()
    val events by viewModel.events.collectAsState()
    val reminders by viewModel.reminders.collectAsState()
    val journal by viewModel.journal.collectAsState()
    val availableHashtags by viewModel.allHashtags.collectAsState()

    // Settings state
    val selectedSound by viewModel.selectedSound.collectAsState()
    val customSoundUri by viewModel.customSoundUri.collectAsState()
    val customSoundName by viewModel.customSoundName.collectAsState()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsState()
    val notificationVolume by viewModel.notificationVolume.collectAsState()
    val isPlayingSound by viewModel.isPlayingSound.collectAsState()
    val customSounds by viewModel.customSounds.collectAsState()

    val taskSearch by viewModel.taskSearchQuery.collectAsState()
    val taskAreaFilter by viewModel.taskAreaFilter.collectAsState()
    val taskStatusFilter by viewModel.taskStatusFilter.collectAsState()
    val taskPriorityFilter by viewModel.taskPriorityFilter.collectAsState()
    val taskDateFilter by viewModel.taskDateFilter.collectAsState()
    val taskSortOption by viewModel.taskSortOption.collectAsState()
    val taskSortState by viewModel.taskSortState.collectAsState()
    val filteredTasks by viewModel.filteredTasks.collectAsState()

    // Reminders state
    val filteredReminders by viewModel.filteredReminders.collectAsState()
    val reminderAnalytics by viewModel.reminderAnalytics.collectAsState()
    val reminderSearchQuery by viewModel.reminderSearchQuery.collectAsState()
    val reminderStatusFilter by viewModel.reminderStatusFilter.collectAsState()
    val reminderAreaFilter by viewModel.reminderAreaFilter.collectAsState()
    val reminderPriorityFilter by viewModel.reminderPriorityFilter.collectAsState()
    val reminderDateFilter by viewModel.reminderDateFilter.collectAsState()
    val reminderTimeOfDayFilter by viewModel.reminderTimeOfDayFilter.collectAsState()
    val reminderSourceFilter by viewModel.reminderSourceFilter.collectAsState()
    val reminderSortOption by viewModel.reminderSortOption.collectAsState()
    val reminderSortState by viewModel.reminderSortState.collectAsState()
    val reminderViewMode by viewModel.reminderViewMode.collectAsState()

    val habitSortState by viewModel.habitSortState.collectAsState()
    val goalSortState by viewModel.goalSortState.collectAsState()
    val goalSearch by viewModel.goalSearchQuery.collectAsState()
    val goalAreaFilter by viewModel.goalAreaFilter.collectAsState()
    val goalStatusFilter by viewModel.goalStatusFilter.collectAsState()
    val eventSortState by viewModel.eventSortState.collectAsState()
    val multiSelectState by viewModel.multiSelectState.collectAsState()
    val tagColors by viewModel.tagColors.collectAsState()
    val datasetCustomTags by viewModel.datasetCustomTags.collectAsState()
    val journalEditingEntryId by viewModel.journalEditingEntryId.collectAsState()

    val currentDisplayedIds = remember(currentScreen, multiSelectState.entityType, filteredTasks, habits, goals, events, filteredReminders, journal, areas, availableHashtags) {
        when (multiSelectState.entityType) {
            "tasks" -> filteredTasks.map { it.id }
            "habits" -> habits.map { it.id }
            "goals" -> goals.map { it.id }
            "schedule", "events", "activities" -> events.map { it.id }
            "reminders" -> filteredReminders.map { it.id }
            "journal" -> journal.map { it.id }
            "areas" -> areas.map { it.id }
            "hashtags" -> availableHashtags
            else -> emptyList()
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    var pendingJournalDownloadBytes by remember { mutableStateOf<ByteArray?>(null) }
    val journalSingleSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        val bytes = pendingJournalDownloadBytes
        if (uri != null && bytes != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                viewModel.showToast("Note downloaded")
                viewModel.clearMultiSelect()
            } catch (_: Exception) {
                viewModel.showToast("Failed to save note")
            }
        }
        pendingJournalDownloadBytes = null
    }
    val journalZipSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        val bytes = pendingJournalDownloadBytes
        if (uri != null && bytes != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                viewModel.showToast("Notes exported as ZIP")
                viewModel.clearMultiSelect()
            } catch (_: Exception) {
                viewModel.showToast("Failed to save ZIP")
            }
        }
        pendingJournalDownloadBytes = null
    }

    fun formatJournalNoteMarkdown(entry: com.example.data.model.JournalEntry): String {
        val cleanBody = com.example.ui.screens.getCleanPreviewText(entry.text)
        val safeTitle = entry.title.ifBlank { "Journal Note (${entry.date})" }
        return buildString {
            append("# ").append(safeTitle).append("\n\n")
            append("Date: ").append(entry.date).append("\n\n")
            append(cleanBody).append("\n")
        }
    }

    fun safeNoteFileName(entry: com.example.data.model.JournalEntry, index: Int): String {
        val base = entry.title.ifBlank { "note_${entry.date}" }
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trim('_')
            .take(48)
            .ifBlank { "note_${index + 1}" }
        return "${base}_${entry.date}.md"
    }

    fun buildJournalZipBytes(entries: List<com.example.data.model.JournalEntry>): ByteArray {
        val baos = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(baos).use { zos ->
            val usedNames = mutableSetOf<String>()
            entries.forEachIndexed { idx, entry ->
                var name = safeNoteFileName(entry, idx)
                if (!usedNames.add(name)) {
                    name = name.removeSuffix(".md") + "_${idx + 1}.md"
                    usedNames.add(name)
                }
                zos.putNextEntry(java.util.zip.ZipEntry(name))
                zos.write(formatJournalNoteMarkdown(entry).toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
        }
        return baos.toByteArray()
    }

    val snackbarHostState = remember { SnackbarHostState() }

    // Request notification permission on Android 13+
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            viewModel.showToast("Notification permission is needed for reminders to alert you")
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Calculations
    val habitScore = remember(habits, habitLogs) {
        viewModel.calculateHabitScore(habits, habitLogs)
    }
    val goalScore = remember(goals) {
        viewModel.calculateGoalScore(goals)
    }
    val balanceScore = remember(areas, tasks, habits, habitLogs, goals) {
        viewModel.calculateBalanceScore(areas, tasks, habits, habitLogs, goals)
    }
    val lifeScore = remember(tasks, habits, habitLogs, goals, areas) {
        viewModel.calculateLifeScore(tasks, habits, habitLogs, goals, areas)
    }
    val nextBestAction = remember(tasks, goals) {
        viewModel.calculateNextBestAction(tasks, goals)
    }
    val insights = remember(tasks, goals, areas, habits, habitLogs, events, balanceScore) {
        viewModel.generateInsights(tasks, goals, areas, habits, habitLogs, events, balanceScore)
    }
    val areaScoreCalculator: (String) -> Int = { areaId ->
        viewModel.calculateAreaScore(areaId, tasks, habits, habitLogs, goals)
    }

    val isJournalEditing by viewModel.isJournalEditing.collectAsState()
    val shouldHideBottomNav = activeDialog != null || (currentScreen == "journal" && isJournalEditing)
    val useRail = LocalConfiguration.current.screenWidthDp >= 720

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Main app bottom navigation bar
                androidx.compose.animation.AnimatedVisibility(
                    visible = !shouldHideBottomNav && !multiSelectState.isActive && !useRail,
                    enter = GlobalScreenTransitions.BottomBarEnterTransition,
                    exit = GlobalScreenTransitions.BottomBarExitTransition
                ) {
                    LifeMaxxingBottomNav(
                        currentScreen = currentScreen,
                        onNavigate = { viewModel.navigateTo(it) },
                        onOpenCreate = { viewModel.setCreateSheetOpen(true) }
                    )
                }

                // Contextual Multi-Select Action Bar (replaces bottom nav with smooth continuous transition)
                androidx.compose.animation.AnimatedVisibility(
                    visible = !shouldHideBottomNav && multiSelectState.isActive,
                    enter = GlobalScreenTransitions.BottomBarEnterTransition,
                    exit = GlobalScreenTransitions.BottomBarExitTransition
                ) {
                    ContextualMultiSelectActionBar(
                        state = multiSelectState,
                        areas = areas,
                        allDisplayedIds = currentDisplayedIds,
                        onClear = { viewModel.clearMultiSelect() },
                        onSelectAllToggle = { viewModel.toggleSelectAll(currentDisplayedIds) },
                        onDeleteRequest = { viewModel.bulkDeleteSelected() },
                        onBulkToggleTasks = { viewModel.bulkToggleTasks(it) },
                        onBulkChangeTaskPriority = { viewModel.bulkChangeTaskPriority(it) },
                        onBulkChangeTaskArea = { viewModel.bulkChangeTaskArea(it) },
                        onBulkCompleteReminders = { viewModel.bulkCompleteReminders() },
                        onBulkSnoozeReminders = { viewModel.bulkSnoozeReminders(it) },
                        onBulkToggleReminders = { viewModel.bulkToggleReminders(it) },
                        onBulkChangeGoalStatus = { viewModel.bulkChangeGoalStatus(it) },
                        onBulkChangeGoalArea = { viewModel.bulkChangeGoalArea(it) },
                        onBulkToggleHabitsToday = { viewModel.bulkToggleHabitsToday() },
                        onBulkChangeHabitArea = { viewModel.bulkChangeHabitArea(it) },
                        onBulkChangeEventArea = { viewModel.bulkChangeEventArea(it) },
                        onBulkToggleAreasActive = { viewModel.bulkToggleAreasActive(it) },
                        onBulkChangeTagColor = { tags, color -> viewModel.bulkChangeTagColor(tags, color) },
                        onBulkExportTags = { tags -> viewModel.exportSelectedTags(tags) },
                        onBulkRenameTag = { oldTag, newTag -> viewModel.renameTag(oldTag, newTag) },
                        onBulkDownloadJournal = { selectedIds ->
                            val selectedNotes = journal.filter { it.id in selectedIds }
                            if (selectedNotes.size == 1) {
                                val note = selectedNotes.first()
                                pendingJournalDownloadBytes = formatJournalNoteMarkdown(note).toByteArray(Charsets.UTF_8)
                                journalSingleSaveLauncher.launch(safeNoteFileName(note, 0))
                            } else if (selectedNotes.size > 1) {
                                pendingJournalDownloadBytes = buildJournalZipBytes(selectedNotes)
                                journalZipSaveLauncher.launch("journal_notes_${com.example.data.local.DateUtils.today()}.zip")
                            }
                        },
                        onBulkShareJournal = { selectedIds ->
                            val selectedNotes = journal.filter { it.id in selectedIds }
                            if (selectedNotes.size == 1) {
                                val note = selectedNotes.first()
                                viewModel.shareFile(safeNoteFileName(note, 0), formatJournalNoteMarkdown(note))
                                viewModel.clearMultiSelect()
                            } else if (selectedNotes.size > 1) {
                                try {
                                    val cacheDir = java.io.File(context.cacheDir, "shared_plans").apply { mkdirs() }
                                    val zipName = "journal_notes_${com.example.data.local.DateUtils.today()}.zip"
                                    val zipFile = java.io.File(cacheDir, zipName)
                                    zipFile.writeBytes(buildJournalZipBytes(selectedNotes))
                                    val uri = androidx.core.content.FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        zipFile
                                    )
                                    val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "application/zip"
                                        putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(android.content.Intent.createChooser(shareIntent, "Share notes"))
                                    viewModel.clearMultiSelect()
                                } catch (_: Exception) {
                                    viewModel.showToast("Failed to share notes")
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        val navDirection by viewModel.navDirection.collectAsState()
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            WorkspacePane(
                showRail = useRail && !multiSelectState.isActive && !shouldHideBottomNav,
                currentScreen = currentScreen,
                onNavigate = viewModel::navigateTo,
                onOpenCreate = { viewModel.setCreateSheetOpen(true) },
                innerPadding = innerPadding,
                isEdgeToEdgeContent = currentScreen == "journal" && isJournalEditing
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        GlobalScreenTransitions.getScreenTransitionSpec(this, navDirection)
                    },
                    label = "ScreenTransition",
                    modifier = Modifier.fillMaxSize()
                ) { targetScreen ->
                when {
                    targetScreen == "dashboard" -> {
                        DashboardScreen(
                            tasks = tasks,
                            habits = habits,
                            habitLogs = habitLogs,
                            goals = goals,
                            areas = areas,
                            events = events,
                            reminders = reminders,
                            habitScore = habitScore,
                            goalScore = goalScore,
                            balanceScore = balanceScore,
                            lifeScore = lifeScore,
                            nextBestAction = nextBestAction,
                            insights = insights,
                            areaScoreCalculator = areaScoreCalculator,
                            onNavigate = { viewModel.navigateTo(it) },
                            onOpenArea = { viewModel.openAreaWorkspace(it) },
                            onOpenGoal = { goal -> viewModel.openDialog(DialogType.GoalDialog(goal = goal)) },
                            onOpenReminder = { reminder -> viewModel.openReminderDetails(reminder) },
                            onOpenEvent = { event -> viewModel.openDialog(DialogType.EventDialog(event = event)) },
                            onOpenTask = { task -> viewModel.openDialog(DialogType.TaskDialog(task = task)) },
                            onToggleTask = { viewModel.toggleTask(it) },
                            onToggleHabit = { habitId, date -> viewModel.toggleHabitLog(habitId, date) },
                            onNewTask = { viewModel.openDialog(DialogType.TaskDialog(defaultDate = contextualDate)) },
                            onNewReminder = { viewModel.openDialog(DialogType.ReminderDialog(defaultDate = contextualDate)) },
                            onOpenReminders = { viewModel.openTodayReminders() },
                            onOpenMore = { viewModel.navigateTo("more") },
                            onOpenTodayTasks = { viewModel.openTodayTasks() },
                            onOpenTodayHabits = { viewModel.openTodayHabits() },
                            onOpenTodayReminders = { viewModel.openTodayReminders() },
                            onOpenTodayActivities = { viewModel.openTodayActivities() },
                            onToggleReminder = { viewModel.toggleReminderCompletion(it) }
                        )
                    }

                    targetScreen == "more" -> {
                        MoreScreen(
                            areas = areas,
                            onNavigate = { viewModel.navigateTo(it) },
                            onOpenArea = { viewModel.openAreaWorkspace(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen == "calendar" -> {
                        CalendarScreen(
                            tasks = tasks,
                            habits = habits,
                            habitLogs = habitLogs,
                            events = events,
                            reminders = reminders,
                            areas = areas,
                            journalEntries = journal,
                            goals = goals,
                            contextualDate = contextualDate,
                            onDateSelected = { viewModel.setContextualDate(it) },
                            onToggleTask = { viewModel.toggleTask(it) },
                            onToggleHabitLog = { habitId, date -> viewModel.toggleHabitLog(habitId, date) },
                            onNewTask = { date -> viewModel.openDialog(DialogType.TaskDialog(defaultDate = date)) },
                            onNewHabit = { date -> viewModel.openDialog(DialogType.HabitDialog(defaultDate = date)) },
                            onNewGoal = { date -> viewModel.openDialog(DialogType.GoalDialog(defaultDate = date)) },
                            onNewEvent = { date -> viewModel.openDialog(DialogType.EventDialog(defaultDate = date)) },
                            onNewReminder = { date -> viewModel.openDialog(DialogType.ReminderDialog(defaultDate = date)) },
                            onOpenTask = { task -> viewModel.openDialog(DialogType.TaskDialog(task = task)) },
                            onOpenHabit = { habit -> viewModel.openDialog(DialogType.HabitDialog(habit = habit)) },
                            onOpenGoal = { goal -> viewModel.openDialog(DialogType.GoalDialog(goal = goal)) },
                            onOpenEvent = { event -> viewModel.openDialog(DialogType.EventDialog(event = event)) },
                            onOpenReminder = { reminder, targetDate -> viewModel.openReminderDetails(reminder, targetDate) },
                            onOpenJournal = { noteId, date -> viewModel.openJournalWithEntry(noteId, date) },
                            onSaveDayNote = { date, text -> viewModel.saveDayNote(date, text) },
                            onUpdateJournal = { id, date, text -> viewModel.updateJournal(id, date, text) },
                            onDeleteJournal = { viewModel.deleteJournal(it) },
                            onBack = null
                        )
                    }

                    targetScreen == "tasks" -> {
                        TasksScreen(
                            tasks = tasks,
                            areas = areas,
                            reminders = reminders,
                            searchQuery = taskSearch,
                            onSearchChange = { viewModel.taskSearchQuery.value = it },
                            areaFilter = taskAreaFilter,
                            onAreaFilterChange = { viewModel.taskAreaFilter.value = it },
                            statusFilter = taskStatusFilter,
                            onStatusFilterChange = { viewModel.taskStatusFilter.value = it },
                            priorityFilter = taskPriorityFilter,
                            onPriorityFilterChange = { viewModel.taskPriorityFilter.value = it },
                            dateFilter = taskDateFilter,
                            onDateFilterChange = { viewModel.taskDateFilter.value = it },
                            sortState = taskSortState,
                            onSortStateChange = { viewModel.setTaskSortState(it) },
                            sortOption = taskSortOption,
                            onSortOptionChange = { viewModel.setTaskSortOption(it) },
                            onNewTask = { viewModel.openDialog(DialogType.TaskDialog(defaultDate = contextualDate)) },
                            onEditTask = { viewModel.openDialog(DialogType.TaskDialog(it)) },
                            onToggleTask = { viewModel.toggleTask(it) },
                            onDeleteTask = { viewModel.deleteTask(it) },
                            onAddReminderForTask = { viewModel.openCreateReminderForTask(it) },
                            onOpenReminder = { viewModel.openReminderDetails(it) },
                            multiSelectState = multiSelectState,
                            onStartMultiSelect = { entityType, id -> viewModel.startMultiSelect(entityType, id) },
                            onToggleSelection = { id -> viewModel.toggleSelection(id) },
                            onToggleSelectAll = { displayedIds -> viewModel.toggleSelectAll(displayedIds) },
                            onClearMultiSelect = { viewModel.clearMultiSelect() },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen == "habits" -> {
                        HabitsScreen(
                            habits = habits,
                            habitLogs = habitLogs,
                            areas = areas,
                            sortState = habitSortState,
                            onSortStateChange = { viewModel.setHabitSortState(it) },
                            onNewHabit = { viewModel.openDialog(DialogType.HabitDialog(defaultDate = contextualDate)) },
                            onEditHabit = { viewModel.openDialog(DialogType.HabitDialog(it)) },
                            onToggleHabitToday = { viewModel.toggleHabitToday(it) },
                            onDeleteHabit = { viewModel.deleteHabit(it) },
                            multiSelectState = multiSelectState,
                            onStartMultiSelect = { entityType, id -> viewModel.startMultiSelect(entityType, id) },
                            onToggleSelection = { id -> viewModel.toggleSelection(id) },
                            onToggleSelectAll = { displayedIds -> viewModel.toggleSelectAll(displayedIds) },
                            onClearMultiSelect = { viewModel.clearMultiSelect() },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen == "goals" -> {
                        GoalsScreen(
                            goals = goals,
                            areas = areas,
                            searchQuery = goalSearch,
                            onSearchChange = { viewModel.goalSearchQuery.value = it },
                            areaFilter = goalAreaFilter,
                            onAreaFilterChange = { viewModel.goalAreaFilter.value = it },
                            statusFilter = goalStatusFilter,
                            onStatusFilterChange = { viewModel.goalStatusFilter.value = it },
                            sortState = goalSortState,
                            onSortStateChange = { viewModel.setGoalSortState(it) },
                            onNewGoal = { viewModel.openDialog(DialogType.GoalDialog(defaultDate = contextualDate)) },
                            onEditGoal = { viewModel.openDialog(DialogType.GoalDialog(it)) },
                            onDeleteGoal = { viewModel.deleteGoal(it) },
                            multiSelectState = multiSelectState,
                            onStartMultiSelect = { entityType, id -> viewModel.startMultiSelect(entityType, id) },
                            onToggleSelection = { id -> viewModel.toggleSelection(id) },
                            onToggleSelectAll = { displayedIds -> viewModel.toggleSelectAll(displayedIds) },
                            onClearMultiSelect = { viewModel.clearMultiSelect() },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen == "schedule" -> {
                        ScheduleScreen(
                            events = events,
                            areas = areas,
                            sortState = eventSortState,
                            onSortStateChange = { viewModel.setEventSortState(it) },
                            onNewEvent = { viewModel.openDialog(DialogType.EventDialog(defaultDate = contextualDate)) },
                            onEditEvent = { viewModel.openDialog(DialogType.EventDialog(it)) },
                            onDeleteEvent = { viewModel.deleteEvent(it) },
                            multiSelectState = multiSelectState,
                            onStartMultiSelect = { entityType, id -> viewModel.startMultiSelect(entityType, id) },
                            onToggleSelection = { id -> viewModel.toggleSelection(id) },
                            onToggleSelectAll = { displayedIds -> viewModel.toggleSelectAll(displayedIds) },
                            onClearMultiSelect = { viewModel.clearMultiSelect() },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen == "analytics" -> {
                        AnalyticsScreen(
                            tasks = tasks,
                            habits = habits,
                            habitLogs = habitLogs,
                            goals = goals,
                            areas = areas,
                            events = events,
                            reminders = reminders,
                            journal = journal,
                            balanceScore = balanceScore,
                            areaScoreCalculator = areaScoreCalculator,
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen == "areas" -> {
                        AreasScreen(
                            areas = areas,
                            tasks = tasks,
                            habits = habits,
                            habitLogs = habitLogs,
                            onNewArea = { viewModel.openDialog(DialogType.AreaDialog()) },
                            onEditArea = { viewModel.openDialog(DialogType.AreaDialog(it)) },
                            onToggleAreaActive = { viewModel.toggleAreaActive(it) },
                            onDeleteArea = { viewModel.deleteArea(it) },
                            multiSelectState = multiSelectState,
                            onStartMultiSelect = { entityType, id -> viewModel.startMultiSelect(entityType, id) },
                            onToggleSelection = { id -> viewModel.toggleSelection(id) },
                            onToggleSelectAll = { displayedIds -> viewModel.toggleSelectAll(displayedIds) },
                            onClearMultiSelect = { viewModel.clearMultiSelect() },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen.startsWith("area:") -> {
                        val areaId = targetScreen.removePrefix("area:")
                        AreaWorkspaceScreen(
                            areaId = areaId,
                            areas = areas,
                            tasks = tasks,
                            habits = habits,
                            habitLogs = habitLogs,
                            goals = goals,
                            areaScore = areaScoreCalculator(areaId),
                            onBack = { viewModel.navigateBack() },
                            onNewTaskInArea = { viewModel.openDialog(DialogType.TaskDialog(defaultAreaId = it, defaultDate = contextualDate)) },
                            onToggleTask = { viewModel.toggleTask(it) },
                            onToggleHabitToday = { viewModel.toggleHabitToday(it) },
                            reminders = reminders,
                            events = events,
                            onNavigate = { viewModel.navigateTo(it) },
                            onOpenTask = { viewModel.openDialog(DialogType.TaskDialog(it)) },
                            onOpenHabit = { viewModel.openDialog(DialogType.HabitDialog(it)) },
                            onOpenGoal = { viewModel.openDialog(DialogType.GoalDialog(it)) },
                            onOpenReminder = { viewModel.openDialog(DialogType.ReminderDetailDialog(it)) }
                        )
                    }

                    targetScreen == "journal" -> {
                        JournalScreen(
                            entries = journal,
                            onSaveEntry = { title, text -> viewModel.saveJournal(text = text, title = title) },
                            onUpdateEntry = { id, date, title, text -> viewModel.updateJournal(id = id, date = date, title = title, text = text) },
                            onDeleteEntry = { viewModel.deleteJournal(it) },
                            contextualDate = contextualDate,
                            multiSelectState = multiSelectState,
                            onStartMultiSelect = { entityType, id -> viewModel.startMultiSelect(entityType, id) },
                            onToggleSelection = { id -> viewModel.toggleSelection(id) },
                            onToggleSelectAll = { displayedIds -> viewModel.toggleSelectAll(displayedIds) },
                            onClearMultiSelect = { viewModel.clearMultiSelect() },
                            onEditingStateChange = { viewModel.setJournalEditing(it) },
                            initialEntryId = journalEditingEntryId,
                            onClearInitialEntryId = { viewModel.clearJournalEditingEntry() },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen == "reminders" -> {
                        RemindersScreen(
                            reminders = filteredReminders,
                            allReminders = reminders,
                            tasks = tasks,
                            goals = goals,
                            areas = areas,
                            analytics = reminderAnalytics,
                            searchQuery = reminderSearchQuery,
                            onSearchQueryChange = { viewModel.reminderSearchQuery.value = it },
                            statusFilter = reminderStatusFilter,
                            onStatusFilterChange = { viewModel.reminderStatusFilter.value = it },
                            areaFilter = reminderAreaFilter,
                            onAreaFilterChange = { viewModel.reminderAreaFilter.value = it },
                            priorityFilter = reminderPriorityFilter,
                            onPriorityFilterChange = { viewModel.reminderPriorityFilter.value = it },
                            dateFilter = reminderDateFilter,
                            onDateFilterChange = { viewModel.reminderDateFilter.value = it },
                            timeOfDayFilter = reminderTimeOfDayFilter,
                            onTimeOfDayFilterChange = { viewModel.reminderTimeOfDayFilter.value = it },
                            sourceFilter = reminderSourceFilter,
                            onSourceFilterChange = { viewModel.reminderSourceFilter.value = it },
                            viewMode = reminderViewMode,
                            onViewModeChange = { viewModel.reminderViewMode.value = it },
                            sortState = reminderSortState,
                            onSortStateChange = { viewModel.setReminderSortState(it) },
                            sortOption = reminderSortOption,
                            onSortOptionChange = { viewModel.setReminderSortOption(it) },
                            onNewReminder = { viewModel.openDialog(DialogType.ReminderDialog(defaultDate = contextualDate)) },
                            onEditReminder = { viewModel.openDialog(DialogType.ReminderDialog(reminder = it)) },
                            onOpenReminderDetails = { reminder, targetDate -> viewModel.openReminderDetails(reminder, targetDate) },
                            onToggleReminder = { id, targetDate -> viewModel.toggleReminder(id, targetDate) },
                            onCompleteReminder = { id, targetDate, alsoTask ->
                                val r = reminders.find { it.id == id }
                                val occRecord = r?.let {
                                    com.example.util.ReminderLifecycleManager.parseOccurrences(it.occurrencesJson)[targetDate]
                                }
                                val isDone = r != null && (
                                    com.example.util.ReminderLifecycleManager.getOccurrenceForDate(r, targetDate)?.status == "completed" ||
                                        occRecord?.status.equals("completed", ignoreCase = true) ||
                                        (r.repeat.equals("once", ignoreCase = true) && r.status.equals("completed", ignoreCase = true))
                                )
                                if (isDone) {
                                    viewModel.undoReminderCompletion(id, targetDate)
                                } else {
                                    viewModel.completeReminder(id, alsoTask, targetDate)
                                }
                            },
                            onSnoozeReminder = { id, targetDate, mins -> viewModel.snoozeReminder(id, mins, targetDate) },
                            onDeleteReminder = { viewModel.deleteReminder(it) },
                            onTestSound = { viewModel.testSelectedSound() },
                            multiSelectState = multiSelectState,
                            onStartMultiSelect = { entityType, id -> viewModel.startMultiSelect(entityType, id) },
                            onToggleSelection = { id -> viewModel.toggleSelection(id) },
                            onToggleSelectAll = { displayedIds -> viewModel.toggleSelectAll(displayedIds) },
                            onClearMultiSelect = { viewModel.clearMultiSelect() },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen == "settings" -> {
                        SettingsScreen(
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = { viewModel.toggleTheme() },
                            themeMode = themeMode,
                            onSetThemeMode = { viewModel.setThemeMode(it) },
                            is24HourFormat = is24HourFormat,
                            onToggle24HourFormat = { viewModel.set24HourFormat(it) },
                            selectedSound = selectedSound,
                            onSelectSound = { viewModel.setSelectedSound(it) },
                            customSoundUri = customSoundUri,
                            customSoundName = customSoundName,
                            soundDuration = viewModel.soundDuration.collectAsState().value,
                            onSetSoundDuration = { viewModel.setSoundDuration(it) },
                            onSetCustomSound = { uri, name -> viewModel.setCustomSound(uri, name) },
                            onClearCustomSound = { viewModel.clearCustomSound() },
                            vibrationEnabled = vibrationEnabled,
                            onToggleVibration = { viewModel.setVibrationEnabled(it) },
                            notificationVolume = notificationVolume,
                            onVolumeChange = { viewModel.setNotificationVolume(it) },
                            volumeMode = viewModel.volumeMode.collectAsState().value,
                            onSetVolumeMode = { viewModel.setVolumeMode(it) },
                            customVolume = viewModel.customVolume.collectAsState().value,
                            onSetCustomVolume = { viewModel.setCustomVolume(it) },
                            onTestSelectedSound = { viewModel.testSelectedSound() },
                            onNavigate = { viewModel.navigateTo(it) },
                            onTestNotificationNow = { viewModel.triggerInstantTestNotification() },
                            isPlayingSound = isPlayingSound,
                            onStopSound = { viewModel.stopSound() },
                            audioPlaybackState = viewModel.audioPlaybackState.collectAsState().value,
                            audioPlaybackUri = viewModel.audioPlaybackUri.collectAsState().value,
                            customSounds = customSounds,
                            onSelectCustomSound = { viewModel.selectCustomSound(it) },
                            onDeleteCustomSound = { viewModel.deleteCustomSound(it) },
                            onTestSoundPath = { viewModel.testSelectedSound(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen == "data" -> {
                        DataScreen(
                            datasets = datasets,
                            datasetSummaries = datasetSummaries,
                            currentDatasetId = currentDatasetId,
                            onSwitchDataset = { viewModel.switchDataset(it) },
                            onCreateDataset = { name, desc -> viewModel.createDataset(name, desc) },
                            onRenameDataset = { id, name, desc -> viewModel.renameDataset(id, name, desc) },
                            onDuplicateDataset = { id, name -> viewModel.duplicateDataset(id, name) },
                            onDeleteDataset = { viewModel.deleteDataset(it) },
                            onLoadSixMonthPlan = { viewModel.loadSixMonthRealisticPlan() },
                            onLoadDemo = { viewModel.loadDemo() },
                            onResetAll = { viewModel.resetAll() },
                            onExportJson = { viewModel.getExportJson() },
                            onExportCsv = { viewModel.getExportCsv() },
                            onExportExecutiveReport = { viewModel.getExportExecutiveReport(balanceScore) },
                            onExportDatasetJson = { viewModel.getExportJsonForDataset(it) },
                            onExportDatasetCsv = { viewModel.getExportCsvForDataset(it) },
                            onExportDatasetRemindersJson = { viewModel.getExportRemindersJson(it) },
                            onExportDatasetRemindersCsv = { viewModel.getExportRemindersCsv(it) },
                            onShareFile = { filename, content -> viewModel.shareFile(filename, content) },
                            onReadUriText = { viewModel.readTextFromUri(it) },
                            onValidateJson = { viewModel.validateJsonData(it) },
                            onValidateCsv = { viewModel.validateCsvData(it) },
                            onExecuteImport = { payload, mode, newName -> viewModel.executeImport(payload, mode, newName) },
                            onRunSelfTest = { viewModel.runSelfTest() },
                            onShowToast = { viewModel.showToast(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen == "guide" || targetScreen.startsWith("guide:") -> {
                        val initialTopic = if (targetScreen.startsWith("guide:")) targetScreen.removePrefix("guide:") else null
                        com.example.ui.screens.guide.UserGuideScreen(
                            initialTopicId = initialTopic,
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    targetScreen == "hashtags" -> {
                        HashtagsScreen(
                            tasks = tasks,
                            goals = goals,
                            habits = habits,
                            events = events,
                            reminders = reminders,
                            journal = journal,
                            areas = areas,
                            multiSelectState = multiSelectState,
                            onStartMultiSelect = { entityType, id -> viewModel.startMultiSelect(entityType, id) },
                            onToggleSelection = { id -> viewModel.toggleSelection(id) },
                            onSelectAll = { displayedTags -> viewModel.selectAll(displayedTags) },
                            onInvertSelection = { displayedTags -> viewModel.invertSelection(displayedTags) },
                            onClearMultiSelect = { viewModel.clearMultiSelect() },
                            onDeleteSelectedTags = { tags -> viewModel.bulkDeleteTags(tags); viewModel.clearMultiSelect() },
                            onBulkChangeTagColor = { tags, color -> viewModel.bulkChangeTagColor(tags, color) },
                            onBulkExportTags = { tags -> viewModel.exportSelectedTags(tags) },
                            tagColors = tagColors,
                            datasetId = currentDatasetId,
                            customTags = datasetCustomTags,
                            onAddCustomTag = { tag -> viewModel.addCustomTag(tag) },
                            onToggleTask = { taskId, _ -> viewModel.toggleTask(taskId) },
                            onToggleHabit = { habitId -> viewModel.toggleHabitToday(habitId) },
                            onEditTask = { viewModel.openDialog(DialogType.TaskDialog(task = it)) },
                            onEditGoal = { viewModel.openDialog(DialogType.GoalDialog(goal = it)) },
                            onEditHabit = { viewModel.openDialog(DialogType.HabitDialog(habit = it)) },
                            onEditEvent = { viewModel.openDialog(DialogType.EventDialog(event = it)) },
                            onEditReminder = { viewModel.openReminderDetails(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    else -> {
                        DashboardScreen(
                            tasks = tasks,
                            habits = habits,
                            habitLogs = habitLogs,
                            goals = goals,
                            areas = areas,
                            events = events,
                            reminders = reminders,
                            habitScore = habitScore,
                            goalScore = goalScore,
                            balanceScore = balanceScore,
                            lifeScore = lifeScore,
                            nextBestAction = nextBestAction,
                            insights = insights,
                            areaScoreCalculator = areaScoreCalculator,
                            onNavigate = { viewModel.navigateTo(it) },
                            onOpenArea = { viewModel.openAreaWorkspace(it) },
                            onOpenGoal = { goal -> viewModel.openDialog(DialogType.GoalDialog(goal = goal)) },
                            onOpenReminder = { reminder -> viewModel.openReminderDetails(reminder) },
                            onOpenEvent = { event -> viewModel.openDialog(DialogType.EventDialog(event = event)) },
                            onOpenTask = { task -> viewModel.openDialog(DialogType.TaskDialog(task = task)) },
                            onToggleTask = { viewModel.toggleTask(it) },
                            onToggleHabit = { habitId, date -> viewModel.toggleHabitLog(habitId, date) },
                            onNewTask = { viewModel.openDialog(DialogType.TaskDialog(defaultDate = contextualDate)) },
                            onNewReminder = { viewModel.openDialog(DialogType.ReminderDialog(defaultDate = contextualDate)) },
                            onOpenReminders = { viewModel.navigateTo("reminders") },
                            onOpenMore = { viewModel.navigateTo("more") }
                        )
                    }
                }
                }
            }

            // Active forms cover both the content and navigation.
            val dismissReason by viewModel.dialogDismissReason.collectAsState()
            var lastNonNullDialog by remember { mutableStateOf<DialogType?>(null) }
            LaunchedEffect(activeDialog) {
                if (activeDialog != null) {
                    lastNonNullDialog = activeDialog
                }
            }

            // Reminder Detail Popup Dialog (Rendered directly for instant zero-latency close/back)
            if (activeDialog is DialogType.ReminderDetailDialog) {
                val dialog = activeDialog as DialogType.ReminderDetailDialog
                ReminderDetailDialog(
                    reminder = dialog.reminder,
                    targetDate = dialog.targetDate,
                    tasks = tasks,
                    goals = goals,
                    areas = areas,
                    onDismiss = { viewModel.closeDialog() },
                    onComplete = { alsoCompleteTask ->
                        val isDone = com.example.util.ReminderLifecycleManager.getOccurrenceForDate(dialog.reminder, dialog.targetDate)?.status == "completed"
                        if (isDone) {
                            viewModel.undoReminderCompletion(dialog.reminder.id, dialog.targetDate)
                        } else {
                            viewModel.completeReminder(dialog.reminder.id, alsoCompleteTask, dialog.targetDate)
                        }
                    },
                    onSnooze = { mins -> viewModel.snoozeReminder(dialog.reminder.id, mins, dialog.targetDate) },
                    onReschedule = { date, time -> viewModel.rescheduleReminder(dialog.reminder.id, date, time, targetDate = dialog.targetDate) },
                    onSkipOccurrence = { viewModel.skipOccurrence(dialog.reminder.id, dialog.targetDate) },
                    onCancelReminder = { viewModel.cancelReminder(dialog.reminder.id) },
                    onToggle = { viewModel.toggleReminder(dialog.reminder.id) },
                    onEdit = {
                        viewModel.closeDialog()
                        viewModel.openDialog(DialogType.ReminderDialog(reminder = dialog.reminder))
                    },
                    onDelete = {
                        viewModel.deleteReminder(dialog.reminder.id)
                        viewModel.closeDialog()
                    },
                    onAddComment = { text -> viewModel.addCommentToReminder(dialog.reminder.id, text) },
                    onEditComment = { commentId, newText -> viewModel.editCommentOnReminder(dialog.reminder.id, commentId, newText) },
                    onDeleteComment = { commentId -> viewModel.deleteCommentOnReminder(dialog.reminder.id, commentId) },
                    onOpenLinkedTask = { task ->
                        viewModel.closeDialog()
                        viewModel.openDialog(DialogType.TaskDialog(task = task))
                    }
                )
            }

            AnimatedVisibility(
                visible = activeDialog != null && activeDialog !is DialogType.ReminderDetailDialog,
                enter = GlobalScreenTransitions.FullScreenFormEnterTransition,
                exit = GlobalScreenTransitions.FullScreenFormExitTransition
            ) {
                when (val dialog = lastNonNullDialog) {
                    is DialogType.TaskDialog -> {
                        TaskDialog(
                            initialTask = dialog.task,
                            defaultAreaId = dialog.defaultAreaId,
                            areas = areas,
                            defaultDate = dialog.defaultDate,
                            availableHashtags = availableHashtags,
                            onDismiss = { viewModel.closeDialog() },
                            onSave = { viewModel.saveTask(it) },
                            onDelete = dialog.task?.let { t -> { viewModel.deleteTask(t.id) } }
                        )
                    }

                    is DialogType.HabitDialog -> {
                        HabitDialog(
                            initialHabit = dialog.habit,
                            areas = areas,
                            defaultDate = dialog.defaultDate,
                            availableHashtags = availableHashtags,
                            onDismiss = { viewModel.closeDialog() },
                            onSave = { viewModel.saveHabit(it) },
                            onDelete = dialog.habit?.let { h -> { viewModel.deleteHabit(h.id) } }
                        )
                    }

                    is DialogType.GoalDialog -> {
                        GoalDialog(
                            initialGoal = dialog.goal,
                            areas = areas,
                            defaultDate = dialog.defaultDate,
                            availableHashtags = availableHashtags,
                            onDismiss = { viewModel.closeDialog() },
                            onSave = { viewModel.saveGoal(it) },
                            onDelete = dialog.goal?.let { g -> { viewModel.deleteGoal(g.id) } }
                        )
                    }

                    is DialogType.EventDialog -> {
                        EventDialog(
                            initialEvent = dialog.event,
                            areas = areas,
                            defaultDate = dialog.defaultDate,
                            availableHashtags = availableHashtags,
                            onDismiss = { viewModel.closeDialog() },
                            onSave = { viewModel.saveEvent(it) },
                            onDelete = dialog.event?.let { e -> { viewModel.deleteEvent(e.id) } }
                        )
                    }

                    is DialogType.AreaDialog -> {
                        AreaDialog(
                            initialArea = dialog.area,
                            onDismiss = { viewModel.closeDialog() },
                            onSave = { viewModel.saveArea(it) }
                        )
                    }

                    is DialogType.ReminderDialog -> {
                        ReminderDialog(
                            initialReminder = dialog.reminder,
                            tasks = tasks,
                            goals = goals,
                            areas = areas,
                            customSounds = customSounds,
                            isPlayingSound = isPlayingSound,
                            availableHashtags = availableHashtags,
                            onPreviewSound = { viewModel.testSelectedSound(it) },
                            onStopSound = { viewModel.stopSound() },
                            defaultDate = dialog.defaultDate,
                            defaultTaskId = dialog.defaultTaskId,
                            defaultTitle = dialog.defaultTitle,
                            defaultAreaId = dialog.defaultAreaId,
                            defaultTime = dialog.defaultTime,
                            onDismiss = { viewModel.closeDialog() },
                            onSave = { viewModel.saveReminder(it) }
                        )
                    }

                    is DialogType.ReminderDetailDialog -> null
                    null -> Unit
                }
            }
        }
    }
    // Global Creation Bottom Sheet
    if (isCreateSheetOpen) {
        CreateBottomSheet(
            contextualDate = contextualDate,
            onDismiss = { viewModel.setCreateSheetOpen(false) },
            onCreateTask = { viewModel.openDialog(DialogType.TaskDialog(defaultDate = contextualDate)) },
            onCreateHabit = { viewModel.openDialog(DialogType.HabitDialog(defaultDate = contextualDate)) },
            onCreateGoal = { viewModel.openDialog(DialogType.GoalDialog(defaultDate = contextualDate)) },
            onCreateReminder = { viewModel.openDialog(DialogType.ReminderDialog(defaultDate = contextualDate)) },
            onCreateEvent = { viewModel.openDialog(DialogType.EventDialog(defaultDate = contextualDate)) },
            onCreateJournal = { viewModel.navigateTo("journal") }
        )
    }

    // More Bottom Sheet
    if (isMoreSheetOpen) {
        MoreBottomSheet(
            areas = areas,
            onDismiss = { viewModel.setMoreSheetOpen(false) },
            onNavigate = { viewModel.navigateTo(it) },
            onOpenArea = { viewModel.openAreaWorkspace(it) }
        )
    }
}

@Composable
private fun WorkspacePane(
    showRail: Boolean,
    currentScreen: String,
    onNavigate: (String) -> Unit,
    onOpenCreate: () -> Unit,
    innerPadding: PaddingValues,
    isEdgeToEdgeContent: Boolean = false,
    content: @Composable () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val bottomPadding = if (isEdgeToEdgeContent) {
        0.dp
    } else {
        maxOf(
            innerPadding.calculateBottomPadding(),
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        )
    }
    Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
        if (showRail) LifeMaxxingNavigationRail(currentScreen, onNavigate, onOpenCreate)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomPadding)
                .consumeWindowInsets(PaddingValues(bottom = bottomPadding))
                .pointerInput(focusManager) { detectTapGestures(onTap = { focusManager.clearFocus() }) },
            contentAlignment = Alignment.TopCenter
        ) { content() }
    }
}
