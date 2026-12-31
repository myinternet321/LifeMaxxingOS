package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography

/**
 * Optional leading visual indicator for [AppSelectionMenuItem].
 * Text-only menus pass `null` so no unnecessary leading space is reserved.
 */
sealed interface AppMenuIndicator {
    data class Dot(val color: Color) : AppMenuIndicator
    data class Icon(val imageVector: ImageVector, val tint: Color? = null) : AppMenuIndicator
}

/**
 * Model for a selectable option in [AppSelectionMenu].
 */
data class AppSelectionMenuItem<K>(
    val key: K,
    val label: String,
    val indicator: AppMenuIndicator? = null,
    val enabled: Boolean = true
)

/**
 * Model for a command item in [AppContextMenu].
 */
data class AppContextMenuItem(
    val label: String,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val isDestructive: Boolean = false,
    val showDividerBefore: Boolean = false,
    val onClick: () -> Unit
)

/**
 * Semantic indicator dot color for Priority menus (Critical / High / Medium / Low).
 */
@Composable
fun priorityMenuDotColor(priority: String): Color {
    val s = AppThemeTokens.semantic
    return when (priority.trim().lowercase()) {
        "critical", "urgent" -> if (s.isDark) Color(0xFFF87171) else Color(0xFFB91C1C)
        "high" -> if (s.isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
        "medium" -> if (s.isDark) Color(0xFF94A3B8) else Color(0xFF374151)
        "low" -> s.primary
        else -> s.muted
    }
}

/**
 * Branded base dropdown menu container for LifeMaxxing OS.
 *
 * - White surface (Light) / semantic surface (Dark)
 * - 1dp #D5DFF0 border, 12dp corner radius, subtle elevation
 * - Capped max height (320dp) with native scrolling and screen-edge clamping
 */
@Composable
fun AppDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = 196.dp,
    maxHeight: Dp = 320.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = AppThemeTokens.semantic
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        containerColor = s.surface,
        tonalElevation = 0.dp,
        shadowElevation = if (s.isDark) 0.dp else 4.dp,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, s.borderStrong),
        modifier = modifier
            .widthIn(min = minWidth)
            .heightIn(max = maxHeight),
        content = content
    )
}

/**
 * Standardized menu row (48dp min height, 12dp horizontal padding, Plus Jakarta Sans 14sp).
 *
 * - Selection rows show subtle #EDF4FF fill, #1D4ED8 text, and trailing blue checkmark when selected.
 * - Context action rows omit checkmarks and support semantic red destructive styling.
 * - Text-only rows reserve zero leading icon space.
 */
@Composable
fun AppDropdownMenuItem(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    indicator: AppMenuIndicator? = null,
    isSelected: Boolean = false,
    showCheckmarkWhenSelected: Boolean = true,
    enabled: Boolean = true,
    isDestructive: Boolean = false
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val selectedBg = if (s.isDark) s.primarySoft else Color(0xFFEDF4FF)
    val selectedInk = if (s.isDark) s.primaryInk else Color(0xFF1D4ED8)

    val rowBg = if (isSelected) selectedBg else Color.Transparent
    val textColor = when {
        !enabled -> s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
        isDestructive -> s.danger
        isSelected -> selectedInk
        else -> s.ink
    }
    val defaultIconTint = when {
        !enabled -> s.muted.copy(alpha = AppThemeTokens.State.DisabledContent)
        isDestructive -> s.danger
        isSelected -> selectedInk
        else -> s.ink2
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AppThemeTokens.Control.TouchTarget)
            .background(rowBg)
            .semantics {
                if (showCheckmarkWhenSelected) {
                    selected = isSelected
                }
            }
            .clickable(
                enabled = enabled,
                role = if (showCheckmarkWhenSelected) Role.RadioButton else Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (indicator) {
            is AppMenuIndicator.Dot -> {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (enabled) indicator.color
                            else indicator.color.copy(alpha = AppThemeTokens.State.DisabledContent)
                        )
                )
            }

            is AppMenuIndicator.Icon -> {
                Icon(
                    imageVector = indicator.imageVector,
                    contentDescription = null,
                    tint = indicator.tint ?: defaultIconTint,
                    modifier = Modifier.size(AppThemeTokens.IconSize.Toolbar)
                )
            }

            null -> Unit
        }

        Text(
            text = label,
            style = typo.body.copy(
                fontWeight = if (isSelected || isDestructive) FontWeight.Medium else FontWeight.Normal
            ),
            color = textColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (isSelected && showCheckmarkWhenSelected) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = LucideIcons.Check,
                contentDescription = "Selected",
                tint = selectedInk,
                modifier = Modifier.size(AppThemeTokens.IconSize.InlineMeta)
            )
        }
    }
}

/**
 * Reusable Selection Menu (Variant 1: text-only, Variant 2: with icons or semantic dots).
 * Displays subtle blue background + trailing blue checkmark for the selected option.
 */
@Composable
fun <K> AppSelectionMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<AppSelectionMenuItem<K>>,
    selectedKey: K,
    onSelect: (K) -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = 196.dp
) {
    AppDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        minWidth = minWidth
    ) {
        items.forEach { item ->
            AppDropdownMenuItem(
                label = item.label,
                indicator = item.indicator,
                isSelected = item.key == selectedKey,
                showCheckmarkWhenSelected = true,
                enabled = item.enabled,
                onClick = {
                    onSelect(item.key)
                    onDismissRequest()
                }
            )
        }
    }
}

/**
 * Reusable Contextual Action Menu (Variant 3: commands with optional outlined icons,
 * grouped dividers, and semantic red destructive actions; no selection checkmarks).
 */
@Composable
fun AppContextMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<AppContextMenuItem>,
    modifier: Modifier = Modifier,
    minWidth: Dp = 196.dp
) {
    val s = AppThemeTokens.semantic
    AppDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        minWidth = minWidth
    ) {
        items.forEach { item ->
            if (item.showDividerBefore) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = s.border,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
            AppDropdownMenuItem(
                label = item.label,
                indicator = item.icon?.let { AppMenuIndicator.Icon(it) },
                isSelected = false,
                showCheckmarkWhenSelected = false,
                enabled = item.enabled,
                isDestructive = item.isDestructive,
                onClick = {
                    onDismissRequest()
                    item.onClick()
                }
            )
        }
    }
}
