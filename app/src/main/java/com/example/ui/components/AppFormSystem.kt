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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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
            .padding(top = 8.dp, bottom = 0.dp)
            .semantics { heading() }
    )
}

@Composable
fun AppFormLabel(
    text: String,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    optional: Boolean = false,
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
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = if (required) "$text *" else text,
            style = typo.supportingText.copy(
                fontSize = 12.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (optional) {
            Text(
                text = "(optional)",
                style = typo.supportingText.copy(
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = s.placeholder,
                maxLines = 1
            )
        }
    }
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
 * Form text input matching LIFE OS Master specifications:
 * - [isTitle] = true: Borderless 24sp SemiBold title editor with no enclosing box, no underline,
 *   and no duplicate label above it.
 * - [isTitle] = false & singleLine: 52dp minHeight, 12dp radius, 1dp border (1.5dp focused).
 * - [isTitle] = false & multiline: 88dp minHeight, 12dp radius, 1dp border, 14sp Regular / 22sp lineHeight.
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
    optional: Boolean = false,
    leadingIcon: ImageVector? = null,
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

    val valueStyle = when {
        isTitle -> typo.headlineMedium.copy(
            fontSize = 24.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.3).sp,
            color = if (enabled) s.ink else s.muted
        )
        singleLine -> typo.inputValue.copy(
            fontSize = 14.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) s.ink else s.muted
        )
        else -> typo.body.copy(
            fontSize = 14.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal,
            color = if (enabled) s.ink else s.muted
        )
    }

    val fieldBorderColor = when {
        hasError -> s.danger
        isFocused -> s.primary
        else -> s.border
    }
    val fieldBorderWidth = if (isFocused || hasError) 1.5.dp else 1.dp
    val fieldShape = AppThemeTokens.Shape.Control

    Column(modifier = modifier.fillMaxWidth()) {
        if (!isTitle) {
            AppFormLabel(
                text = label,
                required = required,
                optional = optional,
                isError = hasError,
                isFocused = isFocused
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            singleLine = if (isTitle) false else singleLine,
            minLines = minLines,
            maxLines = if (isTitle) 3 else maxLines,
            textStyle = valueStyle,
            cursorBrush = SolidColor(if (hasError) s.danger else s.primary),
            keyboardOptions = keyboardOptions,
            interactionSource = interactionSource,
            modifier = inputModifier
                .fillMaxWidth()
                .heightIn(
                    min = when {
                        isTitle -> 44.dp
                        singleLine -> 48.dp
                        else -> 80.dp
                    }
                )
                .semantics { contentDescription = label },
            decorationBox = { innerTextField ->
                if (isTitle) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty() && placeholder.isNotBlank()) {
                            Text(
                                text = placeholder,
                                style = valueStyle.copy(color = s.placeholder),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        innerTextField()
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = fieldShape,
                        color = if (enabled) s.field else s.surface2,
                        border = BorderStroke(fieldBorderWidth, fieldBorderColor),
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = if (singleLine) 12.dp else 14.dp
                                ),
                            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (leadingIcon != null) {
                                Icon(
                                    imageVector = leadingIcon,
                                    contentDescription = null,
                                    tint = s.muted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                            ) {
                                if (value.isEmpty() && placeholder.isNotBlank()) {
                                    Text(
                                        text = placeholder,
                                        style = valueStyle.copy(
                                            fontWeight = FontWeight.Normal,
                                            color = s.placeholder
                                        ),
                                        maxLines = if (singleLine) 1 else 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                innerTextField()
                            }
                        }
                    }
                }
            }
        )
        if (hasError) {
            AppValidationMessage(message = errorText, isError = true)
        } else if (!supportingText.isNullOrBlank()) {
            AppValidationMessage(message = supportingText, isError = false)
        }
    }
}

/**
 * Bordered full-width selection field matching LIFE OS Master specifications:
 * 52dp minHeight, 12dp radius, 1dp border, 16dp horizontal padding, 18dp leading icon,
 * 14sp Medium value, and 16dp trailing right chevron.
 */
