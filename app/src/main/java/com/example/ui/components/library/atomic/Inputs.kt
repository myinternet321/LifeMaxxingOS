package com.example.ui.components.library.atomic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.RangeSlider as M3RangeSlider
import androidx.compose.material3.Slider as M3Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppDropdown
import com.example.ui.components.AppTextField
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = ""
) {
    AppTextField(value = value, onValueChange = onValueChange, label = label, placeholder = placeholder, modifier = modifier)
}

@Composable
fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = ""
) {
    AppTextField(value = value, onValueChange = onValueChange, label = label, placeholder = placeholder, modifier = modifier)
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search"
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AppThemeTokens.Control.InputHeight)
            .clip(AppShapes.Control)
            .background(s.field)
            .border(1.dp, s.border, AppShapes.Control)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = s.muted, modifier = Modifier.size(16.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(placeholder, style = typo.body.copy(fontWeight = FontWeight.Normal), color = s.muted, maxLines = 1)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = typo.body.copy(fontWeight = FontWeight.Normal, color = s.ink),
                cursorBrush = SolidColor(s.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun MultilineTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    minLines: Int = 3
) {
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        singleLine = false,
        minLines = minLines,
        modifier = modifier
    )
}

@Composable
fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "0"
) {
    AppTextField(
        value = value,
        onValueChange = { input -> onValueChange(input.filter { it.isDigit() || it == '.' }) },
        label = label,
        placeholder = placeholder,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

@Composable
private fun ClickablePickerBox(
    label: String,
    value: String,
    placeholder: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val form = AppThemeTokens.Form
    val fieldFill = if (s.isDark) s.field else s.bg
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = form.SelectorMinHeight)
            .clip(AppShapes.Control)
            .background(fieldFill)
            .border(form.InputBorderWidth, s.borderStrong, AppShapes.Control)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = s.primary, modifier = Modifier.size(18.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = label,
                style = typo.description.copy(
                    fontSize = androidx.compose.ui.unit.TextUnit(11.5f, androidx.compose.ui.unit.TextUnitType.Sp),
                    fontWeight = FontWeight.Medium
                ),
                color = s.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value.ifBlank { placeholder },
                style = typo.body.copy(
                    fontSize = androidx.compose.ui.unit.TextUnit(14.5f, androidx.compose.ui.unit.TextUnitType.Sp),
                    fontWeight = FontWeight.Medium
                ),
                color = if (value.isBlank()) s.muted else s.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DatePickerField(
    label: String,
    dateText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select date"
) {
    ClickablePickerBox(label, dateText, placeholder, Icons.Default.CalendarToday, onClick, modifier)
}

@Composable
fun TimePickerField(
    label: String,
    timeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select time"
) {
    ClickablePickerBox(label, timeText, placeholder, Icons.Default.Schedule, onClick, modifier)
}

@Composable
fun <T> DropdownField(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    AppDropdown(
        label = label,
        options = options,
        selected = selected,
        optionLabel = optionLabel,
        onSelect = onSelect,
        modifier = modifier
    )
}

@Composable
fun <T> SearchableDropdown(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    var expanded by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("") }
    val filtered = remember(options, filter) {
        options.filter { filter.isBlank() || optionLabel(it).contains(filter, ignoreCase = true) }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        LabelText(label)
        Box(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = AppThemeTokens.Control.InputHeight)
                    .clip(AppShapes.Control)
                    .background(s.field)
                    .border(1.dp, s.border, AppShapes.Control)
                    .clickable(role = Role.DropdownList) { expanded = true }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(optionLabel(selected), style = typo.body.copy(fontWeight = FontWeight.Normal), color = s.ink, modifier = Modifier.weight(1f), maxLines = 1)
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = s.muted, modifier = Modifier.size(18.dp))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false; filter = "" }, containerColor = s.surface) {
                Box(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                    SearchField(query = filter, onQueryChange = { filter = it }, placeholder = "Filter...")
                }
                filtered.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(optionLabel(option), style = typo.body, color = if (option == selected) s.primaryInk else s.ink) },
                        onClick = { onSelect(option); expanded = false; filter = "" }
                    )
                }
            }
        }
    }
}

@Composable
fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = ""
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    var visible by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        LabelText(label)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AppThemeTokens.Control.InputHeight)
                .clip(AppShapes.Control)
                .background(s.field)
                .border(1.dp, s.border, AppShapes.Control)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(placeholder, style = typo.body.copy(fontWeight = FontWeight.Normal), color = s.muted)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    textStyle = typo.body.copy(fontWeight = FontWeight.Normal, color = s.ink),
                    cursorBrush = SolidColor(s.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Icon(
                imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                contentDescription = if (visible) "Hide password" else "Show password",
                tint = s.muted,
                modifier = Modifier.size(18.dp).clickable(role = Role.Button) { visible = !visible }
            )
        }
    }
}

@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f
) {
    val s = AppThemeTokens.semantic
    M3Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = s.primary,
            activeTrackColor = s.primary,
            inactiveTrackColor = s.surface2
        )
    )
}

@Composable
fun RangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f
) {
    val s = AppThemeTokens.semantic
    M3RangeSlider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = s.primary,
            activeTrackColor = s.primary,
            inactiveTrackColor = s.surface2
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun InputsPreview() {
    LifeMaxxingTheme {
        Column(Modifier.background(AppThemeTokens.semantic.bg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SearchField(query = "", onQueryChange = {}, placeholder = "Search tasks")
            TextField(value = "Deep work", onValueChange = {}, label = "Title")
            DatePickerField(label = "Due date", dateText = "2026-12-28", onClick = {})
            Slider(value = 80f, onValueChange = {})
        }
    }
}
