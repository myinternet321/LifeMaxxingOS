package com.example.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.example.data.local.DateUtils
import java.util.Calendar
import java.util.Locale

@Composable
internal fun rememberDatePickerLauncher(
    value: String,
    onValueChange: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val pickerTheme = if (isDark) {
        android.R.style.Theme_DeviceDefault_Dialog_Alert
    } else {
        android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
    }
    return {
        val calendar = Calendar.getInstance()
        if (value.isNotBlank() && value.contains("-")) {
            val parts = value.split("-").mapNotNull { it.toIntOrNull() }
            if (parts.size >= 3) {
                calendar.set(Calendar.YEAR, parts[0])
                calendar.set(Calendar.MONTH, parts[1] - 1)
                calendar.set(Calendar.DAY_OF_MONTH, parts[2])
            }
        }
        DatePickerDialog(
            context,
            pickerTheme,
            { _, year, month, dayOfMonth ->
                val formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                onValueChange(formatted)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}

@Composable
internal fun rememberTimePickerLauncher(
    value: String,
    onValueChange: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val is24 = com.example.ui.theme.LocalIs24HourFormat.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val pickerTheme = if (isDark) {
        android.R.style.Theme_DeviceDefault_Dialog_Alert
    } else {
        android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
    }
    return {
        val calendar = Calendar.getInstance()
        if (value.isNotBlank() && value.contains(":")) {
            val parts = value.split(":").mapNotNull { it.toIntOrNull() }
            if (parts.isNotEmpty()) calendar.set(Calendar.HOUR_OF_DAY, parts[0])
            if (parts.size > 1) calendar.set(Calendar.MINUTE, parts[1])
        }
        TimePickerDialog(
            context,
            pickerTheme,
            { _, hourOfDay, minute ->
                val formatted = String.format(Locale.US, "%02d:%02d", hourOfDay, minute)
                onValueChange(formatted)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            is24
        ).show()
    }
}

@Composable
fun DatePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Date",
    modifier: Modifier = Modifier
) {
    val openDialog = rememberDatePickerLauncher(value = value, onValueChange = onValueChange)
    val displayValue = if (value.isNotBlank()) DateUtils.formatDate(value) else ""
    PickerField(label, displayValue, LucideIcons.Calendar, modifier, openDialog) { onValueChange("") }
}

@Composable
fun TimePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Time",
    modifier: Modifier = Modifier
) {
    val openDialog = rememberTimePickerLauncher(value = value, onValueChange = onValueChange)
    val displayValue = if (value.isNotBlank() && value.contains(":")) {
        com.example.ui.theme.formatTime(value)
    } else {
        value
    }
    PickerField(label, displayValue, LucideIcons.Clock, modifier, openDialog) { onValueChange("") }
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
    val isDropdown = icon == AppIcons.Dropdown
    AppFormSelectionRow(
        label = label,
        value = value,
        onClick = onOpen,
        leadingIcon = if (isDropdown) null else icon,
        showChevron = isDropdown,
        onClear = onClear,
        modifier = modifier
    )
}
