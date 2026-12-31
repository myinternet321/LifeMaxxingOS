package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DateUtils
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography

/**
 * Centralized, custom-branded native Android Form Component Library for LifeMaxxing OS.
 *
 * Design principles:
 * - Open, flat editing surface (no repetitive enclosing boxes or form cards)
 * - Plus Jakarta Sans semantic typography (Regular 400 / Medium 500 / SemiBold 600)
 * - Lucide-style outlined iconography (16-18dp visual, >= 48dp touch targets)
 * - Clean focus underlines, subtle 1dp dividers, and WCAG 2.2 AA contrast in Light & Dark
 */

@Composable
fun AppFormSection(
    title: String,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Text(
        text = title,
        style = typo.subsectionHeading,
        color = s.ink,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 4.dp)
            .semantics { heading() }
    )
}

@Composable
fun AppFormLabel(
    text: String,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    isError: Boolean = false,
    isFocused: Boolean = false
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val labelColor = when {
        isError -> s.danger
        isFocused -> s.primaryInk
        else -> s.muted
    }
    Text(
        text = if (required) "$text *" else text,
        style = typo.supportingText.copy(fontSize = 12.sp, lineHeight = 16.sp),
        color = labelColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun AppValidationMessage(
    message: String?,
    isError: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (message.isNullOrBlank()) return
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (isError) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = s.danger,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = message,
            style = typo.supportingText.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = if (isError) s.danger else s.muted
        )
    }
}

/**
 * Variant A: Open editor text field for titles, names, and notes.
 * Displays a persistent subtle label above an open writing surface with a crisp bottom underline
 * that highlights in primary blue (#2563EB) on focus.
 */
@Composable
fun AppOpenTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    isTitle: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    required: Boolean = false,
    errorText: String? = null,
    supportingText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    inputModifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val hasError = !errorText.isNullOrBlank()

    val valueStyle = if (isTitle) {
        typo.sectionHeading.copy(
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) s.ink else s.muted
        )
    } else {
        typo.inputValue.copy(
            color = if (enabled) s.ink else s.muted
        )
    }

    val underlineColor = when {
        hasError -> s.danger
        isFocused -> s.primary
        else -> s.border
    }
    val underlineThickness = if (isFocused || hasError) 1.5.dp else 1.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        AppFormLabel(
            text = label,
            required = required,
            isError = hasError,
            isFocused = isFocused
        )
        Spacer(modifier = Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            textStyle = valueStyle,
            cursorBrush = SolidColor(if (hasError) s.danger else s.primary),
            keyboardOptions = keyboardOptions,
            interactionSource = interactionSource,
            modifier = inputModifier
                .fillMaxWidth()
                .heightIn(min = if (singleLine) 36.dp else 56.dp)
                .semantics { contentDescription = label },
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.TopStart
                ) {
                    if (value.isEmpty() && placeholder.isNotBlank()) {
                        Text(
                            text = placeholder,
                            style = valueStyle.copy(
                                fontWeight = FontWeight.Normal,
                                color = s.muted
                            ),
                            maxLines = if (singleLine) 1 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
            }
        )
        Spacer(modifier = Modifier.height(2.dp))
        HorizontalDivider(thickness = underlineThickness, color = underlineColor)
        if (hasError) {
            AppValidationMessage(message = errorText, isError = true)
        } else if (!supportingText.isNullOrBlank()) {
            AppValidationMessage(message = supportingText, isError = false)
        }
    }
}

/**
 * Flat full-width selection row for Area, Priority, Repeat, Status, and Alert Style.
 * Features an optional leading outlined blue icon, two-line label + value, trailing blue chevron,
 * optional distinct clear button, and subtle bottom divider.
 */
@Composable
fun AppFormSelectionRow(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    placeholder: String = "Not set",
    enabled: Boolean = true,
    showChevron: Boolean = true,
    showDivider: Boolean = true,
    onClear: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val isEmpty = value.isBlank()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .clickable(enabled = enabled, role = Role.DropdownList, onClick = onClick)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (enabled) s.primary else s.muted,
                        modifier = Modifier.size(AppThemeTokens.IconSize.Toolbar)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = label,
                        style = typo.supportingText.copy(fontSize = 12.sp, lineHeight = 16.sp),
                        color = s.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isEmpty) placeholder else value,
                        style = typo.inputValue.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = if (!enabled || isEmpty) s.muted else s.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showChevron && (onClear == null || isEmpty)) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (enabled) s.primary else s.muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (!isEmpty && onClear != null && enabled) {
                Box(
                    modifier = Modifier
                        .size(AppThemeTokens.Control.TouchTarget)
                        .semantics { contentDescription = "Clear $label" }
                        .clickable(role = Role.Button, onClick = onClear),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = LucideIcons.X,
                        contentDescription = null,
                        tint = s.muted,
                        modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
                    )
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = s.border)
        }
    }
}

/**
 * Paired inline Date & Time row matching the open form reference:
 * [ Calendar  27 Dec 2026  x ] | [ Clock  10:00 PM  x ]
 * Automatically stacks vertically on narrow screens or large accessibility font scales.
 */
