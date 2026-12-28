package com.example.ui.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

data class SegmentedTabItem(
    val title: String,
    val count: Int? = null
)

@Composable
fun SegmentedPillControl(
    tabs: List<SegmentedTabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val containerShape = AppThemeTokens.Shape.Medium
    val pillShape = AppThemeTokens.Shape.Small

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(AppThemeTokens.Spacing.SpaceXS)
            .testTag("segmented_pill_control")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == selectedIndex

                val tabBgColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                    label = "tab_bg"
                )

                val tabTextColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = 200),
                    label = "tab_text"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = AppThemeTokens.Control.TouchTarget)
                        .minimumInteractiveComponentSize()
                        .clip(pillShape)
                        .background(tabBgColor)
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onTabSelected(index) }
                        )
                        .testTag("segmented_tab_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = tab.title,
                            style = com.example.ui.theme.AppThemeTypography.typography.chip.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tabTextColor
                        )

                        if (tab.count != null && tab.count > 0) {
                            Spacer(modifier = Modifier.width(6.dp))

                            val badgeBg = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            }

                            val badgeTextColor = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(badgeBg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.count.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeTextColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "SegmentedPillControl - Light", showBackground = true)
@Composable
private fun SegmentedPillControlLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            SegmentedPillControl(
                tabs = listOf(
                    SegmentedTabItem("All", 12),
                    SegmentedTabItem("Active", 8),
                    SegmentedTabItem("Done", 4)
                ),
                selectedIndex = 0,
                onTabSelected = {}
            )
        }
    }
}

@Preview(name = "SegmentedPillControl - Dark", showBackground = true)
@Composable
private fun SegmentedPillControlDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            SegmentedPillControl(
                tabs = listOf(
                    SegmentedTabItem("All", 12),
                    SegmentedTabItem("Active", 8),
                    SegmentedTabItem("Done", 4)
                ),
                selectedIndex = 1,
                onTabSelected = {}
            )
        }
    }
}
