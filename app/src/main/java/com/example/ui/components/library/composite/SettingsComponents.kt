package com.example.ui.components.library.composite

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material.icons.filled.Stop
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
import com.example.ui.theme.AppTypographyTokens
import com.example.ui.theme.LifeMaxxingTheme

/**
 * Reusable Settings & Utility UI typography following the strict 400/500/600 Poppins rule:
 * - Screen title: 20sp / 600 / 28sp
 * - Section heading: 15sp / 600 / 22sp
 * - Preference / list / selected item title: 14sp / 500 / 21sp
 * - Setting value: 14sp / 400 / 21sp
 * - Supporting description: 12sp / 400 / 18sp
 * - Segment / tab label: 13sp / 500 / 20sp
 * - Button label: 14sp / 500 / 20sp
 * - Status label: 12sp / 500 / 18sp
 */
object SettingsTypography {
    val screenTitle: TextStyle
        get() = AppTypographyTokens.screenTitle.copy(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold)
    val sectionHeading: TextStyle
        get() = AppTypographyTokens.sectionHeading.copy(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
    val settingTitle: TextStyle
        get() = AppTypographyTokens.settingsRowTitle.copy(fontSize = 14.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium)
    val settingValue: TextStyle
        get() = AppTypographyTokens.body.copy(fontSize = 14.sp, lineHeight = 21.sp, fontWeight = FontWeight.Normal)
    val supportingText: TextStyle
        get() = AppTypographyTokens.supportingText.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)
    val segmentLabel: TextStyle
        get() = AppTypographyTokens.buttonLabel.copy(fontSize = 13.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
    val buttonLabel: TextStyle
        get() = AppTypographyTokens.buttonLabel.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
    val statusLabel: TextStyle
        get() = AppTypographyTokens.supportingText.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
}

/**
 * Grouped 16dp-radius preference card container on #F5F7FB / DarkBg canvas.
 */
@Composable
fun AppPreferenceGroup(
    modifier: Modifier = Modifier,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
    verticalPadding: androidx.compose.ui.unit.Dp = 4.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = AppThemeTokens.semantic
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            content = content
        )
    }
}

/**
 * Shared preference row: 14sp Medium title on left, 14sp Regular value on right,
 * and a right-facing chevron ONLY when [showChevron] is true (genuine screen navigation).
 */
@Composable
fun AppPreferenceRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    subtitle: String? = null,
    showChevron: Boolean = false,
    enabled: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val titleColor = if (enabled) s.ink else s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                    color = s.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!value.isNullOrBlank()) {
            Text(
                text = value,
                style = SettingsTypography.settingValue,
                color = s.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = s.muted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Shared utility/action row (e.g. Workspace tools, Paste data, AI prompts):
 * 14sp Medium title, 12sp Regular subtitle, optional leading icon, NO right chevron unless
 * [showChevron] is explicitly true for genuine screen navigation.
 */
@Composable
fun AppActionRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    leadingTint: Color? = null,
    isDestructive: Boolean = false,
    showChevron: Boolean = false,
    enabled: Boolean = true
) {
    val s = AppThemeTokens.semantic
    val titleColor = when {
        !enabled -> s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
        isDestructive -> s.danger
        else -> s.ink
    }
    val subtitleColor = when {
        !enabled -> s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
        isDestructive -> s.danger.copy(alpha = 0.85f)
        else -> s.muted
    }
    val iconTint = leadingTint ?: if (isDestructive) s.danger else s.primary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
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
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = s.muted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Outlined blue sound-preview action button (48dp touch target, 36dp visual badge).
 */
@Composable
fun AppSoundPreviewAction(
    isPlaying: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val tint = if (isPlaying) s.danger else s.primary
    val bg = if (isPlaying) s.lateBg else s.primarySoft
    val border = if (isPlaying) s.danger.copy(alpha = 0.4f) else s.primary.copy(alpha = 0.35f)
    val badgeShape = RoundedCornerShape(8.dp)
    IconButton(
        onClick = onClick,
        modifier = modifier.sizeIn(
            minWidth = AppThemeTokens.Control.TouchTarget,
            minHeight = AppThemeTokens.Control.TouchTarget
        )
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(badgeShape)
                .background(bg)
                .border(1.dp, border, badgeShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Stop else Icons.Outlined.PlayArrow,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Delegates directly to the single shared [com.example.ui.components.AppTopBar]
 * so Settings, Datasets, and all sub-pages share identical surface, back button,
 * typography, and bottom border styling across the app.
 */
@Composable
fun SettingsTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    com.example.ui.components.AppTopBar(
        title = title,
        modifier = modifier,
        onBack = onBack,
        actions = actions
    )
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
    val shape = AppShapes.HeaderAction
    val activeShape = AppShapes.Pill

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = AppThemeTokens.Control.TouchTarget)
            .selectableGroup()
            .clip(shape)
            .background(s.surfaceTrack)
            .then(if (s.isDark) Modifier.border(1.dp, s.border, shape) else Modifier)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val label = optionLabel(option)
            val contentColor = when {
                !enabled -> s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
                isSelected -> s.ink
                else -> s.muted
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = AppThemeTokens.Control.TouchTarget)
                    .then(
                        if (isSelected) {
                            Modifier
                                .clip(activeShape)
                                .background(s.surface)
                                .then(if (s.isDark) Modifier.border(1.dp, s.borderStrong, activeShape) else Modifier)
                        } else {
                            Modifier.clip(activeShape)
                        }
                    )
                    .selectable(
                        selected = isSelected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onSelect(option) }
                    )
                    .padding(horizontal = 6.dp, vertical = 8.dp),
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
                        style = SettingsTypography.segmentLabel,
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
    isDestructive: Boolean = false,
    leadingIcon: ImageVector? = null,
    leadingTint: Color? = null,
    trailingIcon: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
    trailingTint: Color? = null,
    minHeight: androidx.compose.ui.unit.Dp = 60.dp,
    horizontalPadding: androidx.compose.ui.unit.Dp = 0.dp
) {
    val s = AppThemeTokens.semantic
    val titleColor = when {
        !enabled -> s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
        isDestructive -> s.danger
        else -> s.ink
    }
    val subtitleColor = when {
        !enabled -> s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
        isDestructive -> s.danger.copy(alpha = 0.82f)
        else -> s.muted
    }
    val leadingColor = if (enabled) {
        leadingTint ?: if (isDestructive) s.danger else s.primary
    } else {
        s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
    }
    val leadingBg = when {
        !enabled -> s.surface2
        isDestructive -> s.lateBg
        else -> s.primarySoft
    }
    val iconColor = if (enabled) {
        trailingTint ?: if (isDestructive) s.danger else s.muted
    } else {
        s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = horizontalPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceMD)
    ) {
        if (leadingIcon != null) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(AppShapes.TileIcon)
                    .background(leadingBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = leadingColor,
                    modifier = Modifier.size(18.dp)
                )
            }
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
