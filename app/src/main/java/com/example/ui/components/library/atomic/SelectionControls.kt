package com.example.ui.components.library.atomic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch as M3Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppSegmentedTabs
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

/** 24dp checkbox visual in a real 48dp target; state and enabled semantics are caller-owned. */
@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = modifier
            .sizeIn(
                minWidth = AppThemeTokens.Control.TouchTarget,
                minHeight = AppThemeTokens.Control.TouchTarget
            )
            .clip(AppShapes.Pill)
            .toggleable(checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
            contentDescription = label ?: if (checked) "Checked" else "Unchecked",
            tint = if (checked) s.primary else s.borderStrong,
            modifier = Modifier.size(AppThemeTokens.Control.Checkbox)
        )
        if (!label.isNullOrBlank()) {
            Text(label, style = typo.body, color = if (enabled) s.ink else s.muted)
        }
    }
}

@Composable
fun RadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = modifier
            .sizeIn(
                minWidth = AppThemeTokens.Control.TouchTarget,
                minHeight = AppThemeTokens.Control.TouchTarget
            )
            .clip(AppShapes.Pill)
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (selected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
            contentDescription = label ?: if (selected) "Selected" else "Not selected",
            tint = if (selected) s.primary else s.borderStrong,
            modifier = Modifier.size(AppThemeTokens.Form.IconSize)
        )
        if (!label.isNullOrBlank()) {
            Text(label, style = typo.body, color = if (enabled) s.ink else s.muted)
        }
    }
}

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = modifier
            .then(if (label != null) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = AppThemeTokens.Control.TouchTarget)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .semantics { contentDescription = label ?: "Switch" },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!label.isNullOrBlank()) {
            Text(label, style = typo.body, color = if (enabled) s.ink else s.muted)
        }
        M3Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = s.onPrimary,
                checkedTrackColor = s.primary,
                uncheckedThumbColor = s.muted,
                uncheckedTrackColor = s.surface2,
                uncheckedBorderColor = s.borderStrong
            )
        )
    }
}

@Composable
fun ToggleButton(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Box(
        modifier = modifier
            .heightIn(min = 36.dp)
            .clip(AppShapes.Control)
            .background(if (checked) s.primarySoft else s.surface2)
            .border(1.dp, if (checked) s.primary else s.border, AppShapes.Control)
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .semantics { selected = checked }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = typo.body, color = if (checked) s.primaryInk else s.ink2)
    }
}

@Composable
fun SegmentedControl(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AppSegmentedTabs(options = options, selected = selected, onSelect = onSelect, modifier = modifier)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> SingleSelect(
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            ToggleButton(
                text = optionLabel(option),
                checked = option == selected,
                onCheckedChange = { onSelect(option) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> MultiSelect(
    options: List<T>,
    selected: Set<T>,
    optionLabel: (T) -> String,
    onToggle: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            ToggleButton(
                text = optionLabel(option),
                checked = option in selected,
                onCheckedChange = { onToggle(option) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectionControlsPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        Column(Modifier.background(AppThemeTokens.semantic.bg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SegmentedControl(listOf("Active", "Completed", "All"), "Active", {})
            Checkbox(checked = true, onCheckedChange = {}, label = "Complete task")
            RadioButton(selected = true, onClick = {}, label = "Standard Alert")
            Switch(checked = true, onCheckedChange = {}, label = "24-hour time")
            SingleSelect(listOf("Low", "Medium", "High"), "High", { it }, {})
        }
    }
}
