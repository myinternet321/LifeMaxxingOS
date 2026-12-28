package com.example.ui.components.library.composite

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppIcons
import com.example.ui.components.AppSegmentedTabs
import com.example.ui.components.AppTopBar as SharedAppTopBar
import com.example.ui.components.CircularButtonStyle
import com.example.ui.components.LifeMaxxingBottomNav
import com.example.ui.components.LifeMaxxingNavigationRail
import com.example.ui.components.library.atomic.CircularIconButton
import com.example.ui.components.library.atomic.FloatingActionButton
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    SharedAppTopBar(title = title, modifier = modifier, subtitle = subtitle, onBack = onBack, actions = actions)
}

@Composable
fun AppBottomBar(
    currentScreen: String,
    onNavigate: (String) -> Unit,
    onOpenCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    LifeMaxxingBottomNav(currentScreen = currentScreen, onNavigate = onNavigate, onOpenCreate = onOpenCreate, modifier = modifier)
}

@Composable
fun NavigationRail(
    currentScreen: String,
    onNavigate: (String) -> Unit,
    onOpenCreate: () -> Unit
) {
    LifeMaxxingNavigationRail(currentScreen = currentScreen, onNavigate = onNavigate, onOpenCreate = onOpenCreate)
}

@Composable
fun NavigationDrawer(
    items: List<Triple<String, String, ImageVector>>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    Column(
        modifier = modifier.fillMaxWidth().background(s.surface).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEach { (route, label, icon) ->
            val selected = route == selectedRoute
            Surface(
                onClick = { onSelect(route) },
                shape = AppShapes.Control,
                color = if (selected) s.primarySoft else s.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(icon, contentDescription = null, tint = if (selected) s.primaryInk else s.muted, modifier = Modifier.size(18.dp))
                    Text(label, style = AppThemeTypography.typography.body, color = if (selected) s.primaryInk else s.ink)
                }
            }
        }
    }
}

@Composable
fun TabBar(
    tabs: List<String>,
    selectedTab: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AppSegmentedTabs(options = tabs, selected = selectedTab, onSelect = onSelect, modifier = modifier)
}

@Composable
fun ScrollableTabRow(
    tabs: List<String>,
    selectedTab: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tabs.forEach { tab ->
            val selected = tab == selectedTab
            Surface(
                onClick = { onSelect(tab) },
                shape = AppShapes.Pill,
                color = if (selected) s.primarySoft else s.surface2,
                border = BorderStroke(1.dp, if (selected) s.primary else s.border)
            ) {
                Text(
                    text = tab,
                    style = typo.description.copy(fontWeight = FontWeight.SemiBold),
                    color = if (selected) s.primaryInk else s.muted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
fun SegmentedTabs(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AppSegmentedTabs(options = options, selected = selected, onSelect = onSelect, modifier = modifier)
}

@Composable
fun Breadcrumb(
    segments: List<String>,
    onSegmentClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        segments.forEachIndexed { index, label ->
            val isLast = index == segments.lastIndex
            Text(
                text = label,
                style = typo.description.copy(fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium),
                color = if (isLast) s.ink else s.muted,
                modifier = Modifier
                    .clip(AppShapes.Chip)
                    .clickable(enabled = !isLast, role = Role.Button) { onSegmentClick(index) }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
            if (!isLast) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = s.muted, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun BackNavigation(
    label: String = "Back",
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CircularIconButton(
            icon = AppIcons.Back,
            contentDescription = label,
            onClick = onBack,
            style = CircularButtonStyle.Neutral
        )
    }
}

@Composable
fun FloatingActionMenu(
    actions: List<Pair<String, () -> Unit>>,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier, horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AnimatedVisibility(visible = expanded) {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                actions.forEach { (label, onClick) ->
                    Surface(
                        onClick = { expanded = false; onClick() },
                        shape = AppShapes.Control,
                        color = s.surface,
                        border = BorderStroke(1.dp, s.border)
                    ) {
                        Text(label, style = AppThemeTypography.typography.body, color = s.ink, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                }
            }
        }
        FloatingActionButton(
            icon = if (expanded) Icons.Default.Close else Icons.Default.Add,
            contentDescription = if (expanded) "Close menu" else "Open menu",
            onClick = { expanded = !expanded }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NavigationComponentsPreview() {
    LifeMaxxingTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Breadcrumb(listOf("More", "Areas", "AI Engineering"), {})
            ScrollableTabRow(listOf("Month", "Week", "Day", "Agenda", "Timeline"), "Month", {})
        }
    }
}
