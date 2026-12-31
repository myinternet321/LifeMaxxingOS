package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Area
import com.example.ui.components.AppTopBar
import com.example.ui.components.AreaIcon
import com.example.ui.components.library.composite.SettingsNavigationRow
import com.example.ui.theme.AppThemeTokens

@Composable
fun MoreScreen(
    areas: List<Area>,
    onNavigate: (String) -> Unit,
    onOpenArea: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(s.bg)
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
                top = AppThemeTokens.Spacing.SpaceSM,
                bottom = AppThemeTokens.Grid.DockClearance
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = AppThemeTokens.Spacing.Gutter)) {
                    Text(
                        text = "CORE MODULES",
                        style = com.example.ui.theme.AppThemeTypography.typography.sectionLabel,
                        color = s.muted,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MoreFeatureCard(
                                title = "Habits",
                                desc = "Daily habits",
                                icon = Icons.Default.FitnessCenter,
                                iconBg = s.learnSoft,
                                iconTint = s.learnInk,
                                modifier = Modifier.weight(1f)
                            ) { onNavigate("habits") }

                            MoreFeatureCard(
                                title = "Goals",
                                desc = "Milestones",
                                icon = Icons.Default.TrackChanges,
                                iconBg = s.aspireSoft,
                                iconTint = s.aspireInk,
                                modifier = Modifier.weight(1f)
                            ) { onNavigate("goals") }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MoreFeatureCard(
                                title = "Schedule",
                                desc = "Time blocks",
                                icon = Icons.Default.Event,
                                iconBg = s.planSoft,
                                iconTint = s.planInk,
                                modifier = Modifier.weight(1f)
                            ) { onNavigate("schedule") }

                            MoreFeatureCard(
                                title = "Analytics",
                                desc = "Stats and progress",
                                icon = Icons.Default.Analytics,
                                iconBg = s.planSoft,
                                iconTint = s.planInk,
                                modifier = Modifier.weight(1f)
                            ) { onNavigate("analytics") }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MoreFeatureCard(
                                title = "Life Coach",
                                desc = "Balance & guidance",
                                icon = Icons.Default.AutoAwesome,
                                iconBg = s.reflectSoft,
                                iconTint = s.reflectInk,
                                modifier = Modifier.weight(1f)
                            ) { onNavigate("coach") }

                            MoreFeatureCard(
                                title = "Journal",
                                desc = "Notes",
                                icon = Icons.Default.EditNote,
                                iconBg = s.learnSoft,
                                iconTint = s.learnInk,
                                modifier = Modifier.weight(1f)
                            ) { onNavigate("journal") }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MoreFeatureCard(
                                title = "Tags",
                                desc = "Tags and items",
                                icon = Icons.Default.Tag,
                                iconBg = s.aspireSoft,
                                iconTint = s.aspireInk,
                                modifier = Modifier.weight(1f)
                            ) { onNavigate("hashtags") }

                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                val activeAreas = areas.filter { it.active }
                val displayedAreas = activeAreas.take(6)
                val hasMoreAreas = activeAreas.size > 6

                Column(modifier = Modifier.padding(horizontal = AppThemeTokens.Spacing.Gutter)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIFE AREAS",
                            style = com.example.ui.theme.AppThemeTypography.typography.sectionLabel,
                            color = s.muted,
                            modifier = Modifier.semantics { heading() }
                        )
                        if (hasMoreAreas) {
                            com.example.ui.components.CompactInteractiveTarget(
                                onClick = { onNavigate("areas") }
                            ) {
                                Text(
                                    text = "View all",
                                    style = com.example.ui.theme.AppThemeTypography.typography.buttonLabel.copy(fontSize = 13.sp),
                                    color = s.primaryInk,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    val areaChunks = displayedAreas.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        areaChunks.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { area ->
                                    MoreLifeAreaCard(
                                        area = area,
                                        onClick = { onOpenArea(area.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppThemeTokens.Spacing.Gutter)
                ) {
                    Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceXS))
                    Text(
                        text = "CONFIGURATIONS & SETTINGS",
                        style = com.example.ui.theme.AppThemeTypography.typography.sectionLabel,
                        color = s.muted,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))

                    val configItems = listOf(
                        Triple("Settings", "Theme, volume, vibration", com.example.ui.components.LucideIcons.Settings) to "settings",
                        Triple("Data", "Datasets, import, export", com.example.ui.components.LucideIcons.Database) to "data",
                        Triple("Areas", "Life pillars and categories", com.example.ui.components.LucideIcons.Layers) to "areas",
                        Triple("Manual", "App guide and help", com.example.ui.components.LucideIcons.BookOpen) to "guide"
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppThemeTokens.Shape.CardGroup,
                        color = s.surface,
                        border = BorderStroke(1.dp, s.border),
                        shadowElevation = 0.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            configItems.forEachIndexed { index, (item, route) ->
                                val (title, desc, icon) = item
                                SettingsNavigationRow(
                                    title = title,
                                    subtitle = desc,
                                    leadingIcon = icon,
                                    leadingTint = s.primaryInk,
                                    minHeight = 58.dp,
                                    horizontalPadding = 14.dp,
                                    onClick = { onNavigate(route) }
                                )
                                if (index < configItems.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        thickness = 1.dp,
                                        color = s.divider
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreLifeAreaCard(
    area: Area,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp),
        shape = AppThemeTokens.Shape.HeaderAction,
        color = s.surface,
        border = BorderStroke(1.dp, s.border),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(AppThemeTokens.Shape.TileIcon)
                    .background(s.primarySoft),
                contentAlignment = Alignment.Center
            ) {
                AreaIcon(
                    iconName = area.icon,
                    modifier = Modifier.size(18.dp),
                    tint = s.primary
                )
            }
            Text(
                text = area.name,
                style = com.example.ui.theme.AppThemeTypography.typography.cardTitle,
                color = s.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MoreFeatureCard(
    title: String,
    desc: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    iconBg: androidx.compose.ui.graphics.Color? = null,
    iconTint: androidx.compose.ui.graphics.Color? = null,
    onClick: () -> Unit
) {
    com.example.ui.components.ToolTile(
        icon = icon,
        title = title,
        subtitle = desc,
        onClick = onClick,
        modifier = modifier,
        iconBg = iconBg,
        iconTint = iconTint
    )
}
