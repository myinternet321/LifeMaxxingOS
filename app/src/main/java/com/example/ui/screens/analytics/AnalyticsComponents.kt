package com.example.ui.screens.analytics

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalExtendedColors
import kotlin.math.abs
import kotlin.math.max

/**
 * Human-First Executive Life Pulse Hero Card
 */
@Composable
fun LifePulseHeroCard(
    score: Int,
    status: String,
    narrative: String,
    windowLabel: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val extended = LocalExtendedColors.current
    val scoreColor by animateColorAsState(
        targetValue = when {
            score >= 80 -> extended.good
            score >= 65 -> MaterialTheme.colorScheme.primary
            score >= 45 -> extended.warn
            else -> extended.bad
        },
        label = "scoreColor"
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, scoreColor.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(scoreColor)
                        )
                        Text(
                            text = "LIFE BALANCE SCORE ($windowLabel)".uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = extended.muted
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = status,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Circular score badge
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = scoreColor.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, scoreColor.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$score",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = scoreColor
                        )
                        Text(
                            text = "/ 100",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = extended.muted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // AI/Statistical Diagnostic Narrative
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = narrative,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * The 3 Core Life Pillars Triad
 */
@Composable
fun CorePillarsTriad(
    outputPercent: Int,
    outputCount: Int,
    outputDelta: MetricDelta,
    habitConsistencyPercent: Int,
    habitAvgStreak: Double,
    habitDelta: MetricDelta,
    balanceScore: Int,
    balanceDelta: MetricDelta,
    onOutputClick: () -> Unit,
    onHabitsClick: () -> Unit,
    onBalanceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Pillar 1: Task Execution
        PillarCard(
            title = "Tasks Done",
            primaryValue = "$outputPercent%",
            subValue = "$outputCount tasks done",
            delta = outputDelta,
            icon = Icons.Default.CheckCircle,
            color = MaterialTheme.colorScheme.primary,
            onClick = onOutputClick,
            modifier = Modifier.weight(1f)
        )

        // Pillar 2: Habits
        PillarCard(
            title = "Habits",
            primaryValue = "$habitConsistencyPercent%",
            subValue = "${String.format(java.util.Locale.US, "%.1f", habitAvgStreak)}d streak",
            delta = habitDelta,
            icon = Icons.Default.FitnessCenter,
            color = extended.good,
            onClick = onHabitsClick,
            modifier = Modifier.weight(1f)
        )

        // Pillar 3: Life Balance
        PillarCard(
            title = "Life Balance",
            primaryValue = "$balanceScore",
            subValue = "Balance score",
            delta = balanceDelta,
            icon = Icons.Default.PieChart,
            color = MaterialTheme.colorScheme.tertiary,
            onClick = onBalanceClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun PillarCard(
    title: String,
    primaryValue: String,
    subValue: String,
    delta: MetricDelta,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = delta.formattedDelta(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (delta.isPositive) extended.good else if (delta.isNeutral) extended.muted else extended.bad
                )
            }

            Text(
                text = primaryValue,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subValue,
                    fontSize = 10.sp,
                    color = extended.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Workload & Capacity Card
 */
@Composable
fun WorkloadCapacityCard(
    capacity: WorkloadCapacityMetric,
    onDrillDown: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Workload vs Capacity (Planned vs Done)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Compare planned tasks with completed items to avoid burnout",
                        fontSize = 12.sp,
                        color = extended.muted
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (capacity.workloadVariance <= 2) extended.good.copy(alpha = 0.12f) else extended.warn.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (capacity.workloadVariance <= 0) "Balanced Load" else "+${capacity.workloadVariance} Tasks Overdue",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (capacity.workloadVariance <= 0) extended.good else extended.warn
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4-Quadrant Metric Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CapacityStatBox(
                    label = "Completion",
                    value = "${capacity.completionRate.toInt()}%",
                    sub = "${capacity.completedItems}/${capacity.plannedItems} done",
                    color = MaterialTheme.colorScheme.primary,
                    onClick = { onDrillDown("completed") },
                    modifier = Modifier.weight(1f)
                )
                CapacityStatBox(
                    label = "Miss Rate",
                    value = "${capacity.missRate.toInt()}%",
                    sub = "${capacity.missedItems} missed",
                    color = if (capacity.missRate > 0) extended.bad else extended.muted,
                    onClick = { onDrillDown("missed") },
                    modifier = Modifier.weight(1f)
                )
                CapacityStatBox(
                    label = "Overdue",
                    value = "${capacity.overdueRate.toInt()}%",
                    sub = "${capacity.overdueItems} past due",
                    color = if (capacity.overdueItems > 0) extended.warn else extended.muted,
                    onClick = { onDrillDown("overdue") },
                    modifier = Modifier.weight(1f)
                )
                CapacityStatBox(
                    label = "On-Time",
                    value = "${capacity.onTimeCompletionRate.toInt()}%",
                    sub = "done on time",
                    color = extended.good,
                    onClick = { onDrillDown("completed") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Latency & Delay Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rescheduled: ${capacity.rescheduleRate.toInt()}% • Avg Delay: ${String.format(java.util.Locale.US, "%.1f", capacity.averageDelayDays)} days",
                    fontSize = 11.sp,
                    color = extended.muted
                )
                Text(
                    text = "Routine Consistency: ${capacity.recurringAdherenceRate.toInt()}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun CapacityStatBox(
    label: String,
    value: String,
    sub: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.08f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f)),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = color
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sub,
                fontSize = 9.sp,
                color = extended.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Interactive Multi-Series Execution Volume Trend Chart
 */
@Composable
fun MultiSeriesExecutionChart(
    dailyPoints: List<DailyExecutionPoint>,
    maxVolume: Int,
    selectedDate: String?,
    onSelectDate: (DailyExecutionPoint) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val scrollState = rememberScrollState()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Cross-System Execution Velocity",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Stacked volume across Tasks, Habits, Events & Reminders",
                        fontSize = 11.sp,
                        color = extended.muted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Chart Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ChartLegendItem(label = "Tasks", color = MaterialTheme.colorScheme.primary)
                ChartLegendItem(label = "Habits", color = extended.good)
                ChartLegendItem(label = "Reminders", color = extended.warn)
                ChartLegendItem(label = "Events", color = MaterialTheme.colorScheme.tertiary)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scrollable Bars Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    dailyPoints.forEach { point ->
                        val isSelected = point.date == selectedDate
                        val total = point.totalVolume
                        val barHeightFraction = if (maxVolume > 0) (total.toFloat() / maxVolume).coerceIn(0.04f, 1f) else 0.04f

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(34.dp)
                                .fillMaxHeight()
                                .clickable { onSelectDate(point) }
                        ) {
                            // Value label on top
                            Text(
                                text = if (total > 0) "$total" else "",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else extended.muted
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            // Stacked Bar
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .fillMaxHeight(barHeightFraction)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    if (point.eventsCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight((point.eventsCount.toFloat() / max(1, total)), fill = false)
                                                .background(MaterialTheme.colorScheme.tertiary)
                                        )
                                    }
                                    if (point.remindersDone > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight((point.remindersDone.toFloat() / max(1, total)), fill = false)
                                                .background(extended.warn)
                                        )
                                    }
                                    if (point.habitLogs > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight((point.habitLogs.toFloat() / max(1, total)), fill = false)
                                                .background(extended.good)
                                        )
                                    }
                                    if (point.tasksDone > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight((point.tasksDone.toFloat() / max(1, total)), fill = false)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Date / Day Label
                            Text(
                                text = point.dayOfWeek,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else extended.muted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartLegendItem(label: String, color: Color) {
    val extended = LocalExtendedColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, fontSize = 11.sp, color = extended.muted)
    }
}

/**
 * Life Area Effort Allocation & Balance Equilibrium Card
 */
@Composable
fun AreaEquilibriumCard(
    metric: AreaEquilibriumMetric,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val (statusColor, statusBg) = when (metric.status) {
        EquilibriumStatus.BALANCED -> Pair(extended.good, extended.good.copy(alpha = 0.12f))
        EquilibriumStatus.UNDER_INVESTED -> Pair(extended.bad, extended.bad.copy(alpha = 0.12f))
        EquilibriumStatus.OVER_INDEXED -> Pair(extended.warn, extended.warn.copy(alpha = 0.12f))
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = metric.area.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = metric.status.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Comparative Progress Bars: Target Priority vs Actual Effort
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tracked Effort: ${metric.actualEffortPercent.toInt()}% (Target: ${metric.targetWeightPercent.toInt()}%)",
                    fontSize = 11.sp,
                    color = extended.muted
                )
                Text(
                    text = "${if (metric.discrepancyPercent >= 0) "+" else ""}${metric.discrepancyPercent.toInt()}% difference",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { (metric.actualEffortPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Footprint Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${metric.tasksCompleted} tasks • ${metric.habitCheckins} logs • ${metric.activeGoals} goals • ${metric.scheduledHours.toInt()}h focused",
                    fontSize = 11.sp,
                    color = extended.muted
                )
            }
        }
    }
}

/**
 * Habit Consistency Matrix Row
 */
@Composable
fun HabitConsistencyRow(
    metric: HabitAnalyticsMetric,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val statusColor = when (metric.status) {
        "Thriving" -> extended.good
        "Consistent" -> MaterialTheme.colorScheme.primary
        "Declining" -> extended.warn
        else -> extended.bad
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = metric.habit.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${metric.areaName} • Target: ${metric.habit.target} ${metric.habit.unit}",
                        fontSize = 11.sp,
                        color = extended.muted
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${metric.complianceRate.toInt()}% Compliance",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extended.warn.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "🔥 ${metric.currentStreak}d",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = extended.warn,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mini Daily Check-in Dots (last 14 days)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                metric.dailyCheckins.takeLast(14).forEach { checked ->
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (checked) extended.good else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = 1.dp,
                                color = if (checked) extended.good else extended.line,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

/**
 * Goal OKR Trajectory Card with Effort vs Progress Anomaly Detection
 */
@Composable
fun GoalTrajectoryCard(
    metric: GoalTrajectoryMetric,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val statusColor = when (metric.status) {
        "Achieved" -> extended.good
        "Accelerating" -> MaterialTheme.colorScheme.primary
        "Steady Progress" -> MaterialTheme.colorScheme.tertiary
        "Neglected" -> extended.bad
        else -> extended.warn
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = metric.goal.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = metric.areaName,
                            fontSize = 11.sp,
                            color = extended.muted
                        )
                        Text(text = "•", fontSize = 11.sp, color = extended.muted)
                        // Importance Stars
                        Row {
                            repeat(metric.goal.importance) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = extended.warn,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = metric.status,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            // Anomaly Banner if detected
            metric.anomalyLabel?.let { anomaly ->
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = extended.warn.copy(alpha = 0.1f),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, extended.warn.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = extended.warn,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = anomaly,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = extended.warn
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Goal Progress (${metric.actualEffortPercent.toInt()}% of all effort)",
                    fontSize = 11.sp,
                    color = extended.muted
                )
                Text(
                    text = "${metric.progress}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            LinearProgressIndicator(
                progress = { (metric.progress / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${metric.linkedTasksDone} tasks completed • ${metric.linkedHabitLogs} habit check-ins • ${metric.weeklyHours}h/wk planned",
                fontSize = 11.sp,
                color = extended.muted
            )
        }
    }
}

/**
 * Daily Patterns & Peak Times Card
 */
@Composable
fun BehavioralPatternsCard(
    patterns: BehavioralPatternMetric,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Daily Patterns & Peak Times",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = patterns.sampleSizeSummary,
                fontSize = 11.sp,
                color = extended.muted
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extended.good.copy(alpha = 0.08f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.good.copy(alpha = 0.2f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Best Day", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = extended.muted)
                        Text(patterns.bestDayOfWeek, fontSize = 15.sp, fontWeight = FontWeight.Black, color = extended.good)
                        Text("Most tasks completed", fontSize = 9.sp, color = extended.muted)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extended.warn.copy(alpha = 0.08f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.warn.copy(alpha = 0.2f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Peak Reschedule Day", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = extended.muted)
                        Text(patterns.mostPostponedDay, fontSize = 15.sp, fontWeight = FontWeight.Black, color = extended.warn)
                        Text("Most tasks moved", fontSize = 9.sp, color = extended.muted)
                    }
                }
            }

            if (patterns.recurringHabitDeclines.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = extended.bad.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = extended.bad, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Check-in rate dropped for: ${patterns.recurringHabitDeclines.joinToString(", ")}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

/**
 * Statistical Insight Card
 */
@Composable
fun InsightCard(
    insight: AnalyticsInsight,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val (color, icon) = when (insight.severity) {
        "critical" -> Pair(extended.bad, Icons.Default.Error)
        "warning" -> Pair(extended.warn, Icons.Default.Warning)
        "success" -> Pair(extended.good, Icons.Default.CheckCircle)
        else -> Pair(MaterialTheme.colorScheme.primary, Icons.Default.Lightbulb)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = insight.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(color.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = insight.category.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = color
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = insight.observation,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = color.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Action Tip:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Text(
                        text = insight.recommendation,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
