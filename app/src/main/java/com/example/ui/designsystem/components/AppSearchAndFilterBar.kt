package com.example.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

/**
 * AppSearchAndFilterBar
 * - Continuous row featuring a SearchTextField (SurfaceContainerLowest, rounded 12.dp, search icon leading, mic icon trailing).
 * - Square action buttons (48.dp x 48.dp, PrimaryFixed filled background for active filter, outline variant for secondary sort).
 */
@Composable
fun AppSearchAndFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search tasks...",
    isFilterActive: Boolean = false,
    onFilterClick: () -> Unit = {},
    onSortClick: () -> Unit = {},
    onMicClick: (() -> Unit)? = null,
    onSearchAction: () -> Unit = {}
) {
    val shape = AppThemeTokens.Shape.Medium // 12.dp corner radius

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppThemeTokens.Spacing.Gutter)
            .testTag("app_search_and_filter_bar"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Continuous search field container
        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f),
                    shape = shape
                )
                .padding(horizontal = AppThemeTokens.Spacing.SpaceMD),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Leading Search Icon
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(AppThemeTokens.Spacing.SpaceSM))

                // BasicTextField with hoisted state
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_text_input"),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchAction() }),
                    decorationBox = { innerTextField ->
                        if (query.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                        innerTextField()
                    }
                )

                // Trailing Mic Icon
                if (onMicClick != null) {
                    Spacer(modifier = Modifier.width(AppThemeTokens.Spacing.SpaceXS))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(AppThemeTokens.Shape.Small)
                            .clickable(
                                role = Role.Button,
                                onClick = onMicClick
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = "Voice Input",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(AppThemeTokens.Spacing.SpaceSM))

        // Filter Action Button (48.dp x 48.dp)
        val filterBg = if (isFilterActive) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        }
        val filterTint = if (isFilterActive) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .minimumInteractiveComponentSize()
                .clip(shape)
                .background(filterBg)
                .border(
                    width = 1.dp,
                    color = if (isFilterActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f),
                    shape = shape
                )
                .clickable(
                    role = Role.Button,
                    onClick = onFilterClick
                )
                .testTag("filter_action_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.FilterList,
                contentDescription = "Filter",
                tint = filterTint,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(AppThemeTokens.Spacing.SpaceSM))

        // Sort Action Button (48.dp x 48.dp, outline variant for secondary sort)
        Box(
            modifier = Modifier
                .size(48.dp)
                .minimumInteractiveComponentSize()
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f),
                    shape = shape
                )
                .clickable(
                    role = Role.Button,
                    onClick = onSortClick
                )
                .testTag("sort_action_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Sort,
                contentDescription = "Sort",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Preview(name = "SearchAndFilterBar - Light", showBackground = true)
@Composable
private fun AppSearchAndFilterBarLightPreview() {
    LifeMaxxingTheme(darkTheme = false) {
        AppSearchAndFilterBar(
            query = "",
            onQueryChange = {},
            isFilterActive = true,
            onMicClick = {}
        )
    }
}

@Preview(name = "SearchAndFilterBar - Dark", showBackground = true)
@Composable
private fun AppSearchAndFilterBarDarkPreview() {
    LifeMaxxingTheme(darkTheme = true) {
        AppSearchAndFilterBar(
            query = "Design tokens",
            onQueryChange = {},
            isFilterActive = false,
            onMicClick = {}
        )
    }
}
