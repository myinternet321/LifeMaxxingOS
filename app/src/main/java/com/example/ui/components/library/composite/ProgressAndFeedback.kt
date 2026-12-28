package com.example.ui.components.library.composite

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.components.ChipStyle
import com.example.ui.components.EmptyStateCard as SharedEmptyStateCard
import com.example.ui.components.SemanticChip
import com.example.ui.components.library.atomic.CaptionText
import com.example.ui.components.library.atomic.CardTitle
import com.example.ui.components.library.atomic.CircularProgressBar
import com.example.ui.components.library.atomic.CompactButton
import com.example.ui.components.library.atomic.LinearProgressBar
import com.example.ui.components.library.atomic.LoadingIndicator
import com.example.ui.components.library.atomic.Subtitle
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun ProgressSummary(
    title: String,
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    val pct = if (total > 0) ((completed * 100) / total).coerceIn(0, 100) else 0
    ProgressCard(title = title, progressPct = pct, subtitle = "$completed of $total completed", modifier = modifier)
}

@Composable
fun GoalProgress(
    title: String,
    progressPct: Int,
    deadline: String,
    modifier: Modifier = Modifier
) {
    ProgressCard(title = title, progressPct = progressPct, subtitle = "Target $deadline", modifier = modifier)
}

@Composable
fun HabitStreak(days: Int, modifier: Modifier = Modifier) {
    SemanticChip(
        text = "$days day streak",
        style = if (days > 0) ChipStyle.High else ChipStyle.Neutral,
        icon = Icons.Default.LocalFireDepartment,
        modifier = modifier
    )
}

@Composable
fun CompletionIndicator(completed: Int, total: Int, modifier: Modifier = Modifier) {
    val ratio = if (total > 0) completed.toFloat() / total else 0f
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CircularProgressBar(progress = ratio, size = 28.dp, strokeWidth = 3.dp)
        CaptionText("$completed/$total done")
    }
}

@Composable
fun MilestoneIndicator(label: String, reached: Boolean, modifier: Modifier = Modifier) {
    SemanticChip(
        text = label,
        style = if (reached) ChipStyle.Good else ChipStyle.Neutral,
        icon = Icons.Default.TrackChanges,
        modifier = modifier
    )
}

@Composable
fun DailyProgress(completed: Int, total: Int, modifier: Modifier = Modifier) {
    ProgressSummary("Daily progress", completed, total, modifier)
}

@Composable
fun WeeklyProgress(completed: Int, total: Int, modifier: Modifier = Modifier) {
    ProgressSummary("Weekly progress", completed, total, modifier)
}

@Composable
fun MonthlyProgress(completed: Int, total: Int, modifier: Modifier = Modifier) {
    ProgressSummary("Monthly progress", completed, total, modifier)
}

@Composable
fun StatisticsGrid(
    items: List<Triple<ImageVector, String, Pair<String, String>>>,
    onItemClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEachIndexed { rowIdx, pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEachIndexed { colIdx, (icon, label, valSub) ->
                    val idx = rowIdx * 2 + colIdx
                    StatCard(
                        icon = icon,
                        label = label,
                        value = valSub.first,
                        subtitle = valSub.second,
                        onClick = { onItemClick(idx) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    SharedEmptyStateCard(title, description, modifier, actionLabel, onAction)
}

@Composable
fun EmptyListView(title: String = "No items yet", description: String = "Add a new item to get started.", actionLabel: String? = null, onAction: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    EmptyStateCard(title, description, modifier, actionLabel, onAction)
}

@Composable
fun EmptySearchView(query: String, modifier: Modifier = Modifier) {
    BasicCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.SearchOff, contentDescription = null, tint = AppThemeTokens.semantic.muted, modifier = Modifier.size(20.dp))
            Column {
                CardTitle("No results")
                Subtitle("Nothing matched \"$query\".")
            }
        }
    }
}

@Composable
fun ErrorStateView(message: String, onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    BasicCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = AppThemeTokens.semantic.danger, modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f)) {
                CardTitle("Something went wrong")
                Subtitle(message)
            }
            if (onRetry != null) CompactButton("Retry", onClick = onRetry)
        }
    }
}

@Composable
fun SuccessStateView(title: String, message: String, modifier: Modifier = Modifier) {
    BasicCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AppThemeTokens.semantic.goodInk, modifier = Modifier.size(20.dp))
            Column {
                CardTitle(title)
                Subtitle(message)
            }
        }
    }
}

@Composable
fun LoadingStateView(message: String = "Loading...", modifier: Modifier = Modifier) {
    BasicCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LoadingIndicator(size = 20.dp)
            Subtitle(message)
        }
    }
}

@Composable
fun OfflineStateView(onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    BasicCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.CloudOff, contentDescription = null, tint = AppThemeTokens.semantic.muted, modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f)) {
                CardTitle("Offline")
                Subtitle("Changes stay saved locally.")
            }
            if (onRetry != null) CompactButton("Retry", onClick = onRetry)
        }
    }
}

@Composable
fun NoResultsView(description: String = "Try a different search or filter.", modifier: Modifier = Modifier) {
    EmptyStateCard("No items found", description, modifier)
}

@Preview(showBackground = true)
@Composable
private fun ProgressAndFeedbackPreview() {
    LifeMaxxingTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DailyProgress(3, 5)
            HabitStreak(7)
            SuccessStateView("Saved", "Dataset exported successfully.")
        }
    }
}
