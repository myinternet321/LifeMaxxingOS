package com.example.ui.components.library.composite

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton as M3RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch as M3Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme
import com.example.ui.theme.PlusJakartaSansFontFamily

/**
 * Reusable flat Material 3 Settings UI components.
 *
 * Design language:
 * - Screen title: 22sp Medium
 * - Section heading: 18sp SemiBold
 * - Setting title: 16sp Medium
 * - Supporting text: 14sp Regular
 * - Horizontal padding: 16dp, row min height: 56-64dp, touch targets >= 48x48dp
 * - Primary blue for setting icons, active controls, and selected states;
 *   dark gray (`semantic.ink2`) for the back navigation icon.
 */
object SettingsTypography {
    val screenTitle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold
    )
    val sectionHeading = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold
    )
    val settingTitle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Medium
    )
    val supportingText = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    )
    val segmentLabel = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    )
}

/**
 * Flat top bar for Settings screens with a dark gray back icon (`semantic.ink2`)
 * and 22sp Medium screen title.
 */
@Composable
fun SettingsTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val s = AppThemeTokens.semantic
    Surface(
        color = s.bg,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = AppThemeTokens.Control.AppBar)
                .padding(
                    start = if (onBack != null) 4.dp else AppThemeTokens.Spacing.SpaceLG,
                    end = AppThemeTokens.Spacing.SpaceLG,
                    top = 4.dp,
                    bottom = 4.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .sizeIn(
                            minWidth = AppThemeTokens.Control.TouchTarget,
                            minHeight = AppThemeTokens.Control.TouchTarget
                        )
                        .testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = s.ink2,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = title,
                style = SettingsTypography.screenTitle,
                color = s.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                content = actions
            )
        }
    }
}

/**
 * Section heading with a leading blue icon and 18sp SemiBold title.
 */
@Composable
fun SettingsSectionHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceMD)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = s.primary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            style = SettingsTypography.sectionHeading,
            color = s.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Subtle 1dp horizontal divider between flat settings items.
 */
@Composable
fun SettingsDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = AppThemeTokens.Control.Stroke,
        color = AppThemeTokens.semantic.border
    )
}

/**
 * Compact Material 3 segmented control with checkmark indicator on the active segment.
 * Supports TalkBack radio-group semantics, disabled state, and font scaling.
 */
@Composable
fun <T> SettingsSegmentedControl(
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val shape = AppShapes.Control
    val selectedIndex = options.indexOf(selected)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = AppThemeTokens.Control.TouchTarget)
            .selectableGroup()
            .clip(shape)
            .background(if (s.isDark) s.surface else s.bg)
            .border(1.dp, s.borderStrong, shape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            val label = optionLabel(option)
            val contentColor = when {
                !enabled -> s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
                isSelected -> s.primaryInk
                else -> s.ink
            }

            if (index > 0 && !isSelected && index - 1 != selectedIndex) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(s.border)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = AppThemeTokens.Control.TouchTarget)
                    .then(
                        if (isSelected) {
                            Modifier
                                .clip(shape)
                                .background(s.primarySoft)
                                .border(1.dp, if (enabled) s.primary else s.borderStrong, shape)
                        } else {
                            Modifier
                        }
                    )
                    .selectable(
                        selected = isSelected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onSelect(option) }
                    )
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = label,
                        style = SettingsTypography.segmentLabel.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = contentColor,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Clean flat settings row with optional leading icon, title, optional supporting text,
 * and trailing chevron/icon.
 */
@Composable
fun SettingsNavigationRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    leadingTint: Color? = null,
    trailingIcon: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
    trailingTint: Color? = null,
    minHeight: androidx.compose.ui.unit.Dp = 60.dp,
    horizontalPadding: androidx.compose.ui.unit.Dp = 0.dp
) {
    val s = AppThemeTokens.semantic
    val titleColor = if (enabled) s.ink else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
    val subtitleColor = if (enabled) s.muted else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
    val leadingColor = if (enabled) (leadingTint ?: s.primary) else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
    val iconColor = if (enabled) (trailingTint ?: s.ink2) else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = horizontalPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceLG)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = leadingColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = SettingsTypography.settingTitle,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = SettingsTypography.supportingText,
                    color = subtitleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = trailingIcon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(22.dp)
        )
    }
}

