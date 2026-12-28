package com.example.ui.components.library.atomic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer as FoundationSpacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider as M3VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun Divider(modifier: Modifier = Modifier, thickness: Dp = 1.dp) {
    HorizontalDivider(modifier = modifier, thickness = thickness, color = AppThemeTokens.semantic.border)
}

@Composable
fun VerticalDivider(modifier: Modifier = Modifier, thickness: Dp = 1.dp) {
    M3VerticalDivider(modifier = modifier, thickness = thickness, color = AppThemeTokens.semantic.border)
}

@Composable
fun Spacer(size: Dp = AppThemeTokens.Spacing.SpaceMD) {
    FoundationSpacer(Modifier.size(size))
}

@Composable
fun Avatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = AppThemeTokens.Control.Avatar
) {
    val s = AppThemeTokens.semantic
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(s.primarySoft)
            .border(1.dp, s.border, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials.take(2).uppercase(),
            fontSize = (size.value * 0.34f).sp,
            fontWeight = FontWeight.Bold,
            color = s.primaryInk
        )
    }
}

@Composable
fun AvatarGroup(
    initialsList: List<String>,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        initialsList.take(4).forEachIndexed { index, initials ->
            Avatar(
                initials = initials,
                size = size,
                modifier = Modifier.offset(x = (-8 * index).dp)
            )
        }
    }
}

@Composable
fun Tooltip(
    text: String,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Box(
        modifier = modifier
            .clip(AppShapes.Pill)
            .background(s.ink)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text, style = typo.chip, color = s.surface)
    }
}

@Composable
fun Skeleton(
    modifier: Modifier = Modifier,
    height: Dp = 16.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(AppShapes.Pill)
            .background(AppThemeTokens.semantic.surface2)
    )
}

@Composable
fun HandleBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(36.dp)
            .height(4.dp)
            .clip(CircleShape)
            .background(AppThemeTokens.semantic.borderStrong)
    )
}

@Preview(showBackground = true)
@Composable
private fun VisualElementsPreview() {
    LifeMaxxingTheme {
        Column(Modifier.background(AppThemeTokens.semantic.bg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            HandleBar()
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar("LM")
                AvatarGroup(listOf("AI", "HP", "MC"))
                Tooltip("Keyboard shortcut")
            }
            Divider()
            Skeleton(height = 20.dp)
        }
    }
}
