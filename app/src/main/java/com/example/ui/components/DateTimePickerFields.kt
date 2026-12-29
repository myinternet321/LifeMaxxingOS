package com.example.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Calendar
import java.util.Locale

@Composable
fun DatePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Date",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val pickerTheme = if (isDark) {
        android.R.style.Theme_DeviceDefault_Dialog_Alert
    } else {
        android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
    }
    val calendar = Calendar.getInstance()

    if (value.isNotBlank() && value.contains("-")) {
        val parts = value.split("-").mapNotNull { it.toIntOrNull() }
        if (parts.size >= 3) {
            calendar.set(Calendar.YEAR, parts[0])
            calendar.set(Calendar.MONTH, parts[1] - 1)
            calendar.set(Calendar.DAY_OF_MONTH, parts[2])
        }
    }

    val openDialog = {
        val dpd = DatePickerDialog(
            context,
            pickerTheme,
            { _, year, month, dayOfMonth ->
                val formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                onValueChange(formatted)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        dpd.show()
    }

    PickerField(label, value, Icons.Default.CalendarToday, modifier, openDialog) { onValueChange("") }
}

@Composable
fun TimePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Time",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val is24 = com.example.ui.theme.LocalIs24HourFormat.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val pickerTheme = if (isDark) {
        android.R.style.Theme_DeviceDefault_Dialog_Alert
    } else {
        android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
    }
    val calendar = Calendar.getInstance()

    if (value.isNotBlank() && value.contains(":")) {
        val parts = value.split(":").mapNotNull { it.toIntOrNull() }
        if (parts.isNotEmpty()) calendar.set(Calendar.HOUR_OF_DAY, parts[0])
        if (parts.size > 1) calendar.set(Calendar.MINUTE, parts[1])
    }

    val displayValue = if (value.isNotBlank() && value.contains(":")) {
        com.example.ui.theme.formatTime(value)
    } else {
        value
    }

    val openDialog = {
        val tpd = TimePickerDialog(
            context,
            pickerTheme,
            { _, hourOfDay, minute ->
                val formatted = String.format(Locale.US, "%02d:%02d", hourOfDay, minute)
                onValueChange(formatted)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            is24
        )
        tpd.show()
    }

    PickerField(label, displayValue, Icons.Default.AccessTime, modifier, openDialog) { onValueChange("") }
}

@Composable
internal fun PickerField(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
    onClear: (() -> Unit)? = null
) {
    val s = com.example.ui.theme.AppThemeTokens.semantic
    val typo = com.example.ui.theme.AppThemeTypography.typography
    val form = com.example.ui.theme.AppThemeTokens.Form
    val isDropdown = icon == AppIcons.Dropdown
    val fieldFill = if (s.isDark) s.field else s.bg
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = com.example.ui.theme.AppThemeTokens.Shape.Control,
        color = fieldFill,
        border = BorderStroke(form.InputBorderWidth, s.borderStrong)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(role = Role.Button, onClick = onOpen)
                    .heightIn(min = form.SelectorMinHeight)
                    .padding(start = 12.dp, end = if (value.isNotBlank() && onClear != null) 4.dp else 12.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isDropdown) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = s.primary
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = label,
                        style = typo.description.copy(
                            fontSize = androidx.compose.ui.unit.TextUnit(11.5f, androidx.compose.ui.unit.TextUnitType.Sp),
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                        ),
                        color = s.muted,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        text = value.ifBlank { "Not set" },
                        style = typo.body.copy(
                            fontSize = androidx.compose.ui.unit.TextUnit(14.5f, androidx.compose.ui.unit.TextUnitType.Sp),
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                        ),
                        color = if (value.isBlank()) s.muted else s.ink,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                if (isDropdown) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(form.IconSize),
                        tint = s.primary
                    )
                }
            }
            if (value.isNotBlank() && onClear != null) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear $label",
                        tint = s.muted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
