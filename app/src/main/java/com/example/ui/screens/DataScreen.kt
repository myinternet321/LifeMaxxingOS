package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.io.DataIOManager
import com.example.data.local.DemoPayload
import com.example.data.model.Dataset
import com.example.data.model.DatasetSummary
import com.example.data.model.ImportValidationReport
import com.example.data.repository.ImportMode
import com.example.ui.components.AppIcons
import com.example.ui.components.AppSegmentedTabItem
import com.example.ui.components.AppSegmentedTabs
import com.example.ui.components.GlobalScreenTransitions
import com.example.ui.components.library.composite.SettingsDivider
import com.example.ui.components.library.composite.SettingsNavigationRow
import com.example.ui.components.library.composite.SettingsRadioRow
import com.example.ui.components.library.composite.SettingsSectionHeader
import com.example.ui.components.library.composite.SettingsTopBar
import com.example.ui.components.library.composite.SettingsTypography
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LocalExtendedColors
import kotlinx.coroutines.launch

private enum class DataSubPage {
    MAIN,
    PASTE_IMPORT,
    AI_PROMPTS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DataScreen(
    datasets: List<Dataset>,
    datasetSummaries: List<DatasetSummary>,
    currentDatasetId: String,
    onSwitchDataset: (String) -> Unit,
    onCreateDataset: (String, String) -> Unit,
    onRenameDataset: (String, String, String) -> Unit,
    onDuplicateDataset: (String, String) -> Unit,
    onDeleteDataset: (String) -> Unit,
    onLoadSixMonthPlan: () -> Unit,
    onLoadDemo: () -> Unit,
    onResetAll: () -> Unit,
    onExportJson: suspend () -> String,
    onExportCsv: suspend () -> String,
    onExportExecutiveReport: suspend () -> String,
    onExportDatasetJson: suspend (String) -> String,
    onExportDatasetCsv: suspend (String) -> String,
    onExportDatasetRemindersJson: suspend (String) -> String,
    onExportDatasetRemindersCsv: suspend (String) -> String,
    onShareFile: (String, String) -> Unit,
    onReadUriText: (Uri) -> String?,
    onValidateJson: (String) -> Pair<ImportValidationReport, DemoPayload?>,
    onValidateCsv: (String) -> Pair<ImportValidationReport, DemoPayload?>,
    onExecuteImport: (DemoPayload, ImportMode, String?) -> Unit,
    onRunSelfTest: () -> String,
    onShowToast: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val extended = LocalExtendedColors.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val is24HourFormat = com.example.ui.theme.LocalIs24HourFormat.current

    // Navigation & Tab State
    var selectedMainTab by remember { mutableIntStateOf(0) } // 0: Workspaces, 1: Data tools
    var activeSubPage by remember { mutableStateOf(DataSubPage.MAIN) }

    BackHandler(enabled = activeSubPage != DataSubPage.MAIN) {
        activeSubPage = DataSubPage.MAIN
    }

    // Dialog States
    var showNewDatasetDialog by remember { mutableStateOf(false) }
    var newDatasetName by remember { mutableStateOf("") }
    var newDatasetDesc by remember { mutableStateOf("") }

    var renameTargetDataset by remember { mutableStateOf<Dataset?>(null) }
    var renameInputName by remember { mutableStateOf("") }
    var renameInputDesc by remember { mutableStateOf("") }

    var duplicateTargetDataset by remember { mutableStateOf<Dataset?>(null) }
    var duplicateInputName by remember { mutableStateOf("") }

    var infoTargetDataset by remember { mutableStateOf<Dataset?>(null) }
    var deleteTargetDataset by remember { mutableStateOf<Dataset?>(null) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    // Import State
    var importTab by remember { mutableIntStateOf(0) } // 0: JSON, 1: CSV, 2: Alarms Only
    var importInputText by remember { mutableStateOf("") }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var validationReport by remember { mutableStateOf<ImportValidationReport?>(null) }
    var validatedPayload by remember { mutableStateOf<DemoPayload?>(null) }
    var showRawInputForEdit by remember { mutableStateOf(false) }
    var showImportedContentPreview by remember { mutableStateOf(false) }
    var selectedImportMode by remember { mutableStateOf(ImportMode.NEW_DATASET) }
    var importDatasetNameInput by remember { mutableStateOf("Imported Plan") }

    // Export & Sharing State
    var exportFormatTab by remember { mutableIntStateOf(0) } // 0: JSON, 1: CSV, 2: Executive Report, 3: Alarms JSON, 4: Alarms CSV
    var exportFormatMenuExpanded by remember { mutableStateOf(false) }
    var exportedPreview by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showExportedContentPreview by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }
    var pendingExportContentToSave by remember { mutableStateOf<String?>(null) }

    val exportFormatLabels = remember {
        listOf("JSON", "CSV", "Executive report", "Alarms JSON", "Alarms CSV")
    }

    // Prompt Center State
    var promptTab by remember { mutableIntStateOf(0) } // 0: Master Life OS, 1: Alarms & Habits, 2: Schema Spec
    var contractReport by remember { mutableStateOf<Pair<Boolean, List<String>>?>(null) }

    // Self-test
    var selfTestOutput by remember { mutableStateOf("") }

    // File Picker for Import (.json, .csv, text/*)
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val content = onReadUriText(uri)
            if (content != null) {
                importInputText = content
                showRawInputForEdit = false
                val guessedName = uri.lastPathSegment?.substringAfterLast("/") ?: "imported_plan"
                selectedFileName = guessedName
                importDatasetNameInput = guessedName.substringBeforeLast(".")
                    .replace("_", " ")
                    .replace("-", " ")
                    .trim()
                    .ifBlank { "Imported Plan" }

                if (guessedName.endsWith(".csv", ignoreCase = true) || (!content.trim().startsWith("{") && !content.trim().startsWith("["))) {
                    importTab = 1
                    val res = onValidateCsv(content)
                    validationReport = res.first
                    validatedPayload = res.second
                } else {
                    importTab = 0
                    val res = onValidateJson(content)
                    validationReport = res.first
                    validatedPayload = res.second
                }
                activeSubPage = DataSubPage.PASTE_IMPORT
                onShowToast("Loaded: $guessedName")
            } else {
                onShowToast("Could not read file")
            }
        }
    }

    // Document Creator for Export (Save to local files)
    val documentCreatorLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null && pendingExportContentToSave != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.bufferedWriter().use { it.write(pendingExportContentToSave) }
                }
                onShowToast("Saved file successfully!")
            } catch (e: Exception) {
                onShowToast("Failed to save: ${e.message}")
            } finally {
                pendingExportContentToSave = null
            }
        }
    }

    val activeDataset = datasets.find { it.id == currentDatasetId }
    val activeSummary = datasetSummaries.find { it.dataset.id == currentDatasetId }

    AnimatedContent(
        targetState = activeSubPage,
        transitionSpec = {
            GlobalScreenTransitions.subScreenTransitionSpec(isForward = targetState != DataSubPage.MAIN)
        },
        label = "data_sub_page",
        modifier = modifier
            .fillMaxSize()
            .background(s.bg)
    ) { subPage ->
        when (subPage) {
            DataSubPage.MAIN -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(s.bg)
                ) {
                    SettingsTopBar(
                        title = "Datasets",
                        onBack = onBack
                    )

                    AppSegmentedTabs(
                        tabs = listOf(
                            AppSegmentedTabItem(key = 0, label = "Workspaces", testTag = "datasets_tab_workspaces"),
                            AppSegmentedTabItem(key = 1, label = "Data tools", testTag = "datasets_tab_tools")
                        ),
                        selectedKey = selectedMainTab,
                        onSelect = { selectedMainTab = it },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    AnimatedContent(
                        targetState = selectedMainTab,
                        transitionSpec = {
                            GlobalScreenTransitions.tabSlideTransitionSpec(isForward = targetState > initialState)
                        },
                        label = "data_main_tab",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { tab ->
                        if (tab == 0) {
                            // TAB 1: WORKSPACES
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = AppThemeTokens.Spacing.SpaceLG,
                                    end = AppThemeTokens.Spacing.SpaceLG,
                                    top = AppThemeTokens.Spacing.SpaceLG,
                                    bottom = AppThemeTokens.Grid.DockClearance
                                ),
                                verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceMD)
                            ) {
                                // Compact Current Workspace Summary with subtle blue tint & thin left accent
                                item {
                                    Surface(
                                        shape = AppShapes.Control,
                                        color = s.primarySoft,
                                        border = BorderStroke(1.dp, s.borderStrong),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(IntrinsicSize.Min)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .fillMaxHeight()
                                                    .background(s.primary)
                                            )
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Text(
                                                    text = "Current workspace",
                                                    style = SettingsTypography.supportingText,
                                                    color = s.muted
                                                )

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.Top,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Layers,
                                                        contentDescription = null,
                                                        tint = s.ink2,
                                                        modifier = Modifier
                                                            .padding(top = 2.dp)
                                                            .size(24.dp)
                                                    )
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Text(
                                                                text = activeDataset?.name ?: "My Life",
                                                                style = SettingsTypography.sectionHeading,
                                                                color = s.ink,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            if (activeDataset?.isDefault == true) {
                                                                Surface(
                                                                    shape = RoundedCornerShape(99.dp),
                                                                    color = s.surface.copy(alpha = 0.8f),
                                                                    border = BorderStroke(1.dp, s.borderStrong)
                                                                ) {
                                                                    Text(
                                                                        text = "Default",
                                                                        style = MaterialTheme.typography.labelMedium,
                                                                        color = s.muted,
                                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                                    )
                                                                }
                                                            }
                                                        }

                                                        if (!activeDataset?.description.isNullOrBlank()) {
                                                            Text(
                                                                text = activeDataset?.description ?: "",
                                                                style = SettingsTypography.supportingText,
                                                                color = s.muted,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }

                                                        val sum = activeSummary ?: activeDataset?.let { DatasetSummary(dataset = it) }
                                                        if (sum != null) {
                                                            val journalLabel = if (sum.journalCount == 1) "journal entry" else "journal entries"
                                                            Text(
                                                                text = "${sum.tasksCount} tasks · ${sum.habitsCount} habits · ${sum.goalsCount} goals",
                                                                style = SettingsTypography.supportingText,
                                                                color = s.muted
                                                            )
                                                            Text(
                                                                text = "${sum.eventsCount} events · ${sum.remindersCount} alarms · ${sum.journalCount} $journalLabel",
                                                                style = SettingsTypography.supportingText,
                                                                color = s.muted
                                                            )
                                                        }
                                                    }
                                                }

                                                SettingsDivider()

                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Alarm,
                                                        contentDescription = null,
                                                        tint = s.goodInk,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = "Alarms synced",
                                                        style = SettingsTypography.supportingText.copy(fontWeight = FontWeight.Medium),
                                                        color = s.goodInk
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Datasets section header + New dataset action
                                item {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Datasets",
                                            style = SettingsTypography.sectionHeading,
                                            color = s.ink,
                                            modifier = Modifier.semantics { heading() }
                                        )
                                        Row(
                                            modifier = Modifier
                                                .heightIn(min = AppThemeTokens.Control.TouchTarget)
                                                .clip(AppShapes.Control)
                                                .clickable(role = Role.Button) {
                                                    newDatasetName = ""
                                                    newDatasetDesc = ""
                                                    showNewDatasetDialog = true
                                                }
                                                .padding(horizontal = 8.dp)
                                                .testTag("create_dataset_button"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = null,
                                                tint = s.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "New dataset",
                                                style = SettingsTypography.supportingText.copy(fontWeight = FontWeight.Medium),
                                                color = s.primary
                                            )
                                        }
                                    }
                                }

                                // Available Datasets List Rows
                                items(datasets.size, key = { datasets[it].id }) { index ->
                                    val ds = datasets[index]
                                    val isSelected = ds.id == currentDatasetId
                                    val statusText = buildList {
                                        if (isSelected) add("Current")
                                        if (ds.isDefault) add("Default")
                                        if (isEmpty() && ds.description.isNotBlank()) add(ds.description)
                                    }.joinToString(" · ")

                                    Surface(
                                        shape = AppShapes.Control,
                                        color = s.surface,
                                        border = BorderStroke(1.dp, if (isSelected) s.borderStrong else s.border),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .semantics { selected = isSelected }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 64.dp)
                                                .clickable(role = Role.Button) {
                                                    if (!isSelected) {
                                                        onSwitchDataset(ds.id)
                                                    } else {
                                                        infoTargetDataset = ds
                                                    }
                                                }
                                                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) s.primary else Color.Transparent)
                                                    .then(
                                                        if (!isSelected) {
                                                            Modifier.border(1.5.dp, s.borderStrong, CircleShape)
                                                        } else Modifier
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Selected",
                                                        tint = s.onPrimary,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }

                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = ds.name,
                                                    style = SettingsTypography.settingTitle,
                                                    color = s.ink,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (statusText.isNotBlank()) {
                                                    Text(
                                                        text = statusText,
                                                        style = SettingsTypography.supportingText,
                                                        color = s.muted,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            IconButton(
                                                onClick = { infoTargetDataset = ds },
                                                modifier = Modifier
                                                    .sizeIn(
                                                        minWidth = AppThemeTokens.Control.TouchTarget,
                                                        minHeight = AppThemeTokens.Control.TouchTarget
                                                    )
                                                    .testTag("dataset_options_${ds.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.MoreVert,
                                                    contentDescription = "Options for ${ds.name}",
                                                    tint = s.ink2,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Load 6-month plan compact action row
                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SettingsDivider()
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Surface(
                                        shape = AppShapes.Control,
                                        color = s.surface,
                                        border = BorderStroke(1.dp, s.borderStrong),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 56.dp)
                                                .clickable(role = Role.Button, onClick = onLoadSixMonthPlan)
                                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                                .testTag("load_6month_plan_button"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = s.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = "Load 6-month plan",
                                                style = SettingsTypography.settingTitle,
                                                color = s.ink,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = s.ink2,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }

                                // Maintenance & Diagnostics rows (preserving all existing actions cleanly)
                                item {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    SettingsDivider()
                                    SettingsNavigationRow(
                                        title = "Load demo",
                                        subtitle = "Populate sample tasks, habits and alarms",
                                        onClick = onLoadDemo,
                                        trailingIcon = Icons.Default.Refresh,
                                        trailingTint = s.primary,
                                        modifier = Modifier.testTag("load_demo_button")
                                    )
                                    SettingsDivider()
                                    SettingsNavigationRow(
                                        title = "Clear workspace",
                                        subtitle = "Remove all items from the active dataset",
                                        onClick = { showResetConfirmDialog = true },
                                        trailingIcon = Icons.Default.Delete,
                                        trailingTint = s.danger,
                                        modifier = Modifier.testTag("reset_all_button")
                                    )
                                    SettingsDivider()
                                    SettingsNavigationRow(
                                        title = "Diagnostics",
                                        subtitle = "Check stored data for errors",
                                        onClick = { selfTestOutput = onRunSelfTest() },
                                        trailingIcon = Icons.Default.CheckCircle,
                                        trailingTint = s.primary,
                                        modifier = Modifier.testTag("run_selftest_button")
                                    )
                                    if (selfTestOutput.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(AppShapes.Control)
                                                .background(s.surface)
                                                .border(1.dp, s.border, AppShapes.Control)
                                                .padding(12.dp)
                                        ) {
                                            Text(
                                                text = selfTestOutput,
                                                fontFamily = FontFamily.Monospace,
                                                style = SettingsTypography.supportingText,
                                                color = s.ink
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // TAB 2: DATA TOOLS
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = AppThemeTokens.Spacing.SpaceLG,
                                    end = AppThemeTokens.Spacing.SpaceLG,
                                    top = AppThemeTokens.Spacing.SpaceLG,
                                    bottom = AppThemeTokens.Grid.DockClearance
                                )
                            ) {
                                // 1. IMPORT
                                item {
                                    SettingsSectionHeader(
                                        icon = Icons.Default.Download,
                                        title = "Import"
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    Button(
                                        onClick = { filePickerLauncher.launch("*/*") },
                                        shape = AppShapes.Control,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = s.primary,
                                            contentColor = s.onPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = AppThemeTokens.Control.TouchTarget)
                                            .testTag("pick_file_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Description,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Choose file",
                                            style = SettingsTypography.settingTitle,
                                            color = s.onPrimary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    SettingsNavigationRow(
                                        title = "Paste data",
                                        subtitle = selectedFileName?.let { "Loaded: $it" } ?: "JSON, CSV or alarms",
                                        onClick = { activeSubPage = DataSubPage.PASTE_IMPORT },
                                        modifier = Modifier.testTag("open_paste_data_row")
                                    )
                                }

                                // 2. EXPORT
                                item {
                                    SettingsDivider()
                                    Spacer(modifier = Modifier.height(20.dp))

                                    SettingsSectionHeader(
                                        icon = Icons.Default.Upload,
                                        title = "Export"
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = s.muted, fontWeight = FontWeight.Normal)) {
                                                append("Current workspace: ")
                                            }
                                            withStyle(SpanStyle(color = s.ink, fontWeight = FontWeight.SemiBold)) {
                                                append(activeDataset?.name ?: "My Life")
                                            }
                                        },
                                        style = SettingsTypography.supportingText
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Native styled format selector
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        Surface(
                                            shape = AppShapes.Control,
                                            color = s.surface,
                                            border = BorderStroke(1.dp, s.borderStrong),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 52.dp)
                                                    .clickable(role = Role.DropdownList) {
                                                        exportFormatMenuExpanded = true
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                                    .testTag("export_format_selector"),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                                            ) {
                                                Text(
                                                    text = "Format",
                                                    style = SettingsTypography.supportingText,
                                                    color = s.muted
                                                )
                                                Text(
                                                    text = exportFormatLabels.getOrElse(exportFormatTab) { "JSON" },
                                                    style = SettingsTypography.settingTitle,
                                                    color = s.ink,
                                                    modifier = Modifier.weight(1f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.KeyboardArrowDown,
                                                    contentDescription = "Choose export format",
                                                    tint = s.primary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = exportFormatMenuExpanded,
                                            onDismissRequest = { exportFormatMenuExpanded = false },
                                            containerColor = s.surface
                                        ) {
                                            exportFormatLabels.forEachIndexed { idx, label ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = label,
                                                            style = SettingsTypography.settingTitle.copy(
                                                                fontWeight = if (idx == exportFormatTab) FontWeight.SemiBold else FontWeight.Normal
                                                            ),
                                                            color = if (idx == exportFormatTab) s.primary else s.ink
                                                        )
                                                    },
                                                    trailingIcon = if (idx == exportFormatTab) {
                                                        {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = s.primary,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    } else null,
                                                    onClick = {
                                                        exportFormatTab = idx
                                                        exportFormatMenuExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Compact Share | Save | Copy action bar
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CompactExportAction(
                                            icon = Icons.Default.Share,
                                            label = "Share",
                                            onClick = {
                                                coroutineScope.launch {
                                                    isExporting = true
                                                    val (ext, content) = when (exportFormatTab) {
                                                        0 -> "json" to onExportJson()
                                                        1 -> "csv" to onExportCsv()
                                                        2 -> "md" to onExportExecutiveReport()
                                                        3 -> "json" to onExportDatasetRemindersJson(currentDatasetId)
                                                        else -> "csv" to onExportDatasetRemindersCsv(currentDatasetId)
                                                    }
                                                    val filename = "${activeDataset?.name?.replace(" ", "_") ?: "dataset"}.$ext"
                                                    onShareFile(filename, content)
                                                    exportedPreview = filename to content
                                                    isExporting = false
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("share_export_button")
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(1.dp)
                                                .height(22.dp)
                                                .background(s.border)
                                        )
                                        CompactExportAction(
                                            icon = Icons.Default.Save,
                                            label = "Save",
                                            onClick = {
                                                coroutineScope.launch {
                                                    isExporting = true
                                                    val (ext, content) = when (exportFormatTab) {
                                                        0 -> "json" to onExportJson()
                                                        1 -> "csv" to onExportCsv()
                                                        2 -> "md" to onExportExecutiveReport()
                                                        3 -> "json" to onExportDatasetRemindersJson(currentDatasetId)
                                                        else -> "csv" to onExportDatasetRemindersCsv(currentDatasetId)
                                                    }
                                                    pendingExportContentToSave = content
                                                    val filename = "${activeDataset?.name?.replace(" ", "_") ?: "dataset"}.$ext"
                                                    documentCreatorLauncher.launch(filename)
                                                    isExporting = false
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("save_export_button")
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(1.dp)
                                                .height(22.dp)
                                                .background(s.border)
                                        )
                                        CompactExportAction(
                                            icon = Icons.Default.ContentCopy,
                                            label = "Copy",
                                            onClick = {
                                                coroutineScope.launch {
                                                    isExporting = true
                                                    val (name, content) = when (exportFormatTab) {
                                                        0 -> "JSON" to onExportJson()
                                                        1 -> "CSV" to onExportCsv()
                                                        2 -> "Report" to onExportExecutiveReport()
                                                        3 -> "Reminders JSON" to onExportDatasetRemindersJson(currentDatasetId)
                                                        else -> "Reminders CSV" to onExportDatasetRemindersCsv(currentDatasetId)
                                                    }
                                                    clipboardManager.setText(AnnotatedString(content))
                                                    exportedPreview = name to content
                                                    onShowToast("$name copied")
                                                    isExporting = false
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("copy_export_button")
                                        )
                                    }

                                    if (isExporting) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = s.primary)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Preparing export...", style = SettingsTypography.supportingText, color = s.muted)
                                        }
                                    }

                                    exportedPreview?.let { (title, content) ->
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Surface(
                                            shape = AppShapes.Control,
                                            color = s.surface,
                                            border = BorderStroke(1.dp, s.border),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "$title ready",
                                                        style = SettingsTypography.settingTitle,
                                                        color = s.ink,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    TextButton(onClick = { showExportedContentPreview = !showExportedContentPreview }) {
                                                        Text(
                                                            text = if (showExportedContentPreview) "Hide" else "Preview",
                                                            color = s.primary
                                                        )
                                                    }
                                                }
                                                if (showExportedContentPreview) {
                                                    SettingsDivider()
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text(
                                                        text = content,
                                                        fontFamily = FontFamily.Monospace,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = s.muted,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .heightIn(max = 180.dp)
                                                            .clip(AppShapes.Pill)
                                                            .background(s.bg)
                                                            .padding(10.dp)
                                                            .verticalScroll(rememberScrollState())
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                }

                                // 3. AI PROMPTS
                                item {
                                    SettingsDivider()
                                    Spacer(modifier = Modifier.height(20.dp))

                                    SettingsSectionHeader(
                                        icon = Icons.Default.AutoAwesome,
                                        title = "AI prompts"
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Surface(
                                        shape = AppShapes.Control,
                                        color = s.surface,
                                        border = BorderStroke(1.dp, s.borderStrong),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 64.dp)
                                                .clickable(role = Role.Button) {
                                                    activeSubPage = DataSubPage.AI_PROMPTS
                                                }
                                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                                .testTag("open_ai_prompts_row"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = "Plan prompts and schema",
                                                    style = SettingsTypography.settingTitle,
                                                    color = s.ink,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Life OS, alarms and habits",
                                                    style = SettingsTypography.supportingText,
                                                    color = s.muted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = s.ink2,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SUB-PAGE 1: PASTE DATA & IMPORT VALIDATION
            DataSubPage.PASTE_IMPORT -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(s.bg)
                ) {
                    SettingsTopBar(
                        title = "Paste data",
                        onBack = { activeSubPage = DataSubPage.MAIN }
                    )

                    AppSegmentedTabs(
                        tabs = listOf(
                            AppSegmentedTabItem(key = 0, label = "JSON"),
                            AppSegmentedTabItem(key = 1, label = "CSV"),
                            AppSegmentedTabItem(key = 2, label = "Alarms")
                        ),
                        selectedKey = importTab,
                        onSelect = {
                            importTab = it
                            validationReport = null
                            validatedPayload = null
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = AppThemeTokens.Spacing.SpaceLG,
                            end = AppThemeTokens.Spacing.SpaceLG,
                            top = AppThemeTokens.Spacing.SpaceLG,
                            bottom = AppThemeTokens.Grid.DockClearance
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceMD)
                    ) {
                        item {
                            selectedFileName?.let { fname ->
                                Surface(
                                    shape = AppShapes.Control,
                                    color = s.primarySoft,
                                    border = BorderStroke(1.dp, s.borderStrong),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.Folder, contentDescription = null, tint = s.primary, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "File: $fname",
                                            style = SettingsTypography.supportingText.copy(fontWeight = FontWeight.Medium),
                                            color = s.ink,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (validatedPayload != null) {
                                            TextButton(onClick = { showRawInputForEdit = !showRawInputForEdit }) {
                                                Text(if (showRawInputForEdit) "Hide text" else "Edit", color = s.primary)
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            if (validatedPayload == null || showRawInputForEdit) {
                                OutlinedTextField(
                                    value = importInputText,
                                    onValueChange = {
                                        importInputText = it
                                        validationReport = null
                                        validatedPayload = null
                                    },
                                    placeholder = {
                                        Text(
                                            when (importTab) {
                                                0 -> "Paste JSON dataset..."
                                                1 -> "Paste CSV bundle..."
                                                else -> "Paste alarms JSON or CSV..."
                                            }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("import_input_field"),
                                    minLines = 6,
                                    shape = AppShapes.Control
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        when (importTab) {
                                            0 -> importInputText = DataIOManager.getSampleJsonTemplate()
                                            1 -> importInputText = DataIOManager.getSampleCsvTemplate()
                                            else -> importInputText = DataIOManager.getSampleRemindersJsonTemplate()
                                        }
                                        validationReport = null
                                        validatedPayload = null
                                        onShowToast("Sample template pasted")
                                    },
                                    shape = AppShapes.Control,
                                    border = BorderStroke(1.dp, s.borderStrong),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = AppThemeTokens.Control.TouchTarget)
                                ) {
                                    Text("Insert sample", color = s.ink)
                                }

                                Button(
                                    onClick = {
                                        if (importInputText.isBlank()) {
                                            onShowToast("Paste data or choose a file to validate")
                                            return@Button
                                        }
                                        val result = if (importTab == 1 || (importTab == 2 && !importInputText.trim().startsWith("{") && !importInputText.trim().startsWith("["))) {
                                            onValidateCsv(importInputText)
                                        } else {
                                            onValidateJson(importInputText)
                                        }
                                        validationReport = result.first
                                        validatedPayload = result.second
                                        if (result.first.isValid) {
                                            showRawInputForEdit = false
                                            onShowToast("Plan is valid")
                                        } else {
                                            onShowToast("Validation failed: ${result.first.summary}")
                                        }
                                    },
                                    shape = AppShapes.Control,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = s.primary,
                                        contentColor = s.onPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = AppThemeTokens.Control.TouchTarget)
                                        .testTag("validate_import_button")
                                ) {
                                    Text("Validate", fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        // Validation Report & Destination
                        validationReport?.let { report ->
                            item {
                                Surface(
                                    shape = AppShapes.Control,
                                    color = if (report.isValid) s.goodBg else s.lateBg,
                                    border = BorderStroke(1.dp, if (report.isValid) s.goodInk.copy(alpha = 0.4f) else s.danger.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = if (report.isValid) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                    contentDescription = null,
                                                    tint = if (report.isValid) s.goodInk else s.danger,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Column {
                                                    Text(
                                                        text = if (report.isValid) "Plan validated" else "Validation issues",
                                                        style = SettingsTypography.settingTitle,
                                                        color = if (report.isValid) s.goodInk else s.danger
                                                    )
                                                    Text(
                                                        text = report.summary,
                                                        style = SettingsTypography.supportingText,
                                                        color = s.ink2
                                                    )
                                                }
                                            }
                                            if (report.isValid && validatedPayload != null) {
                                                TextButton(onClick = { showImportedContentPreview = !showImportedContentPreview }) {
                                                    Text(if (showImportedContentPreview) "Hide" else "Preview", color = s.primary)
                                                }
                                            }
                                        }

                                        if (report.isValid) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                MetricBadge(label = "Tasks", count = report.tasksCount)
                                                MetricBadge(label = "Habits", count = report.habitsCount)
                                                MetricBadge(label = "Goals", count = report.goalsCount)
                                                MetricBadge(label = "Events", count = report.eventsCount)
                                                MetricBadge(label = "Alarms", count = report.remindersCount, highlight = true)
                                            }
                                        }

                                        if (showImportedContentPreview && validatedPayload != null) {
                                            val payload = validatedPayload!!
                                            SettingsDivider()
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(AppShapes.Pill)
                                                    .background(s.surface)
                                                    .border(1.dp, s.border, AppShapes.Pill)
                                                    .padding(10.dp)
                                                    .heightIn(max = 200.dp)
                                                    .verticalScroll(rememberScrollState()),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (payload.tasks.isNotEmpty()) {
                                                    Text(
                                                        text = "Tasks (${payload.tasks.size}): " + payload.tasks.take(4).joinToString(", ") { it.title } + if (payload.tasks.size > 4) " (+${payload.tasks.size - 4} more)" else "",
                                                        style = SettingsTypography.supportingText,
                                                        color = s.ink
                                                    )
                                                }
                                                if (payload.reminders.isNotEmpty()) {
                                                    Text(
                                                        text = "Alarms (${payload.reminders.size}): " + payload.reminders.take(4).joinToString(", ") { "${com.example.data.local.DateUtils.formatTime(it.time, is24HourFormat)} ${it.title}" } + if (payload.reminders.size > 4) " (+${payload.reminders.size - 4} more)" else "",
                                                        style = SettingsTypography.supportingText,
                                                        color = s.ink
                                                    )
                                                }
                                                if (payload.habits.isNotEmpty()) {
                                                    Text(
                                                        text = "Habits (${payload.habits.size}): " + payload.habits.take(4).joinToString(", ") { it.name } + if (payload.habits.size > 4) " (+${payload.habits.size - 4} more)" else "",
                                                        style = SettingsTypography.supportingText,
                                                        color = s.ink
                                                    )
                                                }
                                                if (payload.goals.isNotEmpty()) {
                                                    Text(
                                                        text = "Goals (${payload.goals.size}): " + payload.goals.take(3).joinToString(", ") { it.title } + if (payload.goals.size > 3) " (+${payload.goals.size - 3} more)" else "",
                                                        style = SettingsTypography.supportingText,
                                                        color = s.ink
                                                    )
                                                }
                                            }
                                        }

                                        report.warnings.forEach { w ->
                                            Text(text = "• $w", style = SettingsTypography.supportingText, color = s.highInk)
                                        }
                                        report.errors.forEach { e ->
                                            Text(text = "• $e", style = SettingsTypography.supportingText, color = s.danger)
                                        }
                                    }
                                }

                                if (report.isValid && validatedPayload != null) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Destination",
                                        style = SettingsTypography.sectionHeading,
                                        color = s.ink
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .selectableGroup()
                                    ) {
                                        SettingsRadioRow(
                                            title = "Create new dataset",
                                            selected = selectedImportMode == ImportMode.NEW_DATASET,
                                            onSelect = { selectedImportMode = ImportMode.NEW_DATASET }
                                        )
                                        if (selectedImportMode == ImportMode.NEW_DATASET) {
                                            OutlinedTextField(
                                                value = importDatasetNameInput,
                                                onValueChange = { importDatasetNameInput = it },
                                                label = { Text("Dataset name") },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 8.dp),
                                                shape = AppShapes.Control
                                            )
                                        }
                                        SettingsDivider()
                                        SettingsRadioRow(
                                            title = "Merge into active dataset",
                                            subtitle = activeDataset?.name,
                                            selected = selectedImportMode == ImportMode.MERGE_CURRENT,
                                            onSelect = { selectedImportMode = ImportMode.MERGE_CURRENT }
                                        )
                                        SettingsDivider()
                                        SettingsRadioRow(
                                            title = "Replace active dataset",
                                            subtitle = activeDataset?.name,
                                            selected = selectedImportMode == ImportMode.REPLACE_CURRENT,
                                            onSelect = { selectedImportMode = ImportMode.REPLACE_CURRENT }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Button(
                                        onClick = {
                                            validatedPayload?.let { payload ->
                                                onExecuteImport(payload, selectedImportMode, importDatasetNameInput)
                                                importInputText = ""
                                                validationReport = null
                                                validatedPayload = null
                                                selectedFileName = null
                                                activeSubPage = DataSubPage.MAIN
                                            }
                                        },
                                        shape = AppShapes.Control,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = s.primary,
                                            contentColor = s.onPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = AppThemeTokens.Control.TouchTarget)
                                            .testTag("confirm_import_button")
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Import", style = SettingsTypography.settingTitle, color = s.onPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SUB-PAGE 2: AI PROMPTS & SCHEMA
            DataSubPage.AI_PROMPTS -> {
                val promptText = when (promptTab) {
                    0 -> DataIOManager.getMasterPromptForAI()
                    1 -> DataIOManager.getMasterPromptForRemindersAI()
                    else -> DataIOManager.getCompleteSchemaDocumentation()
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(s.bg)
                ) {
                    SettingsTopBar(
                        title = "AI prompts & schema",
                        onBack = { activeSubPage = DataSubPage.MAIN }
                    )

                    AppSegmentedTabs(
                        tabs = listOf(
                            AppSegmentedTabItem(key = 0, label = "Life OS Plan"),
                            AppSegmentedTabItem(key = 1, label = "Alarms & Habits"),
                            AppSegmentedTabItem(key = 2, label = "Schema")
                        ),
                        selectedKey = promptTab,
                        onSelect = { promptTab = it },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = AppThemeTokens.Spacing.SpaceLG,
                            end = AppThemeTokens.Spacing.SpaceLG,
                            top = AppThemeTokens.Spacing.SpaceLG,
                            bottom = AppThemeTokens.Grid.DockClearance
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceMD)
                    ) {
                        item {
                            Surface(
                                shape = AppShapes.Control,
                                color = s.surface,
                                border = BorderStroke(1.dp, s.borderStrong),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = promptText,
                                    fontFamily = FontFamily.Monospace,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = s.ink2,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 180.dp, max = 320.dp)
                                        .padding(12.dp)
                                        .verticalScroll(rememberScrollState())
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(promptText))
                                        onShowToast("Prompt copied")
                                    },
                                    shape = AppShapes.Control,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = s.primary,
                                        contentColor = s.onPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = AppThemeTokens.Control.TouchTarget)
                                        .testTag("copy_ai_prompt_button")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy prompt", fontWeight = FontWeight.Medium)
                                }

                                OutlinedButton(
                                    onClick = {
                                        val template = when (promptTab) {
                                            1 -> DataIOManager.getSampleRemindersJsonTemplate()
                                            else -> DataIOManager.getSampleJsonTemplate()
                                        }
                                        clipboardManager.setText(AnnotatedString(template))
                                        onShowToast("Schema copied")
                                    },
                                    shape = AppShapes.Control,
                                    border = BorderStroke(1.dp, s.borderStrong),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = AppThemeTokens.Control.TouchTarget)
                                ) {
                                    Text("Copy schema", color = s.ink)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = {
                                    contractReport = DataIOManager.verifySchemaContractSynchronization()
                                    onShowToast(if (contractReport?.first == true) "Schema synchronized" else "Contract check completed")
                                },
                                shape = AppShapes.Control,
                                border = BorderStroke(1.dp, s.borderStrong),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = AppThemeTokens.Control.TouchTarget)
                                    .testTag("verify_schema_contract_button")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp), tint = s.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Verify schema", color = s.ink)
                            }

                            contractReport?.let { (isSynced, lines) ->
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = AppShapes.Control,
                                    color = if (isSynced) s.primarySoft else s.lateBg,
                                    border = BorderStroke(1.dp, if (isSynced) s.primary else s.danger),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isSynced) "Schema synchronized" else "Schema discrepancy",
                                            style = SettingsTypography.settingTitle,
                                            color = if (isSynced) s.primary else s.danger
                                        )
                                        lines.forEach { line ->
                                            Text(
                                                text = line,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontFamily = FontFamily.Monospace,
                                                color = s.ink2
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
    }


    // Modal Dialog: New Dataset
    if (showNewDatasetDialog) {
        AlertDialog(
            onDismissRequest = { showNewDatasetDialog = false },
            title = { Text("Create New Dataset") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newDatasetName,
                        onValueChange = { newDatasetName = it },
                        label = { Text("Dataset Name (e.g. Q4 Sprint, Fitness)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newDatasetDesc,
                        onValueChange = { newDatasetDesc = it },
                        label = { Text("Description (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newDatasetName.isNotBlank()) {
                            onCreateDataset(newDatasetName.trim(), newDatasetDesc.trim())
                            showNewDatasetDialog = false
                        }
                    }
                ) {
                    Text("Create & Activate")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewDatasetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal Dialog: Rename Dataset
    renameTargetDataset?.let { ds ->
        AlertDialog(
            onDismissRequest = { renameTargetDataset = null },
            title = { Text("Rename Dataset") },
            text = {
                Column {
                    OutlinedTextField(
                        value = renameInputName,
                        onValueChange = { renameInputName = it },
                        label = { Text("Dataset Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = renameInputDesc,
                        onValueChange = { renameInputDesc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (renameInputName.isNotBlank()) {
                            onRenameDataset(ds.id, renameInputName.trim(), renameInputDesc.trim())
                            renameTargetDataset = null
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTargetDataset = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal Dialog: Duplicate Dataset
    duplicateTargetDataset?.let { ds ->
        AlertDialog(
            onDismissRequest = { duplicateTargetDataset = null },
            title = { Text("Duplicate Dataset") },
            text = {
                Column {
                    Text("This creates a deep clone of '${ds.name}' including all tasks, habits, goals, events, and alarms.")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = duplicateInputName,
                        onValueChange = { duplicateInputName = it },
                        label = { Text("New Dataset Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (duplicateInputName.isNotBlank()) {
                            onDuplicateDataset(ds.id, duplicateInputName.trim())
                            duplicateTargetDataset = null
                        }
                    }
                ) {
                    Text("Duplicate")
                }
            },
            dismissButton = {
                TextButton(onClick = { duplicateTargetDataset = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal Dialog: Delete Dataset Confirmation
    deleteTargetDataset?.let { ds ->
        AlertDialog(
            onDismissRequest = { deleteTargetDataset = null },
            title = { Text("Delete Dataset?") },
            text = {
                Text("Are you sure you want to delete '${ds.name}'? All data within this workspace and any scheduled alarms will be removed.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDataset(ds.id)
                        deleteTargetDataset = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extended.bad)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargetDataset = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal Dialog: Reset Confirmation
    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("Clear Entire Workspace?") },
            text = {
                Text("This will remove all tasks, habits, goals, and schedule events from the active dataset. Default categories will remain.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAll()
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extended.bad)
                ) {
                    Text("Clear All Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dataset Details Info Modal Bottom Sheet
    if (infoTargetDataset != null) {
        val targetDs = infoTargetDataset!!
        val targetSummary = datasetSummaries.find { it.dataset.id == targetDs.id }
        val isActive = targetDs.id == currentDatasetId
        @OptIn(ExperimentalMaterial3Api::class)
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        @OptIn(ExperimentalMaterial3Api::class)
        ModalBottomSheet(
            onDismissRequest = { infoTargetDataset = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                // Header: Dataset Title + Workspace ID + Compact Active status badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = targetDs.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Workspace ID: ${targetDs.id}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.muted
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = if (isActive) extended.good.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) extended.good else extended.muted)
                            )
                            Text(
                                text = if (isActive) "Active" else "Inactive",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) extended.good else extended.muted
                            )
                        }
                    }
                }

                if (targetDs.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = targetDs.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = extended.line)
                Spacer(modifier = Modifier.height(14.dp))

                // Clean 3x2 Entity-Count Grid:
                // Alarms | Tasks
                // Habits | Goals
                // Journals | Events
                Text(
                    text = "Item counts",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                val sum = targetSummary ?: DatasetSummary(dataset = targetDs)
                val gridRows = listOf(
                    ("Alarms" to sum.remindersCount) to ("Tasks" to sum.tasksCount),
                    ("Habits" to sum.habitsCount) to ("Goals" to sum.goalsCount),
                    ("Journals" to sum.journalCount) to ("Events" to sum.eventsCount)
                )

                gridRows.forEach { (first, second) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EntityCountCard(
                            label = first.first,
                            count = first.second,
                            modifier = Modifier.weight(1f)
                        )
                        EntityCountCard(
                            label = second.first,
                            count = second.second,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = extended.line)
                Spacer(modifier = Modifier.height(14.dp))

                // Metadata: Import Date + Sync Status
                Text(
                    text = "Metadata",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Import Date", style = MaterialTheme.typography.bodySmall, color = extended.muted)
                    val importDateStr = if (targetDs.createdAt > 0L) {
                        val sdf = java.text.SimpleDateFormat("MMM dd, yyyy · HH:mm", java.util.Locale.getDefault())
                        sdf.format(java.util.Date(targetDs.createdAt))
                    } else "Default Installation"
                    Text(importDateStr, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sync Status", style = MaterialTheme.typography.bodySmall, color = extended.muted)
                    Text("Local (Persisted)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = extended.good)
                }

                // Consolidated Dataset Actions
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = extended.line)
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Actions",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isActive) {
                        Button(
                            onClick = {
                                onSwitchDataset(targetDs.id)
                                infoTargetDataset = null
                            },
                            shape = AppShapes.Control,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = AppThemeTokens.Control.TouchTarget)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Activate",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val ds = targetDs
                            infoTargetDataset = null
                            coroutineScope.launch {
                                val json = onExportDatasetJson(ds.id)
                                onShareFile("${ds.name.replace(" ", "_")}.json", json)
                            }
                        },
                        shape = AppShapes.Control,
                        border = BorderStroke(1.dp, s.borderStrong),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = AppThemeTokens.Control.TouchTarget)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = s.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Share",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = s.ink,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val ds = targetDs
                            infoTargetDataset = null
                            renameTargetDataset = ds
                            renameInputName = ds.name
                            renameInputDesc = ds.description
                        },
                        shape = AppShapes.Control,
                        border = BorderStroke(1.dp, s.borderStrong),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = AppThemeTokens.Control.TouchTarget)
                    ) {
                        Icon(AppIcons.Edit, contentDescription = null, tint = s.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Rename",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = s.ink,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val ds = targetDs
                            infoTargetDataset = null
                            duplicateTargetDataset = ds
                            duplicateInputName = "${ds.name} (Copy)"
                        },
                        shape = AppShapes.Control,
                        border = BorderStroke(1.dp, s.borderStrong),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = AppThemeTokens.Control.TouchTarget)
                    ) {
                        Icon(AppIcons.Duplicate, contentDescription = null, tint = s.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Duplicate",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = s.ink,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!targetDs.isDefault) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val ds = targetDs
                            infoTargetDataset = null
                            deleteTargetDataset = ds
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Delete Dataset",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactExportAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    Row(
        modifier = modifier
            .heightIn(min = AppThemeTokens.Control.TouchTarget)
            .clip(AppShapes.Control)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = s.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = SettingsTypography.supportingText.copy(fontWeight = FontWeight.Medium),
            color = s.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EntityCountCard(label: String, count: Int, modifier: Modifier = Modifier) {
    val extended = LocalExtendedColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(count.toString(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun MetricBadge(label: String, count: Int, highlight: Boolean = false) {
    val extended = LocalExtendedColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (highlight) extended.good.copy(alpha = 0.12f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "$count $label",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = if (highlight) extended.good else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
