package com.example.ui.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

data class FloatingNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun FloatingBottomNavigationBar(
    currentRoute: String,
    onItemSelected: (String) -> Unit,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier,
    leftItems: List<FloatingNavItem> = listOf(
        FloatingNavItem("dashboard", "Home", Icons.Outlined.Home),
        FloatingNavItem("tasks", "Tasks", Icons.Outlined.CheckCircle)
    ),
    rightItems: List<FloatingNavItem> = listOf(
        FloatingNavItem("calendar", "Calendar", Icons.Outlined.CalendarMonth),
        FloatingNavItem("settings", "More", Icons.Outlined.MoreHoriz)
    )
) {
    val pillShape = CircleShape

    Box(
        modifier = modifier
            .fillMaxWidth()
            .screenColumn()
            .navigationBarsPadding()
            .padding(horizontal = AppThemeTokens.Spacing.Gutter, vertical = AppThemeTokens.Spacing.SpaceSM),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Pill container (Docked floating bar)
        Surface(
            shape = pillShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            shadowElevation = if (AppThemeTokens.semantic.isDark) 0.dp else AppThemeTokens.Elevation.Level2,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AppThemeTokens.Control.AppBar)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = pillShape
                )
                .testTag("floating_bottom_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Items
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    leftItems.forEach { item ->
                        FloatingNavTab(
                            modifier = Modifier.weight(1f),
                            item = item,
                            isSelected = currentRoute == item.route,
                            onClick = { onItemSelected(item.route) }
                        )
                    }
                }

                // Space for Center FAB
                Spacer(modifier = Modifier.width(64.dp))

                // Right Items
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rightItems.forEach { item ->
                        FloatingNavTab(
                            modifier = Modifier.weight(1f),
                            item = item,
                            isSelected = currentRoute == item.route,
                            onClick = { onItemSelected(item.route) }
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .offset(y = (-14).dp)
                .size(AppThemeTokens.Control.Fab)
                .shadow(if (AppThemeTokens.semantic.isDark) 0.dp else AppThemeTokens.Elevation.Level2, CircleShape)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(
                    role = Role.Button,
                    onClick = onFabClick
                )
                .testTag("floating_fab_center"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "Create Item",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun FloatingNavTab(
    item: FloatingNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "nav_tab_color"
    )

    Box(
        modifier = modifier
            .widthIn(min = AppThemeTokens.Control.TouchTarget)
            .heightIn(min = AppThemeTokens.Control.TouchTarget)
            .minimumInteractiveComponentSize()
            .clip(AppThemeTokens.Shape.Medium)
            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .selectable(
                selected = isSelected,
                role = Role.Tab,
                onClick = onClick
            )
            .testTag("nav_tab_${item.route}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = tabColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.label,
                textAlign = TextAlign.Center,
                style = com.example.ui.theme.AppThemeTypography.typography.dockLabel,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = tabColor
            )
        }
    }
}

@Preview(name = "FloatingBottomBar - Light", showBackground = true)
@Composable
private fun FloatingBottomNavigationBarLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = 16.dp)
        ) {
            FloatingBottomNavigationBar(
                currentRoute = "tasks",
                onItemSelected = {},
                onFabClick = {}
            )
        }
    }
}

@Preview(name = "FloatingBottomBar - Dark", showBackground = true)
@Composable
private fun FloatingBottomNavigationBarDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = 16.dp)
        ) {
            FloatingBottomNavigationBar(
                currentRoute = "tasks",
                onItemSelected = {},
                onFabClick = {}
            )
        }
    }
}
