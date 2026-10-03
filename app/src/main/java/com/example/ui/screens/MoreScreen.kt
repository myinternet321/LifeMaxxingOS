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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Icon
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
            title = "More & Configurations",
            subtitle = "Detailed features & app settings",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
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
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MoreFeatureCard(
                            title = "Tasks",
                            desc = "Action items & execution",
                            icon = Icons.Default.CheckCircle,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("tasks") }

                        MoreFeatureCard(
                            title = "Habits",
                            desc = "Routines & streaks",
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
                            desc = "Time intelligence & agenda",
                            icon = Icons.Default.CalendarToday,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("calendar") }

                        MoreFeatureCard(
                            title = "Goals",
                            desc = "Milestones & vision",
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
                            desc = "Time-block your day",
                            icon = Icons.Default.Event,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("schedule") }

                        MoreFeatureCard(
                            title = "Analytics",
                            desc = "Execution metrics",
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
                            desc = "Gaps & optimizations",
                            icon = Icons.Default.AutoAwesome,
                            modifier = Modifier.weight(1f)
                        ) { onNavigate("coach") }

                        MoreFeatureCard(
                            title = "Journal",
                            desc = "Notes & reflections",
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
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "LIFE AREAS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = extended.muted,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                val activeAreas = areas.filter { it.active }
                val areaChunks = activeAreas.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    areaChunks.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { area ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .border(0.5.dp, extended.line, RoundedCornerShape(12.dp))
                                        .minimumInteractiveComponentSize().clickable { onOpenArea(area.id) }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AreaIcon(
                                        iconName = area.icon,
                                        modifier = Modifier.size(20.dp),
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
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "CONFIGURATIONS & SETTINGS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = extended.muted,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ConfigRow(
                        title = "System Settings & Themes",
                        desc = "Light/dark mode, volume & haptics",
                        icon = Icons.Default.Settings
                    ) { onNavigate("settings") }

                    ConfigRow(
                        title = "Data & Export Management",
                        desc = "Local backup, JSON import & export",
                        icon = Icons.Default.Storage
                    ) { onNavigate("data") }

                    ConfigRow(
                        title = "Areas & Admin Workspace",
                        desc = "Manage core pillars & weights",
                        icon = Icons.Default.Palette
                    ) { onNavigate("areas") }

                    ConfigRow(
                        title = "Manual & System Reference",
                        desc = "Comprehensive reference, workflows & feature guide",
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
    val extended = LocalExtendedColors.current

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(0.5.dp, extended.line, RoundedCornerShape(14.dp))
            .minimumInteractiveComponentSize().clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    color = extended.muted
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ConfigRow(
    title: String,
    desc: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val extended = LocalExtendedColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(0.5.dp, extended.line, RoundedCornerShape(14.dp))
            .minimumInteractiveComponentSize().clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    color = extended.muted
                )
            )
        }
    }
}