/**
 * Clean flat settings row with a Material 3 switch.
 * The entire row acts as a single accessible Switch node with >= 60dp height.
 */
@Composable
fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val titleColor = if (enabled) s.ink else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
    val subtitleColor = if (enabled) s.muted else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceMD)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = SettingsTypography.settingTitle,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = SettingsTypography.supportingText,
                    color = subtitleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        M3Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = s.onPrimary,
                checkedTrackColor = s.primary,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = if (s.isDark) s.muted else s.surface,
                uncheckedTrackColor = if (s.isDark) s.surface2 else s.border,
                uncheckedBorderColor = if (s.isDark) s.borderStrong else Color.Transparent,
                disabledCheckedThumbColor = s.onPrimary.copy(alpha = 0.7f),
                disabledCheckedTrackColor = s.primary.copy(alpha = AppThemeTokens.State.DisabledContainer),
                disabledUncheckedThumbColor = s.muted.copy(alpha = AppThemeTokens.State.DisabledContent),
                disabledUncheckedTrackColor = s.surface2
            )
        )
    }
}

/**
 * Clean single-selection radio row with an optional independent trailing action
 * (such as an audio preview button) outside the selection target.
 */
@Composable
fun SettingsRadioRow(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val s = AppThemeTokens.semantic
    val titleColor = if (enabled) s.ink else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
    val subtitleColor = if (enabled) s.muted else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 56.dp)
                .selectable(
                    selected = selected,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = onSelect
                )
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            M3RadioButton(
                selected = selected,
                onClick = null,
                enabled = enabled,
                colors = RadioButtonDefaults.colors(
                    selectedColor = s.primary,
                    unselectedColor = s.muted,
                    disabledSelectedColor = s.primary.copy(alpha = AppThemeTokens.State.DisabledContent),
                    disabledUnselectedColor = s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
                )
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = SettingsTypography.settingTitle.copy(fontWeight = FontWeight.Normal),
                    color = titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = SettingsTypography.supportingText,
                        color = subtitleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (trailingAction != null) {
            trailingAction()
        }
    }
}

/**
 * Accessible >= 48x48dp trailing icon button for independent row actions (e.g. sound preview).
 */
@Composable
fun SettingsActionIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = AppThemeTokens.semantic.primary,
    enabled: Boolean = true
) {
    val s = AppThemeTokens.semantic
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.sizeIn(
            minWidth = AppThemeTokens.Control.TouchTarget,
            minHeight = AppThemeTokens.Control.TouchTarget
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Preview(showBackground = true, name = "Settings Components - Light")
@Composable
private fun SettingsComponentsLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        SettingsComponentsPreviewContent()
    }
}

@Preview(showBackground = true, name = "Settings Components - Dark")
@Composable
private fun SettingsComponentsDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        SettingsComponentsPreviewContent()
    }
}

@Composable
private fun SettingsComponentsPreviewContent() {
    val s = AppThemeTokens.semantic
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(s.bg)
    ) {
        SettingsTopBar(title = "Settings", onBack = {})
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsSectionHeader(icon = Icons.Default.ColorLens, title = "Appearance")
            SettingsSegmentedControl(
                options = listOf("System", "Light", "Dark"),
                selected = "Light",
                optionLabel = { it },
                onSelect = {}
            )
            SettingsDivider()
            SettingsSwitchRow(
                title = "24-hour time",
                subtitle = "Preview: 2:30 PM",
                checked = false,
                onCheckedChange = {}
            )
            SettingsSectionHeader(icon = Icons.Default.MusicNote, title = "Audio & sounds")
            SettingsNavigationRow(
                title = "Volume",
                subtitle = "System volume",
                onClick = {}
            )
            SettingsDivider()
            Column(Modifier.selectableGroup()) {
                SettingsRadioRow(
                    title = "Standard chime",
                    selected = true,
                    onSelect = {},
                    trailingAction = {
                        SettingsActionIconButton(
                            icon = Icons.Outlined.PlayArrow,
                            contentDescription = "Preview Standard chime",
                            onClick = {}
                        )
                    }
                )
                SettingsRadioRow(
                    title = "Disabled profile with a very long descriptive name for truncation check",
                    selected = false,
                    enabled = false,
                    onSelect = {}
                )
            }
        }
    }
}
