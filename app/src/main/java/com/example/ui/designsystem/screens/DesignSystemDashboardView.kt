package com.example.ui.designsystem.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.designsystem.components.AppTopBar
import com.example.ui.designsystem.components.AppTopBarActionButton
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

data class DashboardMetricData(
    val title: String,
    val value: String,
    val icon: ImageVector,
    val accentColor: Color
)

/**
 * Dashboard / Home View
 * Features: Progress ring, summary metric cards, domain indicators.
 */
@Composable
fun DesignSystemDashboardView(
    progressPercent: Float,
    completedTasksCount: Int,
    totalTasksCount: Int,
    metrics: List<DashboardMetricData>,
    modifier: Modifier = Modifier,
    onNotificationsClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Dashboard",
                actions = {
                    AppTopBarActionButton(
                        icon = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        onClick = onNotificationsClick
                    )
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .testTag("dashboard_lazy_column"),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = AppThemeTokens.Spacing.Gutter,
                end = AppThemeTokens.Spacing.Gutter,
                top = AppThemeTokens.Spacing.SpaceMD,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceLG)
        ) {
            // Circular Progress Ring Card
            item {
                ProgressRingCard(
                    progress = progressPercent,
                    completed = completedTasksCount,
                    total = totalTasksCount
                )
            }

            // Summary Metric Cards Grid
            item {
                Text(
                    text = "Performance",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceMD)
                ) {
                    // Row 1
                    if (metrics.size >= 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceMD)
                        ) {
                            MetricCard(
                                metric = metrics[0],
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                metric = metrics[1],
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Row 2
                    if (metrics.size >= 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceMD)
                        ) {
                            MetricCard(
                                metric = metrics[2],
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                metric = metrics[3],
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressRingCard(
    progress: Float,
    completed: Int,
    total: Int
) {
    val cardShape = AppThemeTokens.Shape.ExtraLarge
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800),
        label = "progress_anim"
    )

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = AppThemeTokens.Elevation.Level1
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f),
                shape = cardShape
            )
            .testTag("progress_ring_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppThemeTokens.Spacing.SpaceLG),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Daily Completion",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$completed of $total tasks completed",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${(animatedProgress * 100).toInt()}% on track",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Circular Progress Ring (Canvas)
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                val ringColor = MaterialTheme.colorScheme.primary

                Canvas(modifier = Modifier.size(96.dp)) {
                    val strokeWidth = 10.dp.toPx()
                    // Background track
                    drawCircle(
                        color = trackColor,
                        style = Stroke(width = strokeWidth)
                    )
                    // Animated Arc
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Text(
                    text = "${(animatedProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    metric: DashboardMetricData,
    modifier: Modifier = Modifier
) {
    val cardShape = AppThemeTokens.Shape.Large

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = AppThemeTokens.Elevation.Level1),
        modifier = modifier
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                shape = cardShape
            )
            .testTag("metric_card_${metric.title.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppThemeTokens.Spacing.SpaceMD)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(metric.accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = metric.icon,
                        contentDescription = null,
                        tint = metric.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = metric.value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = metric.title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "DesignSystemDashboardView - Light", showBackground = true)
@Composable
private fun DashboardViewLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        DesignSystemDashboardView(
            progressPercent = 0.75f,
            completedTasksCount = 6,
            totalTasksCount = 8,
            metrics = listOf(
                DashboardMetricData("Tasks Done", "6", Icons.Outlined.CheckCircle, Color(0xFF006C49)),
                DashboardMetricData("Active Streak", "12 days", Icons.Outlined.LocalFireDepartment, Color(0xFFD97706)),
                DashboardMetricData("Focus Time", "3.5h", Icons.Outlined.Schedule, Color(0xFF3525CD)),
                DashboardMetricData("Domains", "4", Icons.Outlined.Domain, Color(0xFF684000))
            )
        )
    }
}

@Preview(name = "DesignSystemDashboardView - Dark", showBackground = true)
@Composable
private fun DashboardViewDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        DesignSystemDashboardView(
            progressPercent = 0.75f,
            completedTasksCount = 6,
            totalTasksCount = 8,
            metrics = listOf(
                DashboardMetricData("Tasks Done", "6", Icons.Outlined.CheckCircle, Color(0xFF6CF8BB)),
                DashboardMetricData("Active Streak", "12 days", Icons.Outlined.LocalFireDepartment, Color(0xFFF59E0B)),
                DashboardMetricData("Focus Time", "3.5h", Icons.Outlined.Schedule, Color(0xFFC3C0FF)),
                DashboardMetricData("Domains", "4", Icons.Outlined.Domain, Color(0xFFFFDDB8))
            )
        )
    }
}
