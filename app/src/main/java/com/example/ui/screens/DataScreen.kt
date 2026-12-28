package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.Info
import com.example.ui.components.AppIcons
import com.example.ui.components.AppCardDeleteButton
import com.example.ui.components.AppRadioButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import com.example.ui.components.AppTopBar
import com.example.data.io.DataIOManager
import com.example.data.local.DemoPayload
import com.example.data.model.Dataset
import com.example.data.model.DatasetSummary
import com.example.data.model.ImportValidationReport
import com.example.data.repository.ImportMode
import com.example.ui.theme.LocalExtendedColors
import kotlinx.coroutines.launch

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
    val extended = LocalExtendedColors.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val is24HourFormat = com.example.ui.theme.LocalIs24HourFormat.current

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
    var importTab by remember { mutableStateOf(0) } // 0: JSON, 1: CSV, 2: Alarms Only
    var importInputText by remember { mutableStateOf("") }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var validationReport by remember { mutableStateOf<ImportValidationReport?>(null) }
    var validatedPayload by remember { mutableStateOf<DemoPayload?>(null) }
    var showRawInputForEdit by remember { mutableStateOf(false) }
    var showImportedContentPreview by remember { mutableStateOf(false) }
    var selectedImportMode by remember { mutableStateOf(ImportMode.NEW_DATASET) }
    var importDatasetNameInput by remember { mutableStateOf("Imported Plan") }

    // Export & Sharing State
    var exportFormatTab by remember { mutableStateOf(0) } // 0: Full JSON, 1: Full CSV, 2: Executive Report, 3: Reminders JSON, 4: Reminders CSV
    var exportedPreview by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showExportedContentPreview by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }
    var pendingExportContentToSave by remember { mutableStateOf<String?>(null) }

    // Prompt Center State
    var promptTab by remember { mutableStateOf(0) } // 0: Master Life OS, 1: Alarms & Habits, 2: Schema Spec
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

                // Determine tab based on content or file extension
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

    Column(
        modifier = modifier.screenCanvas()
    ) {
        // Sticky Header
        AppTopBar(
            title = "Datasets",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Active Workspace Card
            item {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Layers,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                ScreenSectionTitle("Current dataset")
                                Text(
                                    text = activeDataset?.name ?: "Current Workspace",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(extended.good.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Alarm, contentDescription = null, tint = extended.good, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Alarms synced", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = extended.good)
                            }
                        }
                    }

                    if (!activeDataset?.description.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = activeDataset?.description ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live dataset metrics
                    activeSummary?.let { sum ->
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MetricBadge(label = "Tasks", count = sum.tasksCount)
                            MetricBadge(label = "Habits", count = sum.habitsCount)
                            MetricBadge(label = "Goals", count = sum.goalsCount)
                            MetricBadge(label = "Events", count = sum.eventsCount)
                            MetricBadge(label = "Alarms", count = sum.remindersCount, highlight = true)
                            MetricBadge(label = "Journal", count = sum.journalCount)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = extended.line.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    val json = onExportJson()
                                    onShareFile("${activeDataset?.name ?: "plan"}.json", json)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = {
                                activeDataset?.let {
                                    duplicateTargetDataset = it
                                    duplicateInputName = "${it.name} (Copy)"
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Duplicate", style = MaterialTheme.typography.labelMedium)
                        }

                        OutlinedButton(
                            onClick = {
                                activeDataset?.let {
                                    renameTargetDataset = it
                                    renameInputName = it.name
                                    renameInputDesc = it.description
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rename", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Section 2: All Life Datasets
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Datasets",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${datasets.size} datasets available",
                                style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                            )
                        }

                        Button(
                            onClick = {
                                newDatasetName = ""
                                newDatasetDesc = ""
                                showNewDatasetDialog = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("create_dataset_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New dataset", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    datasets.forEach { ds ->
                        val isSelected = ds.id == currentDatasetId
                        val summary = datasetSummaries.find { it.dataset.id == ds.id }

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                else MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else extended.line
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else extended.line),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(Icons.Default.Check, contentDescription = "Active", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = ds.name,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            )
                                            if (ds.isDefault) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "DEFAULT",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        if (ds.description.isNotBlank()) {
                                            Text(
                                                text = ds.description,
                                                style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                                            )
                                        }
                                    }

                                    // Action button: 1 compact 3-vertical-dots menu
                                    IconButton(
                                        onClick = { infoTargetDataset = ds },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("dataset_options_${ds.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MoreVert,
                                            contentDescription = "Dataset Options",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onLoadSixMonthPlan,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("load_6month_plan_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Load 6-month plan", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section 3: Import Plans (File Picker + Direct Paste)
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Upload, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Import",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Pick a file or paste data below.",
                        style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Android System File Picker Button
                    Button(
                        onClick = { filePickerLauncher.launch("*/*") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pick_file_button")
                    ) {
                        Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Choose file", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    }

                    selectedFileName?.let { fname ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Selected: $fname", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = extended.line.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Paste data",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TabRow(selectedTabIndex = importTab) {
                        Tab(
                            selected = importTab == 0,
                            onClick = {
                                importTab = 0
                                validationReport = null
                                validatedPayload = null
                            },
                            text = { Text("JSON", style = MaterialTheme.typography.labelMedium) }
                        )
                        Tab(
                            selected = importTab == 1,
                            onClick = {
                                importTab = 1
                                validationReport = null
                                validatedPayload = null
                            },
                            text = { Text("CSV", style = MaterialTheme.typography.labelMedium) }
                        )
                        Tab(
                            selected = importTab == 2,
                            onClick = {
                                importTab = 2
                                validationReport = null
                                validatedPayload = null
                            },
                            text = { Text("Alarms", style = MaterialTheme.typography.labelMedium) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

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
                                        1 -> "Paste CSV bundle table..."
                                        else -> "Paste Reminders JSON or CSV..."
                                    }
                                )
                            },
                            modifier = Modifier.fillMaxWidth().testTag("import_input_field"),
                            minLines = 4,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                when (importTab) {
                                    0 -> importInputText = DataIOManager.getSampleJsonTemplate()
                                    1 -> importInputText = DataIOManager.getSampleCsvTemplate()
                                    else -> importInputText = DataIOManager.getSampleRemindersJsonTemplate()
                                }
                                onShowToast("Sample template pasted")
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Insert Sample", style = MaterialTheme.typography.labelMedium)
                        }

                        Button(
                            onClick = {
                                if (importInputText.isBlank()) {
                                    onShowToast("Paste data or pick a file to validate")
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
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("validate_import_button")
                        ) {
                            Text("Validate", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Validation Report Banner / Compact Card
                    validationReport?.let { report ->
                        Spacer(modifier = Modifier.height(14.dp))
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (report.isValid) extended.good.copy(alpha = 0.10f) else extended.bad.copy(alpha = 0.10f)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (report.isValid) extended.good.copy(alpha = 0.5f) else extended.bad.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            if (report.isValid) Icons.Default.CheckCircle else Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = if (report.isValid) extended.good else extended.bad,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = if (report.isValid) "Plan Validated" else "Validation Issues",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (report.isValid) extended.good else extended.bad
                                            )
                                            Text(
                                                text = report.summary,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (report.isValid && validatedPayload != null) {
                                        OutlinedButton(
                                            onClick = { showImportedContentPreview = !showImportedContentPreview },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = MaterialTheme.colorScheme.surface,
                                                contentColor = MaterialTheme.colorScheme.primary
                                            ),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                text = if (showImportedContentPreview) "Hide" else "View Content",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                if (report.isValid) {
                                    Spacer(modifier = Modifier.height(10.dp))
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

                                // Expandable Content Viewer
                                if (showImportedContentPreview && validatedPayload != null) {
                                    val payload = validatedPayload!!
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = extended.line.copy(alpha = 0.6f))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surface)
                                            .border(1.dp, extended.line, RoundedCornerShape(10.dp))
                                            .padding(10.dp)
                                            .heightIn(max = 220.dp)
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Import summary",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        if (payload.tasks.isNotEmpty()) {
                                            Text(
                                                text = "Tasks (${payload.tasks.size}): " + payload.tasks.take(4).joinToString(", ") { it.title } + if (payload.tasks.size > 4) " (+${payload.tasks.size - 4} more)" else "",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        if (payload.reminders.isNotEmpty()) {
                                            Text(
                                                text = "Alarms & Reminders (${payload.reminders.size}): " + payload.reminders.take(4).joinToString(", ") { "${com.example.data.local.DateUtils.formatTime(it.time, is24HourFormat)} ${it.title}" } + if (payload.reminders.size > 4) " (+${payload.reminders.size - 4} more)" else "",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        if (payload.habits.isNotEmpty()) {
                                            Text(
                                                text = "Habits (${payload.habits.size}): " + payload.habits.take(4).joinToString(", ") { it.name } + if (payload.habits.size > 4) " (+${payload.habits.size - 4} more)" else "",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        if (payload.goals.isNotEmpty()) {
                                            Text(
                                                text = "Goals (${payload.goals.size}): " + payload.goals.take(3).joinToString(", ") { it.title } + if (payload.goals.size > 3) " (+${payload.goals.size - 3} more)" else "",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                if (report.warnings.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    report.warnings.forEach { w ->
                                        Text(text = "• $w", style = MaterialTheme.typography.labelMedium, color = extended.warn)
                                    }
                                }

                                if (report.errors.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    report.errors.forEach { e ->
                                        Text(text = "• $e", style = MaterialTheme.typography.labelMedium, color = extended.bad)
                                    }
                                }
                            }
                        }

                        if (report.isValid && validatedPayload != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Destination:",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppRadioButton(
                                    selected = selectedImportMode == ImportMode.NEW_DATASET,
                                    onClick = { selectedImportMode = ImportMode.NEW_DATASET }
                                )
                                Text("Create new dataset", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }

                            if (selectedImportMode == ImportMode.NEW_DATASET) {
                                OutlinedTextField(
                                    value = importDatasetNameInput,
                                    onValueChange = { importDatasetNameInput = it },
                                    label = { Text("New Dataset Name") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 28.dp),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppRadioButton(
                                    selected = selectedImportMode == ImportMode.MERGE_CURRENT,
                                    onClick = { selectedImportMode = ImportMode.MERGE_CURRENT }
                                )
                                Text("Merge into active dataset (${activeDataset?.name})", style = MaterialTheme.typography.bodySmall)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppRadioButton(
                                    selected = selectedImportMode == ImportMode.REPLACE_CURRENT,
                                    onClick = { selectedImportMode = ImportMode.REPLACE_CURRENT }
                                )
                                Text("Replace active dataset completely", style = MaterialTheme.typography.bodySmall)
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    validatedPayload?.let { payload ->
                                        onExecuteImport(payload, selectedImportMode, importDatasetNameInput)
                                        importInputText = ""
                                        validationReport = null
                                        validatedPayload = null
                                        selectedFileName = null
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("confirm_import_button")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Import", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        // Section 4: AI Life Strategy & Master Prompts
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Prompts",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Copy prompts to AI models to generate plans, then import the file.",
                        style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TabRow(selectedTabIndex = promptTab) {
                        Tab(
                            selected = promptTab == 0,
                            onClick = { promptTab = 0 },
                            text = { Text("Life OS Plan", style = MaterialTheme.typography.labelMedium) }
                        )
                        Tab(
                            selected = promptTab == 1,
                            onClick = { promptTab = 1 },
                            text = { Text("Alarms & Habits", style = MaterialTheme.typography.labelMedium) }
                        )
                        Tab(
                            selected = promptTab == 2,
                            onClick = { promptTab = 2 },
                            text = { Text("Schema", style = MaterialTheme.typography.labelMedium) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val promptText = when (promptTab) {
                        0 -> DataIOManager.getMasterPromptForAI()
                        1 -> DataIOManager.getMasterPromptForRemindersAI()
                        else -> DataIOManager.getCompleteSchemaDocumentation()
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(0.5.dp, extended.line, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = promptText.take(600) + "...",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(promptText))
                                onShowToast("Prompt copied")
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("copy_ai_prompt_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy prompt", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(0.7f)
                        ) {
                            Text("Copy schema", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            contractReport = DataIOManager.verifySchemaContractSynchronization()
                            onShowToast(if (contractReport?.first == true) "✓ Schema Synchronized" else "Contract check completed")
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("verify_schema_contract_button")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Verify schema", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }

                    contractReport?.let { (isSynced, lines) ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSynced) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                            ),
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, if (isSynced) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isSynced) "✓ Schema Synchronized" else "⚠ Schema Discrepancy",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSynced) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                lines.forEach { line ->
                                    Text(text = line, style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 5: Export & Sharing Hub
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Export (${activeDataset?.name})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Export data to JSON or CSV, share, or save to storage.",
                        style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TabRow(selectedTabIndex = exportFormatTab) {
                        Tab(
                            selected = exportFormatTab == 0,
                            onClick = { exportFormatTab = 0 },
                            text = { Text("JSON", style = MaterialTheme.typography.labelMedium) }
                        )
                        Tab(
                            selected = exportFormatTab == 1,
                            onClick = { exportFormatTab = 1 },
                            text = { Text("CSV", style = MaterialTheme.typography.labelMedium) }
                        )
                        Tab(
                            selected = exportFormatTab == 2,
                            onClick = { exportFormatTab = 2 },
                            text = { Text("Report", style = MaterialTheme.typography.labelMedium) }
                        )
                        Tab(
                            selected = exportFormatTab == 3,
                            onClick = { exportFormatTab = 3 },
                            text = { Text("Alarms JSON", style = MaterialTheme.typography.labelMedium) }
                        )
                        Tab(
                            selected = exportFormatTab == 4,
                            onClick = { exportFormatTab = 4 },
                            text = { Text("Alarms CSV", style = MaterialTheme.typography.labelMedium) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Action 1: Share File (Intent.ACTION_SEND)
                        Button(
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
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("share_export_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }

                        // Action 2: Save to Device (File Picker)
                        OutlinedButton(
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
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("save_export_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save", style = MaterialTheme.typography.labelMedium)
                        }

                        // Action 3: Copy to Clipboard
                        OutlinedButton(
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
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("copy_export_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    if (isExporting) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Preparing export...", style = MaterialTheme.typography.labelMedium, color = extended.muted)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = extended.line.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onLoadDemo,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("load_demo_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Load Demo", style = MaterialTheme.typography.labelMedium)
                        }

                        Button(
                            onClick = { showResetConfirmDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extended.bad.copy(alpha = 0.14f),
                                contentColor = extended.bad
                            ),
                            modifier = Modifier.weight(1f).testTag("reset_all_button")
                        ) {
                            Text("Clear Workspace", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Exported Content Preview (Compact by default with explicit View Content action)
        exportedPreview?.let { (title, content) ->
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$title Ready",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = { showExportedContentPreview = !showExportedContentPreview },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(if (showExportedContentPreview) "Hide" else "View Content", style = MaterialTheme.typography.labelMedium)
                                }

                                Button(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(content))
                                        onShowToast("Copied to clipboard")
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (showExportedContentPreview) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = extended.line.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = content,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 200.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .padding(10.dp)
                                    .verticalScroll(rememberScrollState())
                            )
                        }
                    }
                }
            }
        }

        // Section 6: Diagnostics & Self-Test
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Diagnostics",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Check stored data for errors.",
                        style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { selfTestOutput = onRunSelfTest() },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("run_selftest_button")
                    ) {
                        Text("Run test", fontWeight = FontWeight.Bold)
                    }

                    if (selfTestOutput.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(0.5.dp, extended.line, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = selfTestOutput,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(64.dp))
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!isActive) {
                        Button(
                            onClick = {
                                onSwitchDataset(targetDs.id)
                                infoTargetDataset = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Activate",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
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
                            renameTargetDataset = ds
                            renameInputName = ds.name
                            renameInputDesc = ds.description
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(AppIcons.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Rename",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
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
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(AppIcons.Duplicate, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Duplicate",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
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
