package com.example.ui.components

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import kotlinx.coroutines.delay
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
    searchActive: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: ((String) -> Unit)? = null,
    onSearchActiveChange: ((Boolean) -> Unit)? = null,
    searchPlaceholder: String = "Search...",
    searchTestTag: String = "filter_search_input",
    actions: @Composable RowScope.() -> Unit = {}
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val selecting = multiSelectState?.isActive == true && onSelectAllToggle != null && onClearMultiSelect != null
    val isSearching = !selecting && searchActive && onSearchQueryChange != null && onSearchActiveChange != null

    if (isSearching) {
        BackHandler(enabled = true) {
            onSearchActiveChange?.invoke(false)
        }
    }

    Surface(color = s.surface, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.statusBarsPadding()) {
            AnimatedContent(
                targetState = selecting,
                transitionSpec = { GlobalScreenTransitions.HeaderEnter togetherWith GlobalScreenTransitions.HeaderExit },
                label = "App bar selection mode"
            ) { inSelection ->
                if (inSelection && multiSelectState != null && onSelectAllToggle != null && onClearMultiSelect != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = AppThemeTokens.Control.AppBar)
                            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                    }
                } else {
                    AppExpandableSearch(
                        title = title,
                        subtitle = subtitle,
                        onBack = onBack,
                        searchActive = isSearching,
                        searchQuery = searchQuery,
                        onSearchQueryChange = onSearchQueryChange,
                        onSearchActiveChange = onSearchActiveChange,
                        searchPlaceholder = searchPlaceholder,
                        searchTestTag = searchTestTag,
                        actions = actions
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = s.divider)
        }
    }
}

/**
 * Shared native Android expandable app-bar search with coordinated spatial movement:
 * - Back button remains consistently anchored on the left.
 * - Title slides slightly left while fading out; neighboring actions slide/collapse rightward.
 * - Search field expands horizontally from the search icon's right-side position (290ms emphasized easing).
 * - Focus and keyboard open smoothly once expansion is substantially complete.
 * - Respects system reduced-motion settings.
 */
