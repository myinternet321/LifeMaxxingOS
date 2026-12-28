package com.example.ui.components.library.specialized

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.components.ChipStyle
import com.example.ui.components.SemanticChip
import com.example.ui.components.ToolTile as SharedToolTile
import com.example.ui.components.library.atomic.Avatar
import com.example.ui.components.library.atomic.CaptionText
import com.example.ui.components.library.atomic.CardTitle
import com.example.ui.components.library.atomic.Divider
import com.example.ui.components.library.atomic.PrimaryButton
import com.example.ui.components.library.atomic.SectionTitle
import com.example.ui.components.library.atomic.SingleSelect
import com.example.ui.components.library.atomic.Subtitle
import com.example.ui.components.library.composite.BasicCard
import com.example.ui.components.library.composite.ModalBottomSheet
import com.example.ui.components.library.composite.SettingsListItem
import com.example.ui.components.library.composite.StatCard
import com.example.ui.components.library.composite.StatisticsGrid
import com.example.ui.components.library.layout.TwoColumnGrid
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

@Composable
fun OverviewGrid(
    metrics: List<Triple<ImageVector, String, Pair<String, String>>>,
    onMetricClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    StatisticsGrid(items = metrics, onItemClick = onMetricClick, modifier = modifier)
}

@Composable
fun MetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    StatCard(icon, label, value, subtitle, onClick, modifier)
}

@Composable
fun BarChart(
    values: List<Pair<String, Float>>,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val maxVal = (values.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
    Row(
        modifier = modifier.fillMaxWidth().height(110.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEach { (label, v) ->
            val ratio = (v / maxVal).coerceIn(0.05f, 1f)
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .fillMaxHeight(ratio * 0.78f)
                        .clip(AppShapes.Chip)
                        .background(s.primary)
                )
                Spacer(Modifier.height(4.dp))
                CaptionText(label)
            }
        }
    }
}

@Composable
fun LineChart(
    points: List<Float>,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    if (points.size < 2) return
    val maxVal = (points.maxOrNull() ?: 1f).coerceAtLeast(1f)
    val minVal = points.minOrNull() ?: 0f
    val span = (maxVal - minVal).coerceAtLeast(1f)

    Canvas(modifier = modifier.fillMaxWidth().height(100.dp)) {
        val stepX = size.width / (points.size - 1)
        val path = Path()
        points.forEachIndexed { idx, value ->
            val x = idx * stepX
            val y = size.height - ((value - minVal) / span) * (size.height * 0.85f) - (size.height * 0.08f)
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(color = s.primary, radius = 4.dp.toPx(), center = Offset(x, y))
        }
        drawPath(path = path, color = s.primary, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
fun PieChart(
    slices: List<Pair<Float, Color>>,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.first.toDouble() }.toFloat().coerceAtLeast(1f)
    Canvas(modifier = modifier.size(96.dp)) {
        var startAngle = -90f
        slices.forEach { (value, color) ->
            val sweep = (value / total) * 360f
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Butt)
            )
            startAngle += sweep
        }
    }
}

@Composable
fun AnalyticsChart(
    title: String,
    values: List<Pair<String, Float>>,
    modifier: Modifier = Modifier
) {
    BasicCard(modifier = modifier) {
        SectionTitle(title)
        BarChart(values)
    }
}

@Composable
fun TrendIndicator(deltaPct: Int, modifier: Modifier = Modifier) {
    val positive = deltaPct >= 0
    SemanticChip(
        text = "${if (positive) "+" else ""}$deltaPct%",
        style = if (positive) ChipStyle.Good else ChipStyle.Late,
        icon = if (positive) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
        modifier = modifier
    )
}

@Composable
fun ActivitySummary(title: String, completed: Int, total: Int, deltaPct: Int, modifier: Modifier = Modifier) {
    BasicCard(modifier = modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(title)
            TrendIndicator(deltaPct)
        }
        Subtitle("$completed of $total items completed")
    }
}

@Composable
fun WeeklySummary(completed: Int, total: Int, deltaPct: Int, modifier: Modifier = Modifier) {
    ActivitySummary("Weekly summary", completed, total, deltaPct, modifier)
}

@Composable
fun MonthlySummary(completed: Int, total: Int, deltaPct: Int, modifier: Modifier = Modifier) {
    ActivitySummary("Monthly summary", completed, total, deltaPct, modifier)
}

@Composable
fun CreateOptionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SharedToolTile(icon = icon, title = label, onClick = onClick, modifier = modifier)
}

@Composable
fun CreateActionSheet(
    options: List<Triple<ImageVector, String, () -> Unit>>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(title = "Create", onDismiss = onDismiss) {
        TwoColumnGrid(options) { (icon, label, action), mod ->
            CreateOptionTile(icon, label, onClick = { onDismiss(); action() }, modifier = mod)
        }
    }
}

@Composable
fun QuickAddButton(label: String = "Add", onClick: () -> Unit, modifier: Modifier = Modifier) {
    PrimaryButton(text = label, onClick = onClick, leadingIcon = Icons.Default.Add, modifier = modifier)
}

@Composable
fun EntitySelector(
    entities: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    SingleSelect(options = entities, selected = selected, optionLabel = { it }, onSelect = onSelect, modifier = modifier)
}

@Composable
fun WorkspaceTile(
    name: String,
    itemCountLabel: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SharedToolTile(icon = Icons.Default.Layers, title = name, subtitle = itemCountLabel, onClick = onClick, modifier = modifier)
}

@Composable
fun ToolTile(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SharedToolTile(icon = icon, title = title, subtitle = subtitle, onClick = onClick, modifier = modifier)
}

@Composable
fun SettingsGroup(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    BasicCard(modifier = modifier) {
        SectionTitle(title)
        content()
    }
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String? = null,
    checked: Boolean? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    SettingsListItem(title, subtitle, checked, onCheckedChange, onClick, modifier)
}

@Composable
fun ProfileHeader(
    initials: String,
    greeting: String,
    displayName: String,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Avatar(initials)
        Column(Modifier.weight(1f)) {
            CaptionText(greeting)
            Text(displayName, style = AppThemeTypography.typography.cardTitle, color = s.primaryInk)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardAndManagementPreview() {
    LifeMaxxingTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileHeader("LM", "Welcome back", "LifeMaxxing")
            AnalyticsChart("Weekly Focus", listOf("Mo" to 4f, "Tu" to 6f, "We" to 5f, "Th" to 8f, "Fr" to 7f))
            WeeklySummary(18, 22, 12)
        }
    }
}