@Composable
fun AppDateTimeRow(
    date: String,
    onDateChange: (String) -> Unit,
    time: String,
    onTimeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    dateLabel: String = "Date",
    timeLabel: String = "Time",
    showDivider: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val fontScale = LocalDensity.current.fontScale

    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val stackVertically = maxWidth < 300.dp || fontScale >= 1.35f
            if (stackVertically) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    InlineDateCell(
                        value = date,
                        onValueChange = onDateChange,
                        label = dateLabel,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HorizontalDivider(thickness = 1.dp, color = s.border)
                    InlineTimeCell(
                        value = time,
                        onValueChange = onTimeChange,
                        label = timeLabel,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InlineDateCell(
                        value = date,
                        onValueChange = onDateChange,
                        label = dateLabel,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .width(1.dp)
                            .height(24.dp)
                            .background(s.border)
                    )
                    InlineTimeCell(
                        value = time,
                        onValueChange = onTimeChange,
                        label = timeLabel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = s.border)
        }
    }
}

@Composable
private fun InlineDateCell(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val display = if (value.isNotBlank()) DateUtils.formatDate(value) else label
    val openPicker = rememberDatePickerLauncher(value = value, onValueChange = onValueChange)
    InlinePickerCell(
        icon = LucideIcons.Calendar,
        displayText = display,
        isPlaceholder = value.isBlank(),
        label = label,
        onOpen = openPicker,
        onClear = if (value.isNotBlank()) ({ onValueChange("") }) else null,
        modifier = modifier
    )
}

@Composable
private fun InlineTimeCell(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val display = if (value.isNotBlank() && value.contains(":")) {
        com.example.ui.theme.formatTime(value)
    } else if (value.isNotBlank()) {
        value
    } else {
        label
    }
    val openPicker = rememberTimePickerLauncher(value = value, onValueChange = onValueChange)
    InlinePickerCell(
        icon = LucideIcons.Clock,
        displayText = display,
        isPlaceholder = value.isBlank(),
        label = label,
        onOpen = openPicker,
        onClear = if (value.isNotBlank()) ({ onValueChange("") }) else null,
        modifier = modifier
    )
}

@Composable
private fun InlinePickerCell(
    icon: ImageVector,
    displayText: String,
    isPlaceholder: Boolean,
    label: String,
    onOpen: () -> Unit,
    onClear: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = modifier.heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClick = onOpen)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = s.primary,
                modifier = Modifier.size(AppThemeTokens.IconSize.Toolbar)
            )
            Text(
                text = displayText,
                style = typo.inputValue.copy(fontSize = 14.sp),
                color = if (isPlaceholder) s.muted else s.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onClear != null) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .semantics { contentDescription = "Clear $label" }
                    .clickable(role = Role.Button, onClick = onClear),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LucideIcons.X,
                    contentDescription = null,
                    tint = s.muted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Flat form switch row with optional leading outlined icon, title, blue-accented subtitle value,
 * trailing Material 3 Switch, and subtle bottom divider.
 */
@Composable
fun AppFormSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    onRowClick: (() -> Unit)? = null,
    showDivider: Boolean = true,
    switchTestTag: String? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .then(
                    if (onRowClick != null) {
                        Modifier.clickable(role = Role.Button, onClick = onRowClick)
                    } else Modifier
                )
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (checked) s.ink2 else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent),
                    modifier = Modifier.size(AppThemeTokens.IconSize.Toolbar)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = typo.settingsRowTitle,
                    color = if (checked) s.ink else s.ink.copy(alpha = AppThemeTokens.State.DisabledContent)
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = typo.supportingText.copy(fontSize = 12.sp, lineHeight = 16.sp),
                        color = if (checked) s.primaryInk else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = s.onPrimary,
                    checkedTrackColor = s.primary,
                    uncheckedThumbColor = s.muted,
                    uncheckedTrackColor = s.surface2,
                    uncheckedBorderColor = s.borderStrong
                ),
                modifier = Modifier
                    .semantics { contentDescription = title }
                    .then(if (switchTestTag != null) Modifier.testTag(switchTestTag) else Modifier)
            )
        }
        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = s.border)
        }
    }
}

/**
 * Reusable pinned full-screen form footer: [ Cancel ] [ Save ].
 */
@Composable
fun AppFormFooter(
    confirmLabel: String,
    confirmEnabled: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    cancelLabel: String = "Cancel",
    compactVertical: Boolean = false
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Surface(
        color = s.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            HorizontalDivider(color = s.border, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = if (compactVertical) 6.dp else 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("dialog_cancel_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = s.surface2,
                        contentColor = s.ink
                    ),
                    border = BorderStroke(1.dp, s.border),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = cancelLabel,
                        style = typo.buttonLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onConfirm,
                    enabled = confirmEnabled,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("dialog_confirm_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = s.primary,
                        contentColor = s.onPrimary,
                        disabledContainerColor = s.primary.copy(alpha = 0.40f),
                        disabledContentColor = s.onPrimary.copy(alpha = 0.90f)
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = confirmLabel,
                        style = typo.buttonLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