@Composable
fun AppFormSelectionRow(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    placeholder: String = "Select",
    optional: Boolean = false,
    enabled: Boolean = true,
    showChevron: Boolean = true,
    showDivider: Boolean = true,
    onClear: (() -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val isEmpty = value.isBlank()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AppFormLabel(text = label, optional = optional)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AppThemeTokens.Shape.Control,
            color = if (enabled) s.field else s.surface2,
            border = BorderStroke(1.dp, s.border),
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable(enabled = enabled, role = Role.DropdownList, onClick = onClick)
                        .semantics { contentDescription = "$label, ${if (isEmpty) placeholder else value}" }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = if (enabled) s.muted else s.placeholder,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = if (isEmpty) placeholder else value,
                        style = typo.inputValue.copy(
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            fontWeight = if (isEmpty) FontWeight.Normal else FontWeight.Medium
                        ),
                        color = if (!enabled || isEmpty) s.placeholder else s.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (showChevron && (onClear == null || isEmpty)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = s.muted,
                            modifier = Modifier.size(16.dp)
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
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Paired bordered Date & Time pickers matching LIFE OS Master specifications:
 * Two side-by-side 12dp-radius bordered boxes with individual 12sp Medium labels above
 * and a 12dp horizontal gap. Automatically stacks on narrow screens or large font scales.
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
    val fontScale = LocalDensity.current.fontScale

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val stackVertically = maxWidth < 300.dp || fontScale >= 1.35f
        if (stackVertically) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InlineDateCell(
                    value = date,
                    onValueChange = onDateChange,
                    label = dateLabel,
                    modifier = Modifier.fillMaxWidth()
                )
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                InlineDateCell(
                    value = date,
                    onValueChange = onDateChange,
                    label = dateLabel,
                    modifier = Modifier.weight(1f)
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
}

@Composable
private fun InlineDateCell(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val display = if (value.isNotBlank()) DateUtils.formatDate(value) else "Select date"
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
        "Select time"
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
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AppFormLabel(text = label)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AppThemeTokens.Shape.Control,
            color = s.field,
            border = BorderStroke(1.dp, s.border),
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onOpen)
                        .semantics { contentDescription = "$label, $displayText" }
                        .padding(start = 14.dp, end = if (onClear != null) 4.dp else 14.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = s.muted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = displayText,
                        style = typo.inputValue.copy(
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            fontWeight = if (isPlaceholder) FontWeight.Normal else FontWeight.Medium
                        ),
                        color = if (isPlaceholder) s.placeholder else s.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (onClear == null) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = s.muted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (onClear != null) {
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
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bordered form switch / preference card matching LIFE OS Master specifications:
 * 64dp minHeight, 12dp radius, 1dp border, 16dp horizontal padding, 14sp Medium title,
 * 12sp Regular supporting subtitle, and native accessible Switch.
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
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppThemeTokens.Shape.Control,
        color = s.field,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .then(
                    if (onRowClick != null) {
                        Modifier.clickable(role = Role.Button, onClick = onRowClick)
                    } else Modifier
                )
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (checked) s.ink2 else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent),
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = typo.settingsRowTitle.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = if (checked) s.ink else s.ink.copy(alpha = 0.72f)
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = typo.supportingText.copy(
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = s.muted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = s.primary,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = s.borderStrong,
                    uncheckedBorderColor = Color.Transparent
                ),
                modifier = Modifier
                    .semantics { contentDescription = title }
                    .then(if (switchTestTag != null) Modifier.testTag(switchTestTag) else Modifier)
            )
        }
    }
}

/**
 * Wrapping rounded-rectangular choice button group matching LIFE OS Master Section 10:
 * 44dp visual / 48dp touch height, 12dp radius, 1dp border unselected / 1.5dp primary border selected.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> AppChoiceGroup(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    optional: Boolean = false
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppFormLabel(text = label, optional = optional)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                CompactInteractiveTarget(
                    onClick = { onSelect(option) },
                    role = Role.RadioButton,
                    selected = isSelected
                ) {
                    Surface(
                        shape = AppThemeTokens.Shape.Control,
                        color = if (isSelected) s.primarySoft else s.field,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) s.primary else s.border
                        ),
                        shadowElevation = 0.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionLabel(option),
                                style = typo.supportingText.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (isSelected) s.primaryInk else s.ink2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dashed-border optional action button ("+ Add") matching LIFE OS Master Section 13:
 * 36dp visual / 48dp touch height, 10dp radius, 1dp dashed border (4dp dash, 3dp gap).
 */
@Composable
fun AppOptionalAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = LucideIcons.Plus,
    selected: Boolean = false
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val borderColor = if (selected) s.primary else s.borderStrong
    val bgColor = if (selected) s.primarySoft else s.field
    val fgColor = if (selected) s.primaryInk else s.ink2
    val shape = AppThemeTokens.Shape.Pill

    CompactInteractiveTarget(
        onClick = onClick,
        modifier = modifier,
        role = Role.Button
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 34.dp)
                .clip(shape)
                .background(bgColor)
                .drawBehind {
                    val strokePx = 1.dp.toPx()
                    val radiusPx = 10.dp.toPx()
                    drawRoundRect(
                        color = borderColor,
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(
                            width = strokePx,
                            pathEffect = if (selected) null else PathEffect.dashPathEffect(
                                floatArrayOf(4.dp.toPx(), 3.dp.toPx()),
                                0f
                            )
                        )
                    )
                }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                style = typo.supportingText.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Grouped property container (Section 12): 16dp radius, 1dp border, white/dark surface.
 */
@Composable
fun AppPropertyGroup(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppThemeTokens.Shape.Card,
        color = s.field,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

/**
 * Row inside [AppPropertyGroup]: 56dp minHeight, 16dp horizontal padding, inset 1dp divider.
 */
@Composable
fun AppPropertyRow(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    showDivider: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = s.muted,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = typo.inputValue,
                color = s.muted,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value,
                style = typo.inputValue.copy(fontWeight = FontWeight.Medium),
                color = s.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = s.muted,
                modifier = Modifier.size(16.dp)
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                thickness = 1.dp,
                color = s.divider
            )
        }
    }
}

/**
 * Reusable pinned full-screen form footer: [ Cancel ] [ Save ] (Section 16).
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
    val footerButtonText = typo.buttonLabel.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
    Surface(
        color = s.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            HorizontalDivider(color = s.divider, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = if (compactVertical) 6.dp else 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                        .testTag("dialog_cancel_button"),
                    shape = AppThemeTokens.Shape.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = s.surface,
                        contentColor = s.ink
                    ),
                    border = BorderStroke(1.dp, s.borderStrong),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = cancelLabel,
                        style = footerButtonText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onConfirm,
                    enabled = confirmEnabled,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                        .testTag("dialog_confirm_button"),
                    shape = AppThemeTokens.Shape.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = s.primary,
                        contentColor = s.onPrimary,
                        disabledContainerColor = s.surfaceTrack,
                        disabledContentColor = s.muted
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = confirmLabel,
                        style = footerButtonText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
