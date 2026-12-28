package com.example.ui.components.library.specialized

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.components.ChipStyle
import com.example.ui.components.CircularButtonStyle
import com.example.ui.components.SemanticChip
import com.example.ui.components.library.atomic.CaptionText
import com.example.ui.components.library.atomic.CardTitle
import com.example.ui.components.library.atomic.CircularIconButton
import com.example.ui.components.library.atomic.EyebrowText
import com.example.ui.components.library.atomic.SectionTitle
import com.example.ui.components.library.atomic.Subtitle
import com.example.ui.components.library.atomic.TextButton
import com.example.ui.components.library.composite.BasicCard
import com.example.ui.components.library.composite.EmptyStateCard
import com.example.ui.components.library.composite.ScheduleCard
import com.example.ui.components.library.composite.SummaryCard
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography
import com.example.ui.theme.LifeMaxxingTheme

data class CalendarDayData(
    val iso: String,
    val dayNumber: Int,
    val inMonth: Boolean = true,
    val hasEvents: Boolean = false
)

data class CalendarEventData(
    val id: String,
    val title: String,
    val startTime: String,
    val endTime: String,
    val dateLabel: String,
    val category: String,
    val notes: String? = null
)

@Composable
fun CalendarDateHeader(
    monthYearTitle: String,
    onToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SectionTitle(monthYearTitle)
        TextButton(text = "Today", onClick = onToday)
    }
}

@Composable
fun CalendarDateNavigator(
    dateLabel: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPickDate: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CircularIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Previous", onPrevious, style = CircularButtonStyle.Neutral)
        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = AppThemeTokens.Control.InputHeight)
                .clip(AppShapes.Control)
                .background(s.field)
                .border(1.dp, s.border, AppShapes.Control)
                .clickable(role = Role.Button, onClick = onPickDate)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(dateLabel, style = AppThemeTypography.typography.body, color = s.ink)
        }
        CircularIconButton(Icons.AutoMirrored.Filled.ArrowForward, "Next", onNext, style = CircularButtonStyle.Neutral)
    }
}

@Composable
fun CalendarDayCell(
    day: CalendarDayData,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    Box(
        modifier = modifier
            .heightIn(min = 34.dp)
            .alpha(if (day.inMonth || selected) 1f else 0.4f)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) s.primary else s.surface2)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.dayNumber.toString(),
                style = typo.description.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold),
                color = if (selected) s.onPrimary else s.ink
            )
            if (day.hasEvents && !selected) {
                Box(Modifier.size(4.dp).clip(CircleShape).background(s.primary))
            }
        }
    }
}

@Composable
fun CalendarMonthView(
    monthYearTitle: String,
    days: List<CalendarDayData>,
    selectedIso: String,
    onSelectDate: (String) -> Unit,
    onToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typo = AppThemeTypography.typography
    val s = AppThemeTokens.semantic
    BasicCard(modifier = modifier) {
        CalendarDateHeader(monthYearTitle, onToday)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su").forEach { d ->
                Text(d, style = typo.chip, color = s.muted, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            days.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    week.forEach { cell ->
                        CalendarDayCell(cell, cell.iso == selectedIso, { onSelectDate(cell.iso) }, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarWeekView(
    monthYearTitle: String,
    weekDays: List<CalendarDayData>,
    selectedIso: String,
    onSelectDate: (String) -> Unit,
    onToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    CalendarMonthView(monthYearTitle, weekDays.take(7), selectedIso, onSelectDate, onToday, modifier)
}

@Composable
fun CalendarDayView(
    dateTitle: String,
    events: List<CalendarEventData>,
    onEventClick: (CalendarEventData) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        EyebrowText(dateTitle)
        if (events.isEmpty()) {
            EmptyStateCard("No time blocks", "No scheduled sessions for this day.")
        } else {
            events.forEach { ev -> CalendarEventItem(ev, { onEventClick(ev) }) }
        }
    }
}

@Composable
fun CalendarAgendaView(
    groupedEvents: List<Pair<String, List<CalendarEventData>>>,
    onEventClick: (CalendarEventData) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (groupedEvents.isEmpty()) {
            EmptyStateCard("No upcoming items", "Your agenda is clear.")
        } else {
            groupedEvents.forEach { (dateHeading, evs) ->
                SectionTitle(dateHeading)
                evs.forEach { ev -> CalendarEventItem(ev, { onEventClick(ev) }) }
            }
        }
    }
}

@Composable
fun CalendarEventItem(
    event: CalendarEventData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ScheduleCard(
        title = event.title,
        startTimeLabel = event.startTime,
        endTimeLabel = event.endTime,
        dateLabel = event.dateLabel,
        description = event.notes,
        tags = listOf(event.category),
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun TimelineTimeSlot(
    hourLabel: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        CaptionText(hourLabel, modifier = Modifier.width(52.dp).padding(top = 4.dp))
        Box(Modifier.weight(1f)) { content() }
    }
}

@Composable
fun TimeBlock(
    title: String,
    timeRange: String,
    category: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = AppThemeTokens.semantic
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.Control)
            .background(s.primarySoft)
            .border(1.dp, s.border, AppShapes.Control)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            CardTitle(title, maxLines = 1)
            Subtitle(category, maxLines = 1)
        }
        SemanticChip(timeRange, style = ChipStyle.Accent)
    }
}

@Composable
fun TimelineView(
    slots: List<Pair<String, CalendarEventData?>>,
    onEventClick: (CalendarEventData) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        slots.forEach { (hour, event) ->
            TimelineTimeSlot(hour) {
                if (event != null) {
                    TimeBlock(event.title, "${event.startTime} – ${event.endTime}", event.category, { onEventClick(event) })
                } else {
                    CaptionText("Open slot")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailySummary(
    dateEyebrow: String,
    tasksDone: Int,
    tasksTotal: Int,
    timeBlocksCount: Int,
    habitsDone: Int,
    habitsTotal: Int,
    modifier: Modifier = Modifier
) {
    SummaryCard(
        eyebrow = dateEyebrow,
        title = "Daily summary",
        badgeText = "$tasksDone/$tasksTotal tasks",
        modifier = modifier
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SemanticChip("$timeBlocksCount time blocks", style = ChipStyle.Neutral, icon = Icons.Default.Schedule)
            SemanticChip("$habitsDone/$habitsTotal habits", style = ChipStyle.Good, icon = Icons.Default.FitnessCenter)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarLegend(
    entries: List<Pair<String, Color>>,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        entries.forEach { (label, color) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(color))
                CaptionText(label)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CalendarComponentsPreview() {
    LifeMaxxingTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CalendarDateNavigator("2026-12-28", {}, {})
            DailySummary("Monday, Dec 28", 2, 4, 3, 3, 5)
        }
    }
}
