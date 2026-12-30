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
import com.example.ui.theme.PlusJakartaSansFontFamily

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = AppThemeTokens.Spacing.Gutter)) {
                    Text(
                        text = "CORE MODULES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = s.muted,
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier.semantics { heading() }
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
            }

            item {
                Column(modifier = Modifier.padding(horizontal = AppThemeTokens.Spacing.Gutter)) {
                    Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceXS))
                    Text(
                        text = "LIFE AREAS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = s.muted,
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceSM))

                    val activeAreas = areas.filter { it.active }
                    val areaChunks = activeAreas.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        areaChunks.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceXS))
                    Text(
                        text = "CONFIGURATIONS & SETTINGS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = s.muted,
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier
                            .padding(horizontal = AppThemeTokens.Spacing.Gutter)
                            .semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceXS))

                    val configItems = listOf(
                        Triple("Settings", "Theme, volume, vibration", com.example.ui.components.LucideIcons.Settings) to "settings",
                        Triple("Data", "Datasets, import, export", com.example.ui.components.LucideIcons.Database) to "data",
                        Triple("Areas", "Life pillars and categories", com.example.ui.components.LucideIcons.Layers) to "areas",
                        Triple("Manual", "App guide and help", com.example.ui.components.LucideIcons.BookOpen) to "guide"
                    )

                    configItems.forEachIndexed { index, (item, route) ->
                        val (title, desc, icon) = item
                        SettingsNavigationRow(
                            title = title,
                            subtitle = desc,
                            leadingIcon = icon,
                            leadingTint = s.primary,
                            minHeight = 64.dp,
                            horizontalPadding = AppThemeTokens.Spacing.Gutter,
                            onClick = { onNavigate(route) }
                        )
                        if (index < configItems.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(
                                    start = 54.dp,
                                    end = AppThemeTokens.Spacing.Gutter
                                ),
                                thickness = 1.dp,
                                color = s.border
                            )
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
            .heightIn(min = 52.dp),
        shape = AppThemeTokens.Shape.Control,
        color = s.surface,
        border = BorderStroke(1.dp, s.borderStrong),
        shadowElevation = if (s.isDark) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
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
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = s.ink
                ),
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