@Composable
fun AppExpandableSearch(
    title: String,
    subtitle: String?,
    onBack: (() -> Unit)?,
    searchActive: Boolean,
    searchQuery: String,
    onSearchQueryChange: ((String) -> Unit)?,
    onSearchActiveChange: ((Boolean) -> Unit)?,
    searchPlaceholder: String,
    searchTestTag: String,
    actions: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    val reducedMotion = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }

    val expandMs = if (reducedMotion) 0 else 290
    val collapseMs = if (reducedMotion) 0 else 270
    val fadeMs = if (reducedMotion) 0 else 130
    val easing = GlobalScreenTransitions.EmphasizedDecelerateEasing

    val transition = updateTransition(targetState = searchActive, label = "expandable_search")

    LaunchedEffect(searchActive) {
        if (searchActive) {
            if (!reducedMotion) delay(180)
            focusRequester.requestFocus()
            keyboardController?.show()
        } else {
            keyboardController?.hide()
        }
    }

    val showBack = onBack != null || searchActive

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AppThemeTokens.Control.AppBar)
            .padding(
                start = if (showBack) 4.dp else 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (showBack) 4.dp else 10.dp)
    ) {
        // Persistent back button (never jumps/fades when onBack is present)
        if (onBack != null) {
            IconButton(
                onClick = {
                    if (searchActive) {
                        keyboardController?.hide()
                        onSearchActiveChange?.invoke(false)
                    } else {
                        onBack()
                    }
                },
                modifier = Modifier
                    .sizeIn(
                        minWidth = AppThemeTokens.Control.TouchTarget,
                        minHeight = AppThemeTokens.Control.TouchTarget
                    )
                    .testTag(if (searchActive) "search_back_button" else "top_bar_back_button")
            ) {
                Icon(
                    imageVector = AppIcons.Back,
                    contentDescription = if (searchActive) "Close search" else "Back",
                    tint = if (searchActive) s.ink else s.ink2,
                    modifier = Modifier.size(AppThemeTokens.IconSize.NavigationBack)
                )
            }
        } else {
            transition.AnimatedVisibility(
                visible = { it },
                enter = expandHorizontally(
                    animationSpec = tween(expandMs, easing = easing),
                    expandFrom = Alignment.Start
                ) + fadeIn(tween(fadeMs, easing = easing)),
                exit = shrinkHorizontally(
                    animationSpec = tween(collapseMs, easing = easing),
                    shrinkTowards = Alignment.Start
                ) + fadeOut(tween(fadeMs, easing = easing))
            ) {
                IconButton(
                    onClick = {
                        keyboardController?.hide()
                        onSearchActiveChange?.invoke(false)
                    },
                    modifier = Modifier
                        .sizeIn(
                            minWidth = AppThemeTokens.Control.TouchTarget,
                            minHeight = AppThemeTokens.Control.TouchTarget
                        )
                        .testTag("search_back_button")
                ) {
                    Icon(
                        imageVector = AppIcons.Back,
                        contentDescription = "Close search",
                        tint = s.ink,
                        modifier = Modifier.size(AppThemeTokens.IconSize.NavigationBack)
                    )
                }
            }
        }

        // Coordinated spatial transition slot (constant height, zero layout jump)
        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = AppThemeTokens.Control.TouchTarget),
            contentAlignment = Alignment.CenterEnd
        ) {
            // Normal mode: Title + neighboring actions
            transition.AnimatedVisibility(
                visible = { !it },
                enter = fadeIn(tween(fadeMs, delayMillis = if (reducedMotion) 0 else 70, easing = easing)),
                exit = fadeOut(tween(fadeMs, easing = easing)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .animateEnterExit(
                                enter = slideInHorizontally(tween(expandMs, easing = easing)) { -it / 5 },
                                exit = slideOutHorizontally(tween(collapseMs, easing = easing)) { -it / 5 }
                            )
                    ) {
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
                                color = s.muted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    CompositionLocalProvider(LocalAppIconButtonShape provides IconButtonShape.RoundedSquare) {
                        Row(
                            modifier = Modifier.animateEnterExit(
                                enter = slideInHorizontally(tween(expandMs, easing = easing)) { it / 2 } +
                                    expandHorizontally(tween(expandMs, easing = easing), expandFrom = Alignment.End),
                                exit = slideOutHorizontally(tween(collapseMs, easing = easing)) { it / 2 } +
                                    shrinkHorizontally(tween(collapseMs, easing = easing), shrinkTowards = Alignment.End)
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            content = actions
                        )
                    }
                }
            }

            // Search mode: Field expanding horizontally from the right (search icon origin)
            transition.AnimatedVisibility(
                visible = { it },
                enter = expandHorizontally(
                    animationSpec = tween(expandMs, easing = easing),
                    expandFrom = Alignment.End
                ) + fadeIn(tween(fadeMs, easing = easing)),
                exit = shrinkHorizontally(
                    animationSpec = tween(collapseMs, easing = easing),
                    shrinkTowards = Alignment.End
                ) + fadeOut(tween(fadeMs, easing = easing)),
                modifier = Modifier.fillMaxWidth()
            ) {
                AppSearchField(
                    value = searchQuery,
                    onValueChange = { onSearchQueryChange?.invoke(it) },
                    placeholder = searchPlaceholder,
                    testTag = searchTestTag,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }
        }
    }
}

/**
 * Original Home-only header preserved: date eyebrow + time-of-day greeting + Reminders button
 * styled with the LIFE OS Master seamless canvas and rounded-square bordered utility action.
 */
@Composable
fun LifeMaxxingHeader(
    onOpenReminders: () -> Unit,
    onOpenMore: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val cal = Calendar.getInstance()
    val greeting = when (cal.get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Good night"
    }
    val dateLabel = java.text.SimpleDateFormat("EEEE, d MMMM", java.util.Locale.getDefault()).format(cal.time)
    Surface(color = s.bg, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.statusBarsPadding()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = dateLabel,
                        style = typo.supportingText.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium),
                        color = s.muted
                    )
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
                    style = CircularButtonStyle.Neutral,
                    shape = IconButtonShape.RoundedSquare,
                    modifier = Modifier.testTag("reminders_button")
                )
            }
        }
    }
}


