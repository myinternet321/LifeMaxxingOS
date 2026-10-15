package com.example.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalExtendedColors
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
    val extended = LocalExtendedColors.current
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

    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange(it) },
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("YYYY-MM-DD") },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = extended.line,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedPlaceholderColor = extended.muted,
                unfocusedPlaceholderColor = extended.muted,
                focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
                unfocusedTrailingIconColor = extended.muted
            ),
            trailingIcon = {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    if (value.isNotBlank()) {
                        IconButton(onClick = { onValueChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear $label", modifier = Modifier.size(16.dp))
                        }
                    }
                    IconButton(onClick = openDialog) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Select Date")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().clickable { openDialog() },
            singleLine = true
        )
    }
}

@Composable
fun TimePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Time",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extended = LocalExtendedColors.current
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

    Box(modifier = modifier) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = { onValueChange(it) },
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("HH:mm") },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = extended.line,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedPlaceholderColor = extended.muted,
                unfocusedPlaceholderColor = extended.muted,
                focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
                unfocusedTrailingIconColor = extended.muted
            ),
            trailingIcon = {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    if (value.isNotBlank()) {
                        IconButton(onClick = { onValueChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear $label", modifier = Modifier.size(16.dp))
                        }
                    }
                    IconButton(onClick = openDialog) {
                        Icon(Icons.Default.AccessTime, contentDescription = "Select Time")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().clickable { openDialog() },
            singleLine = true
        )
    }
}
