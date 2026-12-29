package com.example.ui.components.library.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.components.FormActionBar as SharedFormActionBar
import com.example.ui.components.library.atomic.CaptionText
import com.example.ui.components.library.atomic.DatePickerField
import com.example.ui.components.library.atomic.DropdownField
import com.example.ui.components.library.atomic.LabelText
import com.example.ui.components.library.atomic.OutlinedButton
import com.example.ui.components.library.atomic.SingleSelect
import com.example.ui.components.library.atomic.Switch
import com.example.ui.components.library.atomic.TextField
import com.example.ui.components.library.atomic.TimePickerField
import com.example.ui.components.library.composite.BasicCard
import com.example.ui.components.library.composite.SectionHeader
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun FormContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    BasicCard(modifier = modifier, content = content)
}

@Composable
fun FormSection(
    title: String,
    modifier: Modifier = Modifier,
    showDivider: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = AppThemeTokens.semantic
    val form = AppThemeTokens.Form
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(form.FieldSpacing)
    ) {
        if (showDivider) {
            androidx.compose.material3.HorizontalDivider(thickness = 1.dp, color = s.border)
        }
        SectionHeader(title)
        content()
    }
}

@Composable
fun FormField(
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LabelText(label)
        content()
        if (!error.isNullOrBlank()) ValidationMessage(error)
    }
}

@Composable
fun FormRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppThemeTokens.Form.PairedFieldGap),
        verticalAlignment = Alignment.Top,
        content = content
    )
}

@Composable
fun FormActionBar(
    confirmLabel: String,
    confirmEnabled: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    cancelLabel: String = "Cancel"
) {
    SharedFormActionBar(confirmLabel, confirmEnabled, onCancel, onConfirm, modifier, cancelLabel)
}

@Composable
fun FormFooter(
    confirmLabel: String,
    confirmEnabled: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    FormActionBar(confirmLabel, confirmEnabled, onCancel, onConfirm, modifier)
}

@Composable
fun DateTimeSelector(
    dateText: String,
    timeText: String,
    onPickDate: () -> Unit,
    onPickTime: () -> Unit,
    modifier: Modifier = Modifier,
    dateLabel: String = "Due date",
    timeLabel: String = "Time"
) {
    FormRow(modifier = modifier) {
        DatePickerField(dateLabel, dateText, onClick = onPickDate, modifier = Modifier.weight(1f))
        TimePickerField(timeLabel, timeText, onClick = onPickTime, modifier = Modifier.weight(1f))
    }
}

@Composable
fun PrioritySelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    options: List<String> = listOf("Low", "Medium", "High", "Urgent")
) {
    DropdownField(
        label = "Priority",
        options = options,
        selected = selected,
        optionLabel = { it },
        onSelect = onSelect,
        modifier = modifier
    )
}

@Composable
fun CategorySelector(
    categories: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    DropdownField(
        label = "Category",
        options = categories,
        selected = selected,
        optionLabel = { it },
        onSelect = onSelect,
        modifier = modifier
    )
}

@Composable
fun TagSelector(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = "Tags",
        placeholder = "Design, Focus",
        modifier = modifier
    )
}

@Composable
fun ReminderSelector(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Switch(checked = enabled, onCheckedChange = onToggle, label = "Reminder alert", modifier = modifier)
}

@Composable
fun RepeatSelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    options: List<String> = listOf("Once", "Daily", "Weekdays", "Weekly", "Monthly")
) {
    DropdownField(
        label = "Repeat",
        options = options,
        selected = selected,
        optionLabel = { it },
        onSelect = onSelect,
        modifier = modifier
    )
}

@Composable
fun AttachmentPicker(
    fileName: String?,
    onPick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Attachment"
) {
    FormField(label = label, modifier = modifier) {
        OutlinedButton(
            text = if (fileName.isNullOrBlank()) "Choose file" else fileName,
            onClick = onPick,
            leadingIcon = Icons.Default.AttachFile,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ValidationMessage(message: String, modifier: Modifier = Modifier) {
    Text(
        text = message,
        style = AppThemeTypography.typography.chip,
        color = AppThemeTokens.semantic.lateInk,
        modifier = modifier
    )
}

@Composable
fun CharacterCounter(current: Int, max: Int, modifier: Modifier = Modifier) {
    val over = current > max
    Text(
        text = "$current / $max",
        style = AppThemeTypography.typography.chip,
        color = if (over) AppThemeTokens.semantic.lateInk else AppThemeTokens.semantic.muted,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun FormComponentsPreview() {
    LifeMaxxingTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FormContainer {
                DateTimeSelector("2026-12-28", "09:00", {}, {})
                FormRow {
                    PrioritySelector("High", {}, Modifier.weight(1f))
                    CategorySelector(listOf("AI Engineering", "Health"), "AI Engineering", {}, Modifier.weight(1f))
                }
                SingleSelect(listOf("Once", "Daily", "Weekly"), "Daily", { it }, {})
                ValidationMessage("Title is required")
                CharacterCounter(12, 80)
            }
        }
    }
}
