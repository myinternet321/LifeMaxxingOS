package com.example.ui.components.library.composite

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu as M3DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.CircularButtonStyle
import com.example.ui.components.library.atomic.BodyText
import com.example.ui.components.library.atomic.CircularIconButton
import com.example.ui.components.library.atomic.HandleBar
import com.example.ui.components.library.atomic.SecondaryButton
import com.example.ui.components.library.atomic.SectionTitle
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

/**
 * Shared LifeMaxxing OS Alert Dialog (20dp radius, 20dp padding, Plus Jakarta Sans).
 *
 * - Light: Surface #FFFFFF, Title #202536, Body #59647E, Border #D5DFF0,
 *          Safe button #EDF4FF / #1D4ED8, Destructive text #B42318
 * - Dark:  Surface #212736, Title #F1F5F9, Body #B4C0D2, Border #384359,
 *          Safe button #2B3D61 / #B9D0FF, Destructive text #FFAAA8
 * - Safe action is prioritized first; destructive action uses a clean bordered button.
 * - Stacks buttons vertically automatically on narrow screens or large font scales.
 */
@Composable
fun AppAlertDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    message: String? = null,
    dismissLabel: String? = "Cancel",
    isDestructive: Boolean = false,
    confirmEnabled: Boolean = true,
    confirmTestTag: String? = null,
    dismissTestTag: String? = null,
    body: (@Composable () -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val fontScale = LocalDensity.current.fontScale

    val dialogSurface = if (s.isDark) Color(0xFF212736) else Color(0xFFFFFFFF)
    val titleColor = if (s.isDark) Color(0xFFF1F5F9) else Color(0xFF202536)
    val bodyColor = if (s.isDark) Color(0xFFB4C0D2) else Color(0xFF59647E)
    val borderColor = if (s.isDark) Color(0xFF384359) else Color(0xFFD5DFF0)
    val safeBg = if (s.isDark) Color(0xFF2B3D61) else Color(0xFFEDF4FF)
    val safeText = if (s.isDark) Color(0xFFB9D0FF) else Color(0xFF1D4ED8)
    val destructiveText = if (s.isDark) Color(0xFFFFAAA8) else Color(0xFFB42318)

    val dialogShape = RoundedCornerShape(20.dp)
    val buttonShape = RoundedCornerShape(12.dp)
    val buttonTextStyle = typo.buttonLabel.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(0.90f)
                .imePadding(),
            shape = dialogShape,
            color = dialogSurface,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = title,
                    style = typo.sectionHeading.copy(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = titleColor,
                    modifier = Modifier.semantics { heading() }
                )

                if (!message.isNullOrBlank()) {
                    Text(
                        text = message,
                        style = typo.body.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = bodyColor
                    )
                }

                if (body != null) {
                    body()
                }

                Spacer(modifier = Modifier.height(6.dp))

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val combinedLen = (dismissLabel?.length ?: 0) + confirmLabel.length
                    val shouldStack = dismissLabel != null && (
                        maxWidth < 250.dp * fontScale ||
                            fontScale >= 1.35f ||
                            combinedLen > 26
                        )

                    @Composable
                    fun SafeDismissButton(btnModifier: Modifier) {
                        if (dismissLabel != null) {
                            Button(
                                onClick = onDismiss,
                                shape = buttonShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = safeBg,
                                    contentColor = safeText
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = btnModifier
                                    .heightIn(min = 48.dp)
                                    .then(if (dismissTestTag != null) Modifier.testTag(dismissTestTag) else Modifier)
                            ) {
                                Text(
                                    text = dismissLabel,
                                    style = buttonTextStyle,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    @Composable
                    fun ConfirmActionButton(btnModifier: Modifier) {
                        if (isDestructive) {
                            OutlinedButton(
                                onClick = onConfirm,
                                enabled = confirmEnabled,
                                shape = buttonShape,
                                border = BorderStroke(1.dp, borderColor),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = destructiveText,
                                    disabledContentColor = destructiveText.copy(alpha = 0.45f)
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = btnModifier
                                    .heightIn(min = 48.dp)
                                    .then(if (confirmTestTag != null) Modifier.testTag(confirmTestTag) else Modifier)
                            ) {
                                Text(
                                    text = confirmLabel,
                                    style = buttonTextStyle,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Button(
                                onClick = onConfirm,
                                enabled = confirmEnabled,
                                shape = buttonShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (dismissLabel == null) safeBg else s.primary,
                                    contentColor = if (dismissLabel == null) safeText else s.onPrimary,
                                    disabledContainerColor = s.primary.copy(alpha = 0.45f),
                                    disabledContentColor = s.onPrimary
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = btnModifier
                                    .heightIn(min = 48.dp)
                                    .then(if (confirmTestTag != null) Modifier.testTag(confirmTestTag) else Modifier)
                            ) {
                                Text(
                                    text = confirmLabel,
                                    style = buttonTextStyle,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (shouldStack) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SafeDismissButton(Modifier.fillMaxWidth())
                            ConfirmActionButton(Modifier.fillMaxWidth())
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SafeDismissButton(Modifier)
                            ConfirmActionButton(Modifier)
                        }
                    }
                }
            }
        }
    }
}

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
    AppAlertDialog(
        title = title,
        message = message,
        confirmLabel = confirmLabel,
        dismissLabel = cancelLabel,
        onDismiss = onDismiss,
        onConfirm = onConfirm,
        isDestructive = false,
        body = body
    )
}

@Composable
fun AlertDialog(
    title: String,
    message: String,
    actionLabel: String = "OK",
    onDismiss: () -> Unit
) {
    AppAlertDialog(
        title = title,
        message = message,
        confirmLabel = actionLabel,
        dismissLabel = null,
        onDismiss = onDismiss,
        onConfirm = onDismiss,
        isDestructive = false
    )
}

@Composable
fun DeleteConfirmationDialog(
    itemName: String,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AppAlertDialog(
        title = "Delete $itemName?",
        message = "This action cannot be undone.",
        confirmLabel = "Delete",
        dismissLabel = "Cancel",
        onDismiss = onDismiss,
        onConfirm = onConfirmDelete,
        isDestructive = true
    )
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
