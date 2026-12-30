package com.example.ui.components.library.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import com.example.ui.components.keyboardAwareFooterInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.components.library.atomic.BodyText
import com.example.ui.components.library.atomic.Divider
import com.example.ui.components.library.composite.BasicCard
import com.example.ui.components.library.composite.SectionHeader
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun ScreenContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().background(AppThemeTokens.semantic.bg),
        content = content
    )
}

@Composable
fun ScrollableContainer(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalSpacing: Dp = AppThemeTokens.Spacing.SpaceMD,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        content = content
    )
}

@Composable
fun ContentContainer(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(padding),
        verticalArrangement = Arrangement.spacedBy(AppThemeTokens.Spacing.SpaceMD),
        content = content
    )
}

@Composable
fun CardContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    BasicCard(modifier = modifier, content = content)
}

@Composable
fun SectionContainer(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(title)
        content()
    }
}

@Composable
fun HorizontalLayout(
    modifier: Modifier = Modifier,
    spacing: Dp = AppThemeTokens.Spacing.SpaceSM,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = verticalAlignment,
        content = content
    )
}

@Composable
fun VerticalLayout(
    modifier: Modifier = Modifier,
    spacing: Dp = AppThemeTokens.Spacing.SpaceMD,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content
    )
}

@Composable
fun <T> TwoColumnGrid(
    items: List<T>,
    modifier: Modifier = Modifier,
    spacing: Dp = 10.dp,
    itemContent: @Composable (T, Modifier) -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing)) {
        items.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                pair.forEach { item -> itemContent(item, Modifier.weight(1f)) }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun <T> ResponsiveGrid(
    items: List<T>,
    minItemWidth: Dp = 152.dp,
    maxColumns: Int = 4,
    spacing: Dp = 10.dp,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T, Modifier) -> Unit
) {
    if (items.isEmpty()) return
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val scaledMin = minItemWidth * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val cols = ((maxWidth + spacing) / (scaledMin + spacing)).toInt().coerceIn(1, minOf(items.size, maxColumns))
        Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
            items.chunked(cols).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    row.forEach { item -> itemContent(item, Modifier.weight(1f)) }
                    repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
fun ListContainer(
    modifier: Modifier = Modifier,
    spacing: Dp = AppThemeTokens.Spacing.SpaceMD,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing), content = content)
}

@Composable
fun StickyBottomContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val s = AppThemeTokens.semantic
    Column(modifier = modifier.fillMaxWidth().background(s.surface)) {
        Divider()
        Box(
            Modifier
                .fillMaxWidth()
                .keyboardAwareFooterInsets()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LayoutComponentsPreview() {
    LifeMaxxingTheme {
        ScreenContainer {
            ContentContainer {
                SectionContainer("Two-column grid") {
                    TwoColumnGrid(listOf("One", "Two", "Three")) { label, mod ->
                        CardContainer(mod) { BodyText(label) }
                    }
                }
            }
        }
    }
}
