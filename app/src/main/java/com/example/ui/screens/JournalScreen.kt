package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import com.example.ui.components.GlobalScreenTransitions
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignLeft
import androidx.compose.material.icons.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DateUtils
import com.example.data.model.JournalEntry
import com.example.ui.components.AppActiveFiltersSummary
import com.example.ui.components.AppActiveSortSummary
import com.example.ui.components.AppCardSelectionBadge
import com.example.ui.components.AppFilterBar
import com.example.ui.components.AppDropdownFilterButton
import com.example.ui.components.AppFilterDrawer
import com.example.ui.components.AppTopBar
import com.example.ui.components.GlobalSortDrawer
import com.example.ui.components.GlobalSortEngine
import com.example.ui.components.GlobalSortState
import com.example.ui.components.keyboardAwareFooterInsets
import com.example.ui.components.MultiSelectState
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.LocalIs24HourFormat
import org.json.JSONArray
import org.json.JSONObject

// ---------------------------------------------------------------------------
// STRUCTURED RICH-TEXT DATA MODELS
// ---------------------------------------------------------------------------

enum class ParagraphStyleType {
    BODY,
    TITLE,      // Document Title / H1 style
    HEADING,    // Section Heading (H2)
    SUBHEADING, // Subheading (H3)
    BULLET,     // Bullet List item
    NUMBER      // Numbered List item
}

enum class AlignmentType {
    LEFT,
    CENTER,
    RIGHT
}

data class RichSpanRange(
    val start: Int,
    val end: Int,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false
)

data class ParagraphInfo(
    val lineIndex: Int,
    val paragraphType: ParagraphStyleType = ParagraphStyleType.BODY,
    val alignment: AlignmentType = AlignmentType.LEFT
)

data class RichNoteDocument(
    val title: String = "",
    val plainText: String = "",
    val spans: List<RichSpanRange> = emptyList(),
    val paragraphs: List<ParagraphInfo> = emptyList()
)

// ---------------------------------------------------------------------------
// SERIALIZATION & DESERIALIZATION HELPERS
// ---------------------------------------------------------------------------

fun serializeDocument(title: String, doc: RichNoteDocument): String {
    val json = JSONObject()
    json.put("v", 1)
    json.put("title", title)
    json.put("text", doc.plainText)

    val spansArr = JSONArray()
    doc.spans.forEach { s ->
        val sj = JSONObject()
        sj.put("s", s.start)
        sj.put("e", s.end)
        if (s.isBold) sj.put("b", true)
        if (s.isItalic) sj.put("i", true)
        if (s.isUnderline) sj.put("u", true)
        spansArr.put(sj)
    }
    json.put("spans", spansArr)

    val pArr = JSONArray()
    doc.paragraphs.forEach { p ->
        if (p.paragraphType != ParagraphStyleType.BODY || p.alignment != AlignmentType.LEFT) {
            val pj = JSONObject()
            pj.put("idx", p.lineIndex)
            pj.put("type", p.paragraphType.name)
            pj.put("align", p.alignment.name)
            pArr.put(pj)
        }
    }
    json.put("paragraphs", pArr)

    return json.toString()
}

fun deserializeDocument(rawTitle: String, rawText: String): RichNoteDocument {
    if (rawText.trim().startsWith("{") && rawText.contains("\"v\":")) {
        try {
            val json = JSONObject(rawText)
            val title = json.optString("title", rawTitle)
            val text = json.optString("text", "")

            val spansList = mutableListOf<RichSpanRange>()
            val spansArr = json.optJSONArray("spans")
            if (spansArr != null) {
                for (i in 0 until spansArr.length()) {
                    val sj = spansArr.getJSONObject(i)
                    spansList.add(
                        RichSpanRange(
                            start = sj.optInt("s", 0),
                            end = sj.optInt("e", 0),
                            isBold = sj.optBoolean("b", false),
                            isItalic = sj.optBoolean("i", false),
                            isUnderline = sj.optBoolean("u", false)
                        )
                    )
                }
            }

            val pList = mutableListOf<ParagraphInfo>()
            val pArr = json.optJSONArray("paragraphs")
            if (pArr != null) {
                for (i in 0 until pArr.length()) {
                    val pj = pArr.getJSONObject(i)
                    val pTypeStr = pj.optString("type", "BODY")
                    val pAlignStr = pj.optString("align", "LEFT")
                    pList.add(
                        ParagraphInfo(
                            lineIndex = pj.optInt("idx", i),
                            paragraphType = try { ParagraphStyleType.valueOf(pTypeStr) } catch (_: Exception) { ParagraphStyleType.BODY },
                            alignment = try { AlignmentType.valueOf(pAlignStr) } catch (_: Exception) { AlignmentType.LEFT }
                        )
                    )
                }
            }

            return RichNoteDocument(
                title = if (title.isNotBlank()) title else rawTitle,
                plainText = text,
                spans = spansList,
                paragraphs = pList
            )
        } catch (_: Exception) {
            // Fallback
        }
    }

    // Fallback for plain text or legacy entries
    val cleanText = rawText
        .replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
        .replace(Regex("<u>(.*?)</u>"), "$1")
        .replace(Regex("#+\\s*"), "")

    return RichNoteDocument(
        title = rawTitle,
        plainText = cleanText,
        spans = emptyList(),
        paragraphs = emptyList()
    )
}

