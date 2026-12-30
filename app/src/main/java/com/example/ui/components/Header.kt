package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import java.util.Calendar

/**
 * Original AppTopBar behavior preserved (title, optional subtitle, optional back button,
 * multi-select bar, and screen-provided actions) with unified visual styling.
 * Utility icons in [actions] inherit rounded-square surfaces. Pass
 * `shape = IconButtonShape.Circle` to retain an explicitly circular action.
 */
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    multiSelectState: MultiSelectState? = null,
    allDisplayedIds: List<String> = emptyList(),
    onSelectAllToggle: (() -> Unit)? = null,
    onClearMultiSelect: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val selecting = multiSelectState?.isActive == true && onSelectAllToggle != null && onClearMultiSelect != null

    Surface(color = s.surface, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.statusBarsPadding()) {
            AnimatedContent(
                targetState = selecting,
                transitionSpec = { GlobalScreenTransitions.HeaderEnter togetherWith GlobalScreenTransitions.HeaderExit },
                label = "App bar"
            ) { selection ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = AppThemeTokens.Control.AppBar)
                        .padding(
                            start = if (!selection && onBack != null) 4.dp else 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 4.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (!selection && onBack != null) 4.dp else 10.dp)
                ) {
                    if (selection && multiSelectState != null && onSelectAllToggle != null && onClearMultiSelect != null) {
                        val checked = when {
                            allDisplayedIds.isNotEmpty() && multiSelectState.selectedIds.containsAll(allDisplayedIds) -> ToggleableState.On
                            allDisplayedIds.any { it in multiSelectState.selectedIds } -> ToggleableState.Indeterminate
                            else -> ToggleableState.Off
                        }
                        Row(
                            Modifier
                                .triStateToggleable(checked, role = Role.Checkbox, onClick = onSelectAllToggle)
                                .heightIn(min = 48.dp)
                                .padding(end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TriStateCheckbox(state = checked, onClick = null)
                            Text("All", style = typo.body, color = s.ink)
                        }
                        Text(
                            text = "${multiSelectState.count} selected",
                            modifier = Modifier.weight(1f),
                            style = typo.headTitle,
                            color = s.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        AppCircularIconButton(
                            icon = AppIcons.Close,
                            contentDescription = "Close selection",
                            onClick = onClearMultiSelect,
                            style = CircularButtonStyle.Neutral,
                            shape = IconButtonShape.RoundedSquare,
                            modifier = Modifier.testTag("multi_select_cancel_button")
                        )
                    } else {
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
                                    imageVector = AppIcons.Back,
                                    contentDescription = "Back",
                                    tint = s.ink2,
                                    modifier = Modifier.size(AppThemeTokens.IconSize.NavigationBack)
                                )
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = title,
                                modifier = Modifier.semantics { heading() },
                                style = typo.headTitle,
                                color = s.ink,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = typo.description.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium),
                                    color = s.ink2,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        CompositionLocalProvider(LocalAppIconButtonShape provides IconButtonShape.RoundedSquare) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                content = actions
                            )
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = s.border)
        }
    }
}

/**
 * Original Home-only header preserved: time-of-day greeting + Reminders button (no extra search icon).
 */
@Composable
fun LifeMaxxingHeader(
    onOpenReminders: () -> Unit,
    onOpenMore: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Good night"
    }
    Surface(color = s.surface, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.statusBarsPadding()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = greeting,
                        modifier = Modifier.semantics { heading() },
                        style = typo.headlineLarge,
                        color = s.ink
                    )
                }
                AppCircularIconButton(
                    icon = AppIcons.Notification,
                    contentDescription = "Reminders",
                    onClick = onOpenReminders,
                    style = CircularButtonStyle.Tinted,
                    modifier = Modifier.testTag("reminders_button")
                )
            }
            HorizontalDivider(thickness = 1.dp, color = s.border)
        }
    }
}


