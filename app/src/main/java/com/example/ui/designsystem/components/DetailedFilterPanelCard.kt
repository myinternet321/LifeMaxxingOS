package com.example.ui.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

data class FilterSelectorRowData(
    val id: String,
    val title: String,
    val selectedOption: String,
    val options: List<String>,
    val isExpanded: Boolean = false
)

/**
 * DetailedFilterPanelCard
 * - Card container (SurfaceContainerLowest, rounded 20.dp, subtle shadow).
 * - Expandable selector rows (SurfaceContainerLow, 12.dp corners, trailing dropdown chevron).
 */
@Composable
fun DetailedFilterPanelCard(
    filterRows: List<FilterSelectorRowData>,
    onToggleExpand: (String) -> Unit,
    onOptionSelected: (rowId: String, option: String) -> Unit,
    modifier: Modifier = Modifier,
    onResetFilters: () -> Unit = {}
) {
    val cardShape = AppThemeTokens.Shape.ExtraLarge // 20.dp
    val rowShape = AppThemeTokens.Shape.Medium       // 12.dp

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = AppThemeTokens.Elevation.Level1
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f),
                shape = cardShape
            )
            .testTag("detailed_filter_panel_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppThemeTokens.Spacing.Gutter)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter & Organize",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier
                        .clip(AppThemeTokens.Shape.ExtraSmall)
                        .clickable(
                            role = Role.Button,
                            onClick = onResetFilters
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("filter_reset_button")
                )
            }

            Spacer(modifier = Modifier.height(AppThemeTokens.Spacing.SpaceMD))

            // Expandable Rows
            Column(
                verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceSM)
            ) {
                filterRows.forEach { row ->
                    val chevronRotation by animateFloatAsState(
                        targetValue = if (row.isExpanded) 180f else 0f,
                        label = "chevron_rotation"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f),
                                shape = rowShape
                            )
                    ) {
                        // Expandable Selector Row (Trigger)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .minimumInteractiveComponentSize()
                            .clickable(
                                role = Role.Button,
                                onClick = { onToggleExpand(row.id) }
                            )
                            .padding(horizontal = AppThemeTokens.Spacing.SpaceMD),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = row.selectedOption,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.width(4.dp))

                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = "Expand options",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(chevronRotation)
                                )
                            }
                        }

                        // Expanded Options Container
                        AnimatedVisibility(
                            visible = row.isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = AppThemeTokens.Spacing.SpaceMD,
                                        end = AppThemeTokens.Spacing.SpaceMD,
                                        bottom = AppThemeTokens.Spacing.SpaceMD
                                    ),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.options.forEach { option ->
                                    val isSelected = option == row.selectedOption
                                    val chipBg = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                    }
                                    val chipTextColor = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(AppThemeTokens.Shape.Small)
                                            .background(chipBg)
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f),
                                                shape = AppThemeTokens.Shape.Small
                                            )
                                            .clickable(
                                                role = Role.RadioButton,
                                                onClick = { onOptionSelected(row.id, option) }
                                            )
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = "Selected",
                                                    tint = chipTextColor,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                            }
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = chipTextColor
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
    }
}

@Preview(name = "DetailedFilterPanelCard - Light", showBackground = true)
@Composable
private fun DetailedFilterPanelCardLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            DetailedFilterPanelCard(
                filterRows = listOf(
                    FilterSelectorRowData(
                        id = "priority",
                        title = "Priority",
                        selectedOption = "High",
                        options = listOf("All", "High", "Medium", "Low"),
                        isExpanded = true
                    ),
                    FilterSelectorRowData(
                        id = "status",
                        title = "Status",
                        selectedOption = "Pending",
                        options = listOf("All", "Pending", "Completed"),
                        isExpanded = false
                    )
                ),
                onToggleExpand = {},
                onOptionSelected = { _, _ -> }
            )
        }
    }
}

@Preview(name = "DetailedFilterPanelCard - Dark", showBackground = true)
@Composable
private fun DetailedFilterPanelCardDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            DetailedFilterPanelCard(
                filterRows = listOf(
                    FilterSelectorRowData(
                        id = "priority",
                        title = "Priority",
                        selectedOption = "High",
                        options = listOf("All", "High", "Medium", "Low"),
                        isExpanded = true
                    ),
                    FilterSelectorRowData(
                        id = "status",
                        title = "Status",
                        selectedOption = "Pending",
                        options = listOf("All", "Pending", "Completed"),
                        isExpanded = false
                    )
                ),
                onToggleExpand = {},
                onOptionSelected = { _, _ -> }
            )
        }
    }
}
