package com.example.ui.components.library.composite

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.DropdownMenu as M3DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.CircularButtonStyle
import com.example.ui.components.library.atomic.BodyText
import com.example.ui.components.library.atomic.CircularIconButton
import com.example.ui.components.library.atomic.DestructiveButton
import com.example.ui.components.library.atomic.HandleBar
import com.example.ui.components.library.atomic.PrimaryButton
import com.example.ui.components.library.atomic.SecondaryButton
import com.example.ui.components.library.atomic.SectionTitle
import com.example.ui.components.library.atomic.Subtitle
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun ConfirmationDialog(
    title: String,
    message: String?,
    confirmLabel: String = "Confirm",
    cancelLabel: String = "Cancel",
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    body: (@Composable () -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = AppShapes.Dialog,
            color = s.surface,
            border = BorderStroke(1.dp, s.border),
            shadowElevation = if (s.isDark) 0.dp else 8.dp
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle(title)
                if (!message.isNullOrBlank()) Subtitle(message)
                if (body != null) body()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton(cancelLabel, onClick = onDismiss, modifier = Modifier.weight(1f))
                    PrimaryButton(confirmLabel, onClick = onConfirm, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun AlertDialog(
    title: String,
    message: String,
    actionLabel: String = "OK",
    onDismiss: () -> Unit
) {
    val s = AppThemeTokens.semantic
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = AppShapes.Dialog,
            color = s.surface,
            border = BorderStroke(1.dp, s.border)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle(title)
                Subtitle(message)
                PrimaryButton(actionLabel, onClick = onDismiss, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun DeleteConfirmationDialog(
    itemName: String,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val s = AppThemeTokens.semantic
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = AppShapes.Dialog,
            color = s.surface,
            border = BorderStroke(1.dp, s.border)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("Delete $itemName?")
                Subtitle("This action cannot be undone.")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton("Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
                    DestructiveButton("Delete", onClick = onConfirmDelete, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun BottomSheet(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Dialog,
        color = s.surface,
        border = BorderStroke(1.dp, s.border)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { HandleBar() }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(title)
                CircularIconButton(Icons.Default.Close, "Close", onClick = onDismiss, style = CircularButtonStyle.Neutral)
            }
            content()
        }
    }
}

@Composable
fun ModalBottomSheet(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BottomSheet(title = title, onDismiss = onDismiss, modifier = Modifier.padding(horizontal = 16.dp), content = content)
    }
}

@Composable
fun ActionSheet(
    title: String,
    actions: List<Pair<String, () -> Unit>>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(title = title, onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            actions.forEach { (label, onClick) ->
                SecondaryButton(
                    text = label,
                    onClick = { onDismiss(); onClick() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun PopupMenu(
    expanded: Boolean,
    items: List<Pair<String, () -> Unit>>,
    onDismiss: () -> Unit
) {
    DropdownMenu(expanded = expanded, items = items, onDismiss = onDismiss)
}

@Composable
fun DropdownMenu(
    expanded: Boolean,
    items: List<Pair<String, () -> Unit>>,
    onDismiss: () -> Unit
) {
    val s = AppThemeTokens.semantic
    M3DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, containerColor = s.surface) {
        items.forEach { (label, onClick) ->
            DropdownMenuItem(
                text = { Text(label, style = AppThemeTypography.typography.body, color = s.ink) },
                onClick = { onDismiss(); onClick() }
            )
        }
    }
}

@Composable
fun Snackbar(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Control,
        color = s.ink
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BodyText(message, color = s.surface, modifier = Modifier.weight(1f))
            if (actionLabel != null && onAction != null) {
                SecondaryButton(actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
fun ToastMessage(message: String, modifier: Modifier = Modifier) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier,
        shape = AppShapes.Control,
        color = s.ink
    ) {
        Text(
            text = message,
            style = AppThemeTypography.typography.description,
            color = s.surface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun DatePickerDialog(
    currentDate: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(title = "Choose date", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { date ->
                SelectableListItem(
                    title = date,
                    selected = date == currentDate,
                    onToggle = { onSelect(date); onDismiss() }
                )
            }
        }
    }
}

@Composable
fun TimePickerDialog(
    currentTime: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(title = "Choose time", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { time ->
                SelectableListItem(
                    title = time,
                    selected = time == currentTime,
                    onToggle = { onSelect(time); onDismiss() }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DialogsPreview() {
    LifeMaxxingTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Snackbar("Task saved")
            ToastMessage("Copied to clipboard")
        }
    }
}
