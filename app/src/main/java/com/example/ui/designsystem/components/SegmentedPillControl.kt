package com.example.ui.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

data class SegmentedTabItem(
    val title: String,
    val count: Int? = null
)

/**
 * SegmentedPillControl
 * - Container (SurfaceContainerLow, rounded 12.dp, 4.dp inner padding).
 * - Smooth animatable tab buttons (Primary background when selected, OnPrimary text, embedded numeric count badge).
 */
@Composable
fun SegmentedPillControl(
    tabs: List<SegmentedTabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val containerShape = AppThemeTokens.Shape.Medium // 12.dp
    val pillShape = AppThemeTokens.Shape.Small       // 8.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(4.dp)
            .testTag("segmented_pill_control")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                        .height(40.dp)
                        .minimumInteractiveComponentSize()
                        .clip(pillShape)
                        .background(tabBgColor)
                        .clickable(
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
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tabTextColor
                        )

                        if (tab.count != null && tab.count > 0) {
                            Spacer(modifier = Modifier.width(6.dp))

                            val badgeBg = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            }

                            val badgeTextColor = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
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
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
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
