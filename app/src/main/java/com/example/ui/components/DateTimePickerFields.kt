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
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.weight(1f).clickable(role = Role.Button, onClick = onOpen)
                    .heightIn(min = 56.dp).padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value.ifBlank { "Not set" }, style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (value.isNotBlank() && onClear != null) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear $label", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
