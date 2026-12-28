package com.example.ui.components.library.atomic

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier, maxLines: Int = 1) {
    Text(
        text = text,
        style = AppThemeTypography.typography.headTitle,
        color = AppThemeTokens.semantic.ink,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, maxLines: Int = 1) {
    Text(
        text = text,
        style = AppThemeTypography.typography.sectionTitle,
        color = AppThemeTokens.semantic.ink,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
fun CardTitle(text: String, modifier: Modifier = Modifier, maxLines: Int = 2) {
    Text(
        text = text,
        style = AppThemeTypography.typography.cardTitle,
        color = AppThemeTokens.semantic.ink,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun Subtitle(text: String, modifier: Modifier = Modifier, maxLines: Int = 2) {
    Text(
        text = text,
        style = AppThemeTypography.typography.description,
        color = AppThemeTokens.semantic.muted,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun BodyText(text: String, modifier: Modifier = Modifier, color: Color? = null, maxLines: Int = Int.MAX_VALUE) {
    Text(
        text = text,
        style = AppThemeTypography.typography.body.copy(fontWeight = FontWeight.Normal),
        color = color ?: AppThemeTokens.semantic.ink,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun SupportingText(text: String, modifier: Modifier = Modifier, maxLines: Int = 3) {
    Text(
        text = text,
        style = AppThemeTypography.typography.description,
        color = AppThemeTokens.semantic.muted,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun CaptionText(text: String, modifier: Modifier = Modifier, maxLines: Int = 1) {
    Text(
        text = text,
        style = AppThemeTypography.typography.chip.copy(fontWeight = FontWeight.Medium),
        color = AppThemeTokens.semantic.muted,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun LabelText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = AppThemeTypography.typography.description.copy(fontWeight = FontWeight.SemiBold),
        color = AppThemeTokens.semantic.ink2,
        modifier = modifier
    )
}

@Composable
fun EyebrowText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = AppThemeTypography.typography.eyebrow,
        color = AppThemeTokens.semantic.primaryInk,
        modifier = modifier
    )
}

@Composable
fun LinkText(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = AppThemeTypography.typography.description.copy(fontWeight = FontWeight.SemiBold),
        color = AppThemeTokens.semantic.primaryInk,
        modifier = modifier
            .clip(AppShapes.Chip)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
fun HighlightedText(text: String, modifier: Modifier = Modifier) {
    val s = AppThemeTokens.semantic
    Text(
        text = text,
        style = AppThemeTypography.typography.body,
        color = s.primaryInk,
        modifier = modifier
            .clip(AppShapes.Chip)
            .background(s.primarySoft)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
fun EmptyStateText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = AppThemeTypography.typography.description,
        color = AppThemeTokens.semantic.muted,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun TypographyPreview() {
    LifeMaxxingTheme {
        Column(Modifier.background(AppThemeTokens.semantic.bg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            EyebrowText("Overview")
            ScreenTitle("Tasks")
            SectionTitle("My tasks")
            CardTitle("Optimize vector latency")
            Subtitle("Sub-50ms p95 across production indexes.")
            BodyText("Regular body text in Plus Jakarta Sans.")
            CaptionText("Due 28 Dec · 9:00 AM")
            HighlightedText("75% complete")
            LinkText("View all", onClick = {})
        }
    }
}
