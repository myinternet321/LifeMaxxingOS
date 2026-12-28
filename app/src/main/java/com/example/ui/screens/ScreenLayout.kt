package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.designsystem.components.screenColumn
import com.example.ui.theme.AppThemeTokens

internal fun Modifier.selectionState(active: Boolean, isSelected: Boolean): Modifier =
    if (active) semantics { selected = isSelected } else this

@Composable
internal fun ScreenSectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
internal fun CollectionEmptyState(
    empty: Boolean,
    emptyTitle: String,
    noMatchTitle: String,
    action: String,
    onAdd: () -> Unit
) {
    com.example.ui.components.EmptyStateCard(
        title = if (empty) emptyTitle else noMatchTitle,
        description = if (empty) "Add a new item to get started." else "Try a different search or filter.",
        actionLabel = if (empty) action else null,
        onAction = if (empty) onAdd else null
    )
}

@Composable
internal fun Modifier.screenCanvas(maxWidth: Dp = AppThemeTokens.Grid.MaxContentWidth): Modifier = this
    .fillMaxSize()
    .background(AppThemeTokens.semantic.bg)
    .screenColumn(maxWidth)

@Composable
internal fun ScreenTileGrid(
    count: Int,
    minTileWidth: Dp,
    modifier: Modifier = Modifier,
    maxColumns: Int = 4,
    tile: @Composable (Int, Modifier) -> Unit
) {
    if (count == 0) return
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val gap = AppThemeTokens.Spacing.SpaceSM
        val minimum = minTileWidth * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val columns = ((maxWidth + gap) / (minimum + gap)).toInt().coerceIn(1, minOf(count, maxColumns))
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            for (start in 0 until count step columns) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    repeat(columns) { offset ->
                        if (start + offset < count) tile(start + offset, Modifier.weight(1f))
                        else Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
