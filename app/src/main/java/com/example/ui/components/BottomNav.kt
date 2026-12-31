package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography

private data class Destination(val route: String, val title: String, val icon: ImageVector)

// Original navigation order preserved: Home -> Tasks -> (+) -> Calendar -> More
private val destinations = listOf(
    Destination("dashboard", "Home", LucideIcons.Home),
    Destination("tasks", "Tasks", LucideIcons.CheckCircle),
    Destination("calendar", "Calendar", LucideIcons.Calendar),
    Destination("more", "More", LucideIcons.LayoutGrid)
)

private val moreSubRoutes = setOf(
    "habits", "goals", "schedule", "analytics", "coach",
    "journal", "hashtags", "settings", "data", "areas", "guide"
)

private fun activeDestination(screen: String): Destination? = when {
    destinations.any { it.route == screen } -> destinations.first { it.route == screen }
    screen == "reminders" -> null
    screen in moreSubRoutes || screen.startsWith("area_") -> destinations.last()
    else -> null
}

@Composable
private fun CreateButton(onClick: () -> Unit) {
    val s = AppThemeTokens.semantic
    val fabShape = AppThemeTokens.Shape.ActionButton
    Surface(
        shape = fabShape,
        color = s.primary,
        shadowElevation = if (s.isDark) 0.dp else 6.dp,
        modifier = Modifier.size(48.dp)
    ) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier.size(48.dp).testTag("global_center_create_button"),
            shape = fabShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = s.primary,
                contentColor = s.onPrimary
            )
        ) {
            Icon(LucideIcons.Plus, contentDescription = "Create", modifier = Modifier.size(AppThemeTokens.IconSize.PrimaryAdd))
        }
    }
}

@Composable
fun LifeMaxxingBottomNav(
    currentScreen: String,
    onNavigate: (String) -> Unit,
    onOpenCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Column(modifier) {
        HorizontalDivider(thickness = 1.dp, color = s.border)
        NavigationBar(containerColor = s.surface, tonalElevation = 0.dp) {
            destinations.forEachIndexed { index, item ->
                if (index == 2) CreateButton(onOpenCreate)
                val isSelected = activeDestination(currentScreen) == item
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onNavigate(item.route) },
                    modifier = Modifier.testTag("nav_${item.route}"),
                    icon = { Icon(item.icon, contentDescription = null, modifier = Modifier.size(AppThemeTokens.IconSize.BottomNav)) },
                    label = {
                        Text(
                            item.title,
                            style = typo.dockLabel.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = s.primaryInk,
                        selectedTextColor = s.primaryInk,
                        unselectedIconColor = s.muted,
                        unselectedTextColor = s.muted,
                        indicatorColor = s.primarySoft
                    )
                )
            }
        }
    }
}

@Composable
fun AppBottomBar(
    currentScreen: String,
    onNavigate: (String) -> Unit,
    onOpenCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    LifeMaxxingBottomNav(
        currentScreen = currentScreen,
        onNavigate = onNavigate,
        onOpenCreate = onOpenCreate,
        modifier = modifier
    )
}

@Composable
fun LifeMaxxingNavigationRail(
    currentScreen: String,
    onNavigate: (String) -> Unit,
    onOpenCreate: () -> Unit
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    NavigationRail(containerColor = s.surface) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            CreateButton(onOpenCreate)
            Spacer(Modifier.height(8.dp))
            destinations.forEach { item ->
                NavigationRailItem(
                    selected = activeDestination(currentScreen) == item,
                    onClick = { onNavigate(item.route) },
                    modifier = Modifier.testTag("nav_${item.route}"),
                    icon = { Icon(item.icon, contentDescription = null, modifier = Modifier.size(AppThemeTokens.IconSize.BottomNav)) },
                    label = {
                        Text(
                            item.title,
                            style = typo.dockLabel.copy(lineHeight = 20.sp),
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = s.primaryInk,
                        selectedTextColor = s.primaryInk,
                        unselectedIconColor = s.muted,
                        unselectedTextColor = s.muted,
                        indicatorColor = s.primarySoft
                    )
                )
            }
        }
    }
}