fun getCleanPreviewText(rawText: String): String {
    if (rawText.trim().startsWith("{") && rawText.contains("\"v\":")) {
        try {
            val json = JSONObject(rawText)
            val text = json.optString("text", "")
            if (text.isNotBlank()) return text
        } catch (_: Exception) {}
    }

    // Clean any legacy markdown or JSON artifacts
    return rawText
        .replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
        .replace(Regex("<u>(.*?)</u>"), "$1")
        .replace(Regex("#+\\s*"), "")
        .replace(Regex("^•\\s*"), "")
}

@Composable
fun RichNoteReadOnlyViewer(
    title: String,
    rawText: String,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE
) {
    val colorScheme = MaterialTheme.colorScheme
    val doc = remember(title, rawText) { deserializeDocument(title, rawText) }

    val annotated = remember(doc, colorScheme) {
        buildAnnotatedString {
            val bodyText = doc.plainText
            append(bodyText)

            // Apply Spans (Bold, Italic, Underline)
            doc.spans.forEach { span ->
                val start = span.start.coerceIn(0, bodyText.length)
                val end = span.end.coerceIn(0, bodyText.length)
                if (start < end) {
                    val fontStyle = if (span.isItalic) FontStyle.Italic else null
                    val fontWeight = if (span.isBold) FontWeight.Bold else null
                    val textDecoration = if (span.isUnderline) TextDecoration.Underline else null

                    addStyle(
                        SpanStyle(
                            fontWeight = fontWeight,
                            fontStyle = fontStyle,
                            textDecoration = textDecoration
                        ),
                        start,
                        end
                    )
                }
            }

            // Apply Paragraph styles (Headings, Bullets, Numbers)
            val lines = bodyText.split('\n')
            var lineStart = 0
            lines.forEachIndexed { index, line ->
                val lineEnd = lineStart + line.length
                val pInfo = doc.paragraphs.find { it.lineIndex == index } ?: ParagraphInfo(index)

                val paragraphStyle = when (pInfo.paragraphType) {
                    ParagraphStyleType.TITLE -> SpanStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                    ParagraphStyleType.HEADING -> SpanStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                    ParagraphStyleType.SUBHEADING -> SpanStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.secondary
                    )
                    else -> SpanStyle(fontSize = 14.sp)
                }

                if (lineStart <= lineEnd && lineEnd <= bodyText.length) {
                    addStyle(paragraphStyle, lineStart, lineEnd)
                }

                lineStart = lineEnd + 1
            }
        }
    }

    Column(modifier = modifier) {
        if (doc.title.isNotBlank()) {
            Text(
                text = doc.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
        }
        Text(
            text = annotated,
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            ),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ---------------------------------------------------------------------------
// VISUAL TRANSFORMATION FOR RICH TEXT RENDERING
// ---------------------------------------------------------------------------

class RichTextVisualTransformation(
    private val spans: List<RichSpanRange>,
    private val paragraphs: List<ParagraphInfo>,
    private val colorScheme: ColorScheme
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val rawText = text.text
        val annotated = buildAnnotatedString {
            append(rawText)

            // Apply Spans (Bold, Italic, Underline)
            spans.forEach { span ->
                val start = span.start.coerceIn(0, rawText.length)
                val end = span.end.coerceIn(0, rawText.length)
                if (start < end) {
                    val fontStyle = if (span.isItalic) FontStyle.Italic else null
                    val fontWeight = if (span.isBold) FontWeight.Bold else null
                    val textDecoration = if (span.isUnderline) TextDecoration.Underline else null

                    addStyle(
                        SpanStyle(
                            fontWeight = fontWeight,
                            fontStyle = fontStyle,
                            textDecoration = textDecoration
                        ),
                        start,
                        end
                    )
                }
            }

            // Apply Line / Paragraph Headings
            val lines = rawText.split('\n')
            var lineStart = 0
            lines.forEachIndexed { index, line ->
                val lineEnd = lineStart + line.length
                val pInfo = paragraphs.find { it.lineIndex == index } ?: ParagraphInfo(index)

                val paragraphStyle = when (pInfo.paragraphType) {
                    ParagraphStyleType.TITLE -> SpanStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                    ParagraphStyleType.HEADING -> SpanStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                    ParagraphStyleType.SUBHEADING -> SpanStyle(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.secondary
                    )
                    else -> SpanStyle(fontSize = 16.sp)
                }

                if (lineStart <= lineEnd && lineEnd <= rawText.length) {
                    addStyle(paragraphStyle, lineStart, lineEnd)
                }

                lineStart = lineEnd + 1
            }
        }

        return TransformedText(annotated, OffsetMapping.Identity)
    }
}

// ---------------------------------------------------------------------------
// JOURNAL SCREEN COMPOSABLE
// ---------------------------------------------------------------------------

@Composable
fun JournalScreen(
    entries: List<JournalEntry>,
    onSaveEntry: (title: String, text: String) -> Unit,
    onUpdateEntry: (id: String, date: String, title: String, text: String) -> Unit = { _, _, _, _ -> },
    onDeleteEntry: (String) -> Unit = {},
    contextualDate: String = DateUtils.today(),
    multiSelectState: MultiSelectState = MultiSelectState(),
    onStartMultiSelect: (String, String) -> Unit = { _, _ -> },
    onToggleSelection: (String) -> Unit = {},
    onToggleSelectAll: ((List<String>) -> Unit)? = null,
    onClearMultiSelect: (() -> Unit)? = null,
    onEditingStateChange: (Boolean) -> Unit = {},
    initialEntryId: String? = null,
    onClearInitialEntryId: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var editorMode by rememberSaveable { mutableStateOf(false) }
    var activeEditingEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeEditingDate by rememberSaveable { mutableStateOf(contextualDate) }
    var initialTitleForEditor by rememberSaveable { mutableStateOf("") }
    var initialTextForEditor by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(initialEntryId) {
        if (initialEntryId != null) {
            val entry = entries.find { it.id == initialEntryId }
            if (entry != null) {
                activeEditingEntryId = entry.id
                activeEditingDate = entry.date
                initialTitleForEditor = entry.title
                initialTextForEditor = entry.text
                editorMode = true
                onClearInitialEntryId()
            }
        }
    }

    LaunchedEffect(editorMode) {
        onEditingStateChange(editorMode)
    }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            onEditingStateChange(false)
        }
    }

    var lastActiveEntryId by remember { mutableStateOf<String?>(null) }
    var lastActiveDate by remember { mutableStateOf(contextualDate) }
    var lastInitialTitle by remember { mutableStateOf("") }
    var lastInitialText by remember { mutableStateOf("") }

    LaunchedEffect(editorMode) {
        if (editorMode) {
            lastActiveEntryId = activeEditingEntryId
            lastActiveDate = activeEditingDate
            lastInitialTitle = initialTitleForEditor
            lastInitialText = initialTextForEditor
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        JournalListingView(
            entries = entries,
            multiSelectState = multiSelectState,
            onStartMultiSelect = onStartMultiSelect,
            onToggleSelection = onToggleSelection,
            onToggleSelectAll = onToggleSelectAll,
            onClearMultiSelect = onClearMultiSelect,
            onOpenCreate = {
                activeEditingEntryId = null
                activeEditingDate = contextualDate
                initialTitleForEditor = ""
                initialTextForEditor = ""
                editorMode = true
            },
            onOpenEdit = { entry ->
                activeEditingEntryId = entry.id
                activeEditingDate = entry.date
                initialTitleForEditor = entry.title
                initialTextForEditor = entry.text
                editorMode = true
            },
            onBack = onBack,
            modifier = Modifier.fillMaxSize()
        )

        AnimatedVisibility(
            visible = editorMode,
            enter = GlobalScreenTransitions.FullScreenFormEnterTransition,
            exit = GlobalScreenTransitions.FullScreenFormExitTransition,
            modifier = Modifier.fillMaxSize()
        ) {
            val effEntryId = activeEditingEntryId ?: lastActiveEntryId
            val currentEntry = entries.find { it.id == effEntryId }
            val now = System.currentTimeMillis()
            JournalNotepadEditor(
                initialTitle = if (currentEntry != null) currentEntry.title else if (activeEditingEntryId != null) initialTitleForEditor else lastInitialTitle,
                initialText = if (currentEntry != null) currentEntry.text else if (activeEditingEntryId != null) initialTextForEditor else lastInitialText,
                initialDate = if (currentEntry != null) currentEntry.date else if (activeEditingEntryId != null) activeEditingDate else lastActiveDate,
                initialCreatedAt = currentEntry?.createdAt ?: now,
                initialUpdatedAt = currentEntry?.updatedAt ?: now,
                onSave = { date, title, serializedText ->
                    if (currentEntry != null) {
                        onUpdateEntry(currentEntry.id, date, title, serializedText)
                    } else {
                        onSaveEntry(title, serializedText)
                    }
                    editorMode = false
                    activeEditingEntryId = null
                },
                onClose = {
                    editorMode = false
                    activeEditingEntryId = null
                    onEditingStateChange(false)
                }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// JOURNAL LISTING VIEW
// ---------------------------------------------------------------------------

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun JournalListingView(
    entries: List<JournalEntry>,
    multiSelectState: MultiSelectState,
    onStartMultiSelect: (String, String) -> Unit,
    onToggleSelection: (String) -> Unit,
    onToggleSelectAll: ((List<String>) -> Unit)? = null,
    onClearMultiSelect: (() -> Unit)? = null,
    onOpenCreate: () -> Unit,
    onOpenEdit: (JournalEntry) -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val is24Hour = LocalIs24HourFormat.current
    val view = LocalView.current
    val inSelectionMode = multiSelectState.isActive && multiSelectState.entityType == "journal"

    var searchQuery by remember { mutableStateOf("") }
    var dateFilter by remember { mutableStateOf("all") }
    var showFilterDrawer by remember { mutableStateOf(false) }
    val sortOptions = remember { GlobalSortEngine.getJournalSortOptions() }
    var sortState by remember { mutableStateOf(GlobalSortState()) }
    var isSortExpanded by remember { mutableStateOf(false) }

    val todayStr = remember { DateUtils.today() }

    val activeFilterCount = if (dateFilter != "all") 1 else 0
    val isFilterActive = searchQuery.isNotBlank() || activeFilterCount > 0

    val filteredEntries = remember(entries, searchQuery, dateFilter) {
        entries.filter { entry ->
            val cleanText = getCleanPreviewText(entry.text)
            val matchesSearch = searchQuery.isBlank() ||
                entry.title.contains(searchQuery, ignoreCase = true) ||
                cleanText.contains(searchQuery, ignoreCase = true)
            val matchesDate = when (dateFilter.lowercase()) {
                "today" -> entry.date == todayStr
                "week" -> entry.date >= DateUtils.offsetDate(-7)
                "month" -> entry.date >= DateUtils.offsetDate(-30)
                else -> true
            }
            matchesSearch && matchesDate
        }
    }

    val displayEntries = remember(filteredEntries, sortState, sortOptions) {
        GlobalSortEngine.applySort(
            items = filteredEntries,
            sortState = sortState,
            options = sortOptions,
            getCreatedTime = { if (it.updatedAt > 0L) it.updatedAt else it.createdAt },
            getId = { it.id }
        )
    }

    val activeFiltersSummary = mutableListOf<String>()
    if (dateFilter != "all") {
        activeFiltersSummary.add(
            when (dateFilter) {
                "today" -> "Today"
                "week" -> "This Week"
                "month" -> "This Month"
                else -> dateFilter
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val displayedJournalIds = remember(displayEntries) { displayEntries.map { it.id } }
        // Sticky Header with Title and '+' action
        AppTopBar(
            title = "Daily Journal",
            onBack = onBack,
            multiSelectState = multiSelectState,
            allDisplayedIds = displayedJournalIds,
            onSelectAllToggle = { onToggleSelectAll?.invoke(displayedJournalIds) },
            onClearMultiSelect = onClearMultiSelect,
            actions = {
                if (!inSelectionMode) {
                    com.example.ui.components.AppCircularIconButton(
                        icon = com.example.ui.components.AppIcons.Add,
                        contentDescription = "New Note",
                        onClick = onOpenCreate,
                        style = com.example.ui.components.CircularButtonStyle.Tinted,
                        modifier = Modifier.testTag("create_journal_entry_header_button")
                    )
                }
            }
        )

        // Unified Filter Bar
        AppFilterBar(
            searchQuery = searchQuery,
            onSearchChange = { searchQuery = it },
            isFilterDrawerOpen = showFilterDrawer,
            onToggleFilterDrawer = { showFilterDrawer = !showFilterDrawer },
            activeFilterCount = activeFilterCount,
            searchPlaceholder = "Search notes...",
            searchTestTag = "journal_search_input",
            toggleTestTag = "filter_toggle_button",
            isSortExpanded = isSortExpanded,
            onToggleSort = { isSortExpanded = !isSortExpanded },
            isSortActive = !sortState.isDefault()
        )

        // Removable applied-filter chips
        val activeFilterChips = buildList {
            if (dateFilter != "all") {
                val label = when (dateFilter) {
                    "today" -> "Today"
                    "week" -> "This Week"
                    "month" -> "This Month"
                    else -> dateFilter.replaceFirstChar { it.uppercase() }
                }
                add(com.example.ui.components.ActiveFilterChip(label) { dateFilter = "all" })
            }
        }
        AppActiveFiltersSummary(
            chips = activeFilterChips,
            onClearAll = {
                dateFilter = "all"
            }
        )

        // Filter Bottom Sheet (draft state committed only on Apply filters)
        var draftDateFilter by remember(showFilterDrawer, dateFilter) { mutableStateOf(dateFilter) }

        AppFilterDrawer(
            visible = showFilterDrawer,
            hasActiveFilters = draftDateFilter != "all",
            onDismiss = { showFilterDrawer = false },
            onResetAll = {
                draftDateFilter = "all"
            },
            onApply = {
                dateFilter = draftDateFilter
            },
            detailedFiltersContent = {
                AppDropdownFilterButton(
                    label = "Date",
                    selectedValue = draftDateFilter,
                    options = listOf(
                        "all" to "All time",
                        "today" to "Today",
                        "week" to "This week",
                        "month" to "This month"
                    ),
                    onOptionSelected = { draftDateFilter = it },
                    isHighlighted = draftDateFilter != "all",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )

        // Global Sort Drawer
        GlobalSortDrawer(
            visible = isSortExpanded,
            sortState = sortState,
            options = sortOptions,
            onSortStateChange = { sortState = it },
            onClose = { isSortExpanded = false },
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
        )

        // Active Sort Indicator Badge
        AppActiveSortSummary(
            sortState = sortState,
            options = sortOptions,
            onResetSort = { sortState = GlobalSortState() }
        )

        // Scrollable Notes List
        val listState = com.example.ui.components.rememberPreservedLazyListState(
            itemCount = displayEntries.size,
            filterOrSortKey = displayEntries
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (displayEntries.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, extended.line),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EditNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = if (entries.isEmpty()) "No journal entries yet" else "No matching notes found",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (entries.isEmpty()) "Tap '+' above to write your first reflection." else "Try adjusting your search query or date filter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (entries.isEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onOpenCreate,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.testTag("create_note_empty_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Write Note", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                items(displayEntries, key = { it.id }) { entry ->
                    val isSelected = multiSelectState.isSelected(entry.id)
                    val cleanText = getCleanPreviewText(entry.text)
                    val cardBorder = if (isSelected) {
                        BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, extended.line)
                    }
                    val cardContainerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }

                    // Requirement 9: Last save date/time
                    val lastSaveTime = entry.updatedAt.takeIf { it > 0L } ?: entry.createdAt
                    val formattedLastSave = remember(lastSaveTime, is24Hour) {
                        DateUtils.formatLastSaveTimestamp(lastSaveTime, is24Hour)
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
                        border = cardBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {
                                    if (inSelectionMode) {
                                        onToggleSelection(entry.id)
                                    } else {
                                        onOpenEdit(entry)
                                    }
                                },
                                onLongClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    if (!inSelectionMode) {
                                        onStartMultiSelect("journal", entry.id)
                                    } else {
                                        onToggleSelection(entry.id)
                                    }
                                }
                            )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // TOP ROW: Title on Left, Last Save Date/Time on Right
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppCardSelectionBadge(
                                        isSelected = isSelected,
                                        inSelectionMode = inSelectionMode
                                    )

                                    Text(
                                        text = entry.title.ifBlank { "Untitled Note" },
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(
                                    text = formattedLastSave,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // SUBTITLE: Actual inner content/preview max 2 lines
                            Text(
                                text = cleanText.ifBlank { "No additional text" },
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
            }
        }
    }
}

// ---------------------------------------------------------------------------
// RICH-TEXT SAMSUNG NOTES STYLE NOTEPAD EDITOR
// ---------------------------------------------------------------------------

@Composable
fun JournalNotepadEditor(
    initialTitle: String,
    initialText: String,
    initialDate: String,
    initialCreatedAt: Long = System.currentTimeMillis(),
    initialUpdatedAt: Long = System.currentTimeMillis(),
    onSave: (date: String, title: String, serializedText: String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    // Parse initial document structure
    val initialDoc = remember(initialTitle, initialText) {
        deserializeDocument(initialTitle, initialText)
    }

    var noteTitle by remember { mutableStateOf(initialDoc.title) }
    var bodyValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = initialDoc.plainText,
                selection = TextRange(initialDoc.plainText.length)
            )
        )
    }

    val activeSpans = remember { mutableStateListOf<RichSpanRange>().apply { addAll(initialDoc.spans) } }
    val activeParagraphs = remember { mutableStateListOf<ParagraphInfo>().apply { addAll(initialDoc.paragraphs) } }

    var activeAlignment by remember { mutableStateOf(AlignmentType.LEFT) }
    var isBoldToggled by remember { mutableStateOf(false) }
    var isItalicToggled by remember { mutableStateOf(false) }
    var isUnderlineToggled by remember { mutableStateOf(false) }

    var noteDate by remember { mutableStateOf(initialDate) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val hasUnsavedChanges = noteTitle != initialDoc.title || bodyValue.text != initialDoc.plainText || noteDate != initialDate

    // Undo / Redo History Stack
    data class EditorHistoryState(
        val title: String,
        val textValue: TextFieldValue,
        val spans: List<RichSpanRange>,
        val paragraphs: List<ParagraphInfo>
    )

    val undoStack = remember { mutableStateListOf<EditorHistoryState>() }
    val redoStack = remember { mutableStateListOf<EditorHistoryState>() }

    fun pushHistory() {
        undoStack.add(
            EditorHistoryState(
                title = noteTitle,
                textValue = bodyValue,
                spans = activeSpans.toList(),
                paragraphs = activeParagraphs.toList()
            )
        )
        redoStack.clear()
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            val prev = undoStack.removeAt(undoStack.size - 1)
            redoStack.add(
                EditorHistoryState(
                    title = noteTitle,
                    textValue = bodyValue,
                    spans = activeSpans.toList(),
                    paragraphs = activeParagraphs.toList()
                )
            )
            noteTitle = prev.title
            bodyValue = prev.textValue
            activeSpans.clear()
            activeSpans.addAll(prev.spans)
            activeParagraphs.clear()
            activeParagraphs.addAll(prev.paragraphs)
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            val next = redoStack.removeAt(redoStack.size - 1)
            undoStack.add(
                EditorHistoryState(
                    title = noteTitle,
                    textValue = bodyValue,
                    spans = activeSpans.toList(),
                    paragraphs = activeParagraphs.toList()
                )
            )
            noteTitle = next.title
            bodyValue = next.textValue
            activeSpans.clear()
            activeSpans.addAll(next.spans)
            activeParagraphs.clear()
            activeParagraphs.addAll(next.paragraphs)
        }
    }

    // Smart Continuous Text Change & Bullet List Handling (Requirement 4)
    fun onBodyValueChange(newValue: TextFieldValue) {
        val oldText = bodyValue.text
        val newText = newValue.text

        // Detect if Enter was pressed
        if (newText.length == oldText.length + 1 && newValue.selection.start > 0) {
            val insertedIndex = newValue.selection.start - 1
            if (insertedIndex < newText.length && newText[insertedIndex] == '\n') {
                val lines = oldText.substring(0, insertedIndex).split('\n')
                val prevLineIndex = lines.size - 1
                val prevLineContent = lines.lastOrNull() ?: ""

                val prevPInfo = activeParagraphs.find { it.lineIndex == prevLineIndex }
                val isBulletLine = prevPInfo?.paragraphType == ParagraphStyleType.BULLET || prevLineContent.startsWith("• ")
                val isNumberedLine = prevPInfo?.paragraphType == ParagraphStyleType.NUMBER || prevLineContent.matches("^\\d+\\.\\s*.*".toRegex())

                if (isBulletLine) {
                    val cleanPrevContent = prevLineContent.removePrefix("• ").trim()
                    if (cleanPrevContent.isEmpty()) {
                        // Empty bullet + Enter = Exit bullet list!
                        pushHistory()
                        activeParagraphs.removeAll { it.lineIndex == prevLineIndex }
                        val lineStart = oldText.lastIndexOf('\n', (insertedIndex - 1).coerceAtLeast(0)) + 1
                        val unwrapped = oldText.substring(0, lineStart) + oldText.substring(insertedIndex)
                        bodyValue = TextFieldValue(unwrapped, TextRange(lineStart))
                        return
                    } else {
                        // Continue Bullet List automatically
                        pushHistory()
                        val nextPrefix = "• "
                        val addedText = newText.substring(0, insertedIndex + 1) + nextPrefix + newText.substring(insertedIndex + 1)
                        val nextSelection = TextRange(insertedIndex + 1 + nextPrefix.length)
                        activeParagraphs.add(ParagraphInfo(lineIndex = prevLineIndex + 1, paragraphType = ParagraphStyleType.BULLET))
                        bodyValue = TextFieldValue(addedText, nextSelection)
                        return
                    }
                } else if (isNumberedLine) {
                    val cleanPrevContent = prevLineContent.replace("^\\d+\\.\\s*".toRegex(), "").trim()
                    if (cleanPrevContent.isEmpty()) {
                        // Empty number + Enter = Exit numbered list!
                        pushHistory()
                        activeParagraphs.removeAll { it.lineIndex == prevLineIndex }
                        val lineStart = oldText.lastIndexOf('\n', (insertedIndex - 1).coerceAtLeast(0)) + 1
                        val unwrapped = oldText.substring(0, lineStart) + oldText.substring(insertedIndex)
                        bodyValue = TextFieldValue(unwrapped, TextRange(lineStart))
                        return
                    } else {
                        // Continue Numbered List automatically
                        pushHistory()
                        val currentNum = prevLineContent.takeWhile { it.isDigit() }.toIntOrNull() ?: 1
                        val nextNum = currentNum + 1
                        val nextPrefix = "$nextNum. "
                        val addedText = newText.substring(0, insertedIndex + 1) + nextPrefix + newText.substring(insertedIndex + 1)
                        val nextSelection = TextRange(insertedIndex + 1 + nextPrefix.length)
                        activeParagraphs.add(ParagraphInfo(lineIndex = prevLineIndex + 1, paragraphType = ParagraphStyleType.NUMBER))
                        bodyValue = TextFieldValue(addedText, nextSelection)
                        return
                    }
                }
            }
        }

        if (oldText != newText) {
            pushHistory()
            // If typing new characters while formatting toggles are active, create/extend span
            if (newText.length > oldText.length && (isBoldToggled || isItalicToggled || isUnderlineToggled)) {
                val addedLength = newText.length - oldText.length
                val addedEnd = newValue.selection.start
                val addedStart = (addedEnd - addedLength).coerceAtLeast(0)
                if (addedStart < addedEnd) {
                    activeSpans.add(
                        RichSpanRange(
                            start = addedStart,
                            end = addedEnd,
                            isBold = isBoldToggled,
                            isItalic = isItalicToggled,
                            isUnderline = isUnderlineToggled
                        )
                    )
                }
            }
        }

        bodyValue = newValue
    }

    // Formatting Actions
    fun applySpanToSelection(isBold: Boolean = false, isItalic: Boolean = false, isUnderline: Boolean = false) {
        val sel = bodyValue.selection
        if (sel.start != sel.end) {
            pushHistory()
            val start = minOf(sel.start, sel.end)
            val end = maxOf(sel.start, sel.end)

            val existing = activeSpans.find { it.start == start && it.end == end }
            if (existing != null) {
                activeSpans.remove(existing)
                val updated = existing.copy(
                    isBold = if (isBold) !existing.isBold else existing.isBold,
                    isItalic = if (isItalic) !existing.isItalic else existing.isItalic,
                    isUnderline = if (isUnderline) !existing.isUnderline else existing.isUnderline
                )
                if (updated.isBold || updated.isItalic || updated.isUnderline) {
                    activeSpans.add(updated)
                }
            } else {
                activeSpans.add(
                    RichSpanRange(
                        start = start,
                        end = end,
                        isBold = isBold,
                        isItalic = isItalic,
                        isUnderline = isUnderline
                    )
                )
            }
        } else {
            if (isBold) isBoldToggled = !isBoldToggled
            if (isItalic) isItalicToggled = !isItalicToggled
            if (isUnderline) isUnderlineToggled = !isUnderlineToggled
        }
    }

    fun applyParagraphStyle(type: ParagraphStyleType) {
        pushHistory()
        val sel = bodyValue.selection
        val text = bodyValue.text
        val currentLineIndex = text.substring(0, sel.start.coerceIn(0, text.length)).count { it == '\n' }

        activeParagraphs.removeAll { it.lineIndex == currentLineIndex }
        if (type != ParagraphStyleType.BODY) {
            activeParagraphs.add(ParagraphInfo(lineIndex = currentLineIndex, paragraphType = type, alignment = activeAlignment))
        }
    }

    fun toggleListStyle(type: ParagraphStyleType) {
        pushHistory()
        val sel = bodyValue.selection
        val text = bodyValue.text
        val lineStart = text.lastIndexOf('\n', (sel.start - 1).coerceAtLeast(0)) + 1
        val lineEnd = text.indexOf('\n', sel.start).let { if (it == -1) text.length else it }
        val lineText = text.substring(lineStart, lineEnd)

        val prefix = if (type == ParagraphStyleType.BULLET) "• " else "1. "
        if (lineText.startsWith(prefix) || (type == ParagraphStyleType.NUMBER && lineText.matches("^\\d+\\.\\s*.*".toRegex()))) {
            val cleanPrefix = if (type == ParagraphStyleType.BULLET) "• " else lineText.takeWhile { it != ' ' } + " "
            val unquoted = lineText.removePrefix(cleanPrefix)
            val newText = text.substring(0, lineStart) + unquoted + text.substring(lineEnd)
            bodyValue = TextFieldValue(newText, TextRange((sel.start - cleanPrefix.length).coerceAtLeast(lineStart)))
        } else {
            val newText = text.substring(0, lineStart) + prefix + lineText + text.substring(lineEnd)
            bodyValue = TextFieldValue(newText, TextRange(sel.start + prefix.length))
        }
    }

    val bodyFocusRequester = remember { FocusRequester() }

    BackHandler(enabled = true) {
        if (hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onClose()
        }
    }

    if (showDiscardDialog) {
        com.example.ui.components.library.composite.AppAlertDialog(
            title = "Discard changes?",
            message = "Your unsaved edits to this note will be lost.",
            dismissLabel = "Keep editing",
            confirmLabel = "Discard",
            isDestructive = true,
            onDismiss = { showDiscardDialog = false },
            onConfirm = {
                showDiscardDialog = false
                onClose()
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // TOP HEADER BAR: Back, Date, Save button (consistent with AppTopBar)
        Surface(
            color = com.example.ui.theme.AppThemeTokens.semantic.surface,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = com.example.ui.theme.AppThemeTokens.Control.AppBar)
                        .padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (hasUnsavedChanges) {
                                showDiscardDialog = true
                            } else {
                                onClose()
                            }
                        },
                        modifier = Modifier
                            .size(com.example.ui.theme.AppThemeTokens.Control.TouchTarget)
                            .testTag("top_bar_back_button")
                    ) {
                        Icon(
                            imageVector = com.example.ui.components.AppIcons.Back,
                            contentDescription = "Back",
                            tint = com.example.ui.theme.AppThemeTokens.semantic.ink2,
                            modifier = Modifier.size(com.example.ui.theme.AppThemeTokens.IconSize.NavigationBack)
                        )
                    }

                    // Date Context Chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = DateUtils.formatDate(noteDate),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val serialized = serializeDocument(
                                noteTitle,
                                RichNoteDocument(
                                    title = noteTitle,
                                    plainText = bodyValue.text,
                                    spans = activeSpans.toList(),
                                    paragraphs = activeParagraphs.toList()
                                )
                            )
                            onSave(noteDate, noteTitle.trim(), serialized)
                        },
                        enabled = bodyValue.text.isNotBlank() || noteTitle.isNotBlank(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("save_notepad_entry_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = com.example.ui.theme.AppThemeTokens.semantic.border)
        }
    }

        // MAIN NOTEPAD WRITING CANVAS
        val editorScrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(editorScrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // DEDICATED NOTE TITLE INPUT FIELD
            BasicTextField(
                value = noteTitle,
                onValueChange = { noteTitle = it },
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Default
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("notepad_title_input"),
                decorationBox = { innerTitleField ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (noteTitle.isEmpty()) {
                            Text(
                                text = "Title",
                                style = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        innerTitleField()
                    }
                }
            )

            // Requirement 10: Note Metadata (Created and Last modified timestamps)
            val is24Hour = LocalIs24HourFormat.current
            val createdFormatted = remember(initialCreatedAt, is24Hour) {
                DateUtils.formatFullTimestampWithTime(initialCreatedAt, is24Hour)
            }
            val modifiedFormatted = remember(initialUpdatedAt, is24Hour) {
                DateUtils.formatFullTimestampWithTime(initialUpdatedAt, is24Hour)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 4.dp)
            ) {
                Text(
                    text = "Created: $createdFormatted",
                    style = TextStyle(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                )
                Text(
                    text = "Last modified: $modifiedFormatted",
                    style = TextStyle(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )

            // RICH TEXT BODY FIELD
            val visualTransformation = remember(activeSpans.toList(), activeParagraphs.toList(), colorScheme) {
                RichTextVisualTransformation(activeSpans, activeParagraphs, colorScheme)
            }

            val textAlign = when (activeAlignment) {
                AlignmentType.CENTER -> TextAlign.Center
                AlignmentType.RIGHT -> TextAlign.Right
                AlignmentType.LEFT -> TextAlign.Left
            }

            BasicTextField(
                value = bodyValue,
                onValueChange = { onBodyValueChange(it) },
                visualTransformation = visualTransformation,
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    lineHeight = 26.sp,
                    fontFamily = FontFamily.Default,
                    textAlign = textAlign
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(bodyFocusRequester)
                    .testTag("journal_notepad_editor_input"),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (bodyValue.text.isEmpty()) {
                            Text(
                                text = "Start typing your note, thoughts, reflection, or summary...",
                                style = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    fontSize = 16.sp,
                                    lineHeight = 26.sp
                                )
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        // COMPACT FORMATTING TOOLBAR (Sticky at BOTTOM, seamlessly blending with navigation bar & keyboard)
        var showHeadingsDropdown by remember { mutableStateOf(false) }
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .keyboardAwareFooterInsets()
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                val scrollState = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Heading / Paragraph Style Dropdown
                    Box {
                        EditorToolIconButton(
                            icon = Icons.Default.Title,
                            label = "Styles",
                            onClick = { showHeadingsDropdown = true }
                        )
                        DropdownMenu(
                            expanded = showHeadingsDropdown,
                            onDismissRequest = { showHeadingsDropdown = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Title", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                                onClick = {
                                    showHeadingsDropdown = false
                                    applyParagraphStyle(ParagraphStyleType.TITLE)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Heading", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                                onClick = {
                                    showHeadingsDropdown = false
                                    applyParagraphStyle(ParagraphStyleType.HEADING)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Subheading", fontWeight = FontWeight.SemiBold, fontSize = 14.sp) },
                                onClick = {
                                    showHeadingsDropdown = false
                                    applyParagraphStyle(ParagraphStyleType.SUBHEADING)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Body Text", fontSize = 14.sp) },
                                onClick = {
                                    showHeadingsDropdown = false
                                    applyParagraphStyle(ParagraphStyleType.BODY)
                                }
                            )
                        }
                    }

                    // Bold
                    EditorToolIconButton(
                        icon = Icons.Default.FormatBold,
                        label = "Bold",
                        active = isBoldToggled,
                        onClick = { applySpanToSelection(isBold = true) }
                    )

                    // Italic
                    EditorToolIconButton(
                        icon = Icons.Default.FormatItalic,
                        label = "Italic",
                        active = isItalicToggled,
                        onClick = { applySpanToSelection(isItalic = true) }
                    )

                    // Underline
                    EditorToolIconButton(
                        icon = Icons.Default.FormatUnderlined,
                        label = "Underline",
                        active = isUnderlineToggled,
                        onClick = { applySpanToSelection(isUnderline = true) }
                    )

                    // Bullet List
                    EditorToolIconButton(
                        icon = Icons.Default.FormatListBulleted,
                        label = "Bullet List",
                        onClick = { toggleListStyle(ParagraphStyleType.BULLET) }
                    )

                    // Numbered List
                    EditorToolIconButton(
                        icon = Icons.Default.FormatListNumbered,
                        label = "Numbered List",
                        onClick = { toggleListStyle(ParagraphStyleType.NUMBER) }
                    )

                    // Alignment Toggle
                    EditorToolIconButton(
                        icon = when (activeAlignment) {
                            AlignmentType.LEFT -> Icons.Default.FormatAlignLeft
                            AlignmentType.CENTER -> Icons.Default.FormatAlignCenter
                            AlignmentType.RIGHT -> Icons.Default.FormatAlignRight
                        },
                        label = "Alignment",
                        onClick = {
                            activeAlignment = when (activeAlignment) {
                                AlignmentType.LEFT -> AlignmentType.CENTER
                                AlignmentType.CENTER -> AlignmentType.RIGHT
                                AlignmentType.RIGHT -> AlignmentType.LEFT
                            }
                        }
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    // Undo (Now LAST)
                    EditorToolIconButton(
                        icon = Icons.AutoMirrored.Filled.Undo,
                        label = "Undo",
                        enabled = undoStack.isNotEmpty(),
                        onClick = { undo() }
                    )

                    // Redo (Now LAST)
                    EditorToolIconButton(
                        icon = Icons.AutoMirrored.Filled.Redo,
                        label = "Redo",
                        enabled = redoStack.isNotEmpty(),
                        onClick = { redo() }
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorToolIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    active: Boolean = false,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .minimumInteractiveComponentSize()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (!enabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            else if (active) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp)
        )
    }
}
