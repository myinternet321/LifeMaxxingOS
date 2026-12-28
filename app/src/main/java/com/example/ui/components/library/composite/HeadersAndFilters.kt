package com.example.ui.components.library.composite

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppSearchFilterRow
import com.example.ui.components.SectionHeader as SharedSectionHeader
import com.example.ui.components.library.atomic.CaptionText
import com.example.ui.components.library.atomic.CompactButton
import com.example.ui.components.library.atomic.DatePickerField
import com.example.ui.components.library.atomic.DropdownField
import com.example.ui.components.library.atomic.EyebrowText
import com.example.ui.components.library.atomic.FilterChip
import com.example.ui.components.library.atomic.RemovableTag
import com.example.ui.components.library.atomic.ScreenTitle
import com.example.ui.components.library.atomic.SectionTitle
import com.example.ui.components.library.atomic.Subtitle
import com.example.ui.components.library.atomic.TextButton
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    SharedSectionHeader(title = title, modifier = modifier)
}

@Composable
fun SectionHeaderWithAction(title: String, actionLabel: String, onAction: () -> Unit, modifier: Modifier = Modifier) {
    SharedSectionHeader(title = title, actionLabel = actionLabel, onAction = onAction, modifier = modifier)
}

@Composable
fun CollapsibleSectionHeader(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    Row(
        modifier = modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onToggle).padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SectionTitle(title)
        Icon(
            imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            contentDescription = if (expanded) "Collapse" else "Expand",
            tint = s.muted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun PageHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        ScreenTitle(title)
        if (!subtitle.isNullOrBlank()) Subtitle(subtitle)
    }
}

@Composable
fun ScreenHeader(title: String, eyebrow: String? = null, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (!eyebrow.isNullOrBlank()) EyebrowText(eyebrow)
        ScreenTitle(title)
    }
}

@Composable
fun DateHeader(dateLabel: String, countLabel: String? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SectionTitle(dateLabel)
        if (!countLabel.isNullOrBlank()) CaptionText(countLabel)
    }
}

@Composable
fun GroupHeader(title: String, count: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        EyebrowText(title)
        CaptionText("$count")
    }
}

@Composable
fun StickyHeader(title: String, modifier: Modifier = Modifier) {
    val s = AppThemeTokens.semantic
    Row(
        modifier = modifier.fillMaxWidth().background(s.bg).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        EyebrowText(title)
    }
}

@Composable
fun FilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    filterActive: Boolean,
    onToggleFilter: () -> Unit,
    sortActive: Boolean,
    onToggleSort: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppSearchFilterRow(
        query = query,
        onQueryChange = onQueryChange,
        placeholder = placeholder,
        filterActive = filterActive,
        onToggleFilter = onToggleFilter,
        sortActive = sortActive,
        onToggleSort = onToggleSort,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterChipGroup(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { opt ->
            FilterChip(text = opt, selected = opt == selected, onClick = { onSelect(opt) })
        }
    }
}

@Composable
fun SortMenu(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        CompactButton(text = selected, icon = Icons.Default.SwapVert, onClick = { expanded = true })
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = s.surface) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, style = AppThemeTypography.typography.body, color = if (opt == selected) s.primaryInk else s.ink) },
                    onClick = { onSelect(opt); expanded = false }
                )
            }
        }
    }
}

@Composable
fun SortDropdown(
    label: String = "Sort by",
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    DropdownField(label = label, options = options, selected = selected, optionLabel = { it }, onSelect = onSelect, modifier = modifier)
}

@Composable
fun FilterBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    if (!visible) return
    ModalBottomSheet(title = "Filters", onDismiss = onDismiss, content = content)
}

@Composable
fun FilterDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    content: @Composable () -> Unit
) {
    if (!visible) return
    ConfirmationDialog(
        title = "Filters",
        message = null,
        confirmLabel = "Apply",
        onDismiss = onDismiss,
        onConfirm = onApply,
        body = content
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveFilters(
    filters: List<String>,
    onRemove: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (filters.isEmpty()) return
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        filters.forEach { f ->
            RemovableTag(text = f, onRemove = { onRemove(f) })
        }
        TextButton(text = "Clear all", onClick = onClearAll, accent = true)
    }
}

@Composable
fun DateRangeFilter(
    startDate: String,
    endDate: String,
    onPickStart: () -> Unit,
    onPickEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DatePickerField("From", startDate, onClick = onPickStart, modifier = Modifier.weight(1f))
        DatePickerField("To", endDate, onClick = onPickEnd, modifier = Modifier.weight(1f))
    }
}

@Preview(showBackground = true)
@Composable
private fun HeadersAndFiltersPreview() {
    LifeMaxxingTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeaderWithAction("My tasks", "View all", {})
            FilterChipGroup(listOf("All", "Today", "Upcoming", "Overdue"), "Today", {})
            ActiveFilters(listOf("High", "AI Engineering"), {}, {})
        }
    }
}
