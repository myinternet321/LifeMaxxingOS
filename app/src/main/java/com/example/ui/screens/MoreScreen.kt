package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Area
import com.example.ui.components.AppTopBar
import com.example.ui.components.AreaIcon
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LocalExtendedColors

@Composable
fun MoreScreen(
    areas: List<Area>,
    onNavigate: (String) -> Unit,
    onOpenArea: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "More",
            subtitle = "Features & settings",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = AppThemeTokens.Spacing.Gutter,
                top = AppThemeTokens.Spacing.SpaceSM,
                end = AppThemeTokens.Spacing.Gutter,
                bottom = AppThemeTokens.Spacing.Gutter
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "CORE MODULES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = extended.muted,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MoreFeatureCard(
                            title = "Tasks",
                            desc = "Action items",
                            icon = Icons.Default.CheckCircle,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("tasks") }

                        MoreFeatureCard(
                            title = "Habits",
                            desc = "Daily habits",
                            icon = Icons.Default.FitnessCenter,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("habits") }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MoreFeatureCard(
                            title = "Calendar",
                            desc = "Time tracking",
                            icon = Icons.Default.CalendarToday,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("calendar") }

                        MoreFeatureCard(
                            title = "Goals",
                            desc = "Milestones",
                            icon = Icons.Default.TrackChanges,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("goals") }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MoreFeatureCard(
                            title = "Schedule",
                            desc = "Time blocks",
                            icon = Icons.Default.Event,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("schedule") }

                        MoreFeatureCard(
                            title = "Analytics",
                            desc = "Stats and progress",
                            icon = Icons.Default.Analytics,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("analytics") }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MoreFeatureCard(
                            title = "Life Coach",
                            desc = "Balance & guidance",
                            icon = Icons.Default.AutoAwesome,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("coach") }

                        MoreFeatureCard(
                            title = "Journal",
                            desc = "Notes",
                            icon = Icons.Default.EditNote,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("journal") }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MoreFeatureCard(
                            title = "Tags",
                            desc = "Tags and items",
                            icon = Icons.Default.Tag,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("hashtags") }

                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceXS))
                Text(
                    text = "LIFE AREAS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = extended.muted,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))

                val activeAreas = areas.filter { it.active }
                val areaChunks = activeAreas.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceSM)) {
                    areaChunks.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceSM)
                        ) {
                            pair.forEach { area ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(AppThemeTokens.Shape.Control)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .border(0.5.dp, extended.line, AppThemeTokens.Shape.Control)
                                        .minimumInteractiveComponentSize().clickable { onOpenArea(area.id) }
                                        .padding(
                                            horizontal = AppThemeTokens.Spacing.SpaceMD,
                                            vertical = AppThemeTokens.Spacing.SpaceMD
                                        ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AreaIcon(
                                        iconName = area.icon,
                                        modifier = Modifier.size(AppThemeTokens.Control.Icon),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = area.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceXS))
                Text(
                    text = "CONFIGURATIONS & SETTINGS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = extended.muted,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))
                Column(verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceSM)) {
                    ConfigRow(
                        title = "Settings",
                        desc = "Theme, volume, vibration",
                        icon = Icons.Default.Settings
                    ) { onNavigate("settings") }

                    ConfigRow(
                        title = "Data",
                        desc = "Datasets, import, export",
                        icon = Icons.Default.Storage
                    ) { onNavigate("data") }

                    ConfigRow(
                        title = "Areas",
                        desc = "Life pillars and categories",
                        icon = Icons.Default.Palette
                    ) { onNavigate("areas") }

                    ConfigRow(
                        title = "Manual",
                        desc = "App guide and help",
                        icon = Icons.Default.MenuBook
                    ) { onNavigate("guide") }
                }
            }
        }
    }
}

@Composable
private fun MoreFeatureCard(
    title: String,
    desc: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    com.example.ui.components.ToolTile(
        icon = icon,
        title = title,
        subtitle = desc,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun ConfigRow(
    title: String,
    desc: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    com.example.ui.components.ToolTile(
        icon = icon,
        title = title,
        subtitle = desc,
        onClick = onClick
    )
}
