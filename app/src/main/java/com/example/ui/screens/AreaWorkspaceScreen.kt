package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DateUtils
import com.example.data.model.Area
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.Task
import com.example.ui.components.AppTopBar
import com.example.ui.components.AreaIcon
import com.example.ui.theme.LocalExtendedColors

@Composable
fun AreaWorkspaceScreen(
    areaId: String,
    areas: List<Area>,
    tasks: List<Task>,
    habits: List<Habit>,
    habitLogs: List<HabitLog>,
    goals: List<Goal>,
    areaScore: Int,
    onBack: () -> Unit,
    onNewTaskInArea: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleHabitToday: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalExtendedColors.current
    val area = areas.find { it.id == areaId } ?: Area(areaId, areaId, "spark", 1, true)
    val areaTasks = tasks.filter { it.cat == areaId }
    val areaHabits = habits.filter { it.cat == areaId }
    val areaGoals = goals.filter { it.cat == areaId }
    val today = DateUtils.today()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "${area.name} Workspace",
            onBack = onBack,
            actions = {
                com.example.ui.components.AppCircularIconButton(
                    icon = com.example.ui.components.AppIcons.Add,
                    contentDescription = "Add Task",
                    onClick = { onNewTaskInArea(area.id) },
                    style = com.example.ui.components.CircularButtonStyle.Tinted,
                    modifier = Modifier.testTag("add_task_in_area_button")
                )
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))

                // 3 Stat Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AreaStatCard(label = "Area score", value = "$areaScore%", modifier = Modifier.weight(1f))
                    AreaStatCard(label = "Goals", value = areaGoals.size.toString(), modifier = Modifier.weight(1f))
                    AreaStatCard(label = "Habits", value = areaHabits.size.toString(), modifier = Modifier.weight(1f))
                }
            }

        // Goals section
        item {
            Text(
                text = "GOALS IN ${area.name.uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = extended.muted,
                    letterSpacing = 1.sp
                )
            )
        }

        if (areaGoals.isEmpty()) {
            item {
                Text(
                    text = "No goals in this area yet.",
                    style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                )
            }
        } else {
            items(areaGoals, key = { it.id }) { g ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = g.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "${g.progress}%",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { g.progress / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // Habits section
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "HABITS IN ${area.name.uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = extended.muted,
                    letterSpacing = 1.sp
                )
            )
        }

        if (areaHabits.isEmpty()) {
            item {
                Text(
                    text = "No habits in this area yet.",
                    style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                )
            }
        } else {
            items(areaHabits, key = { it.id }) { h ->
                val isDoneToday = habitLogs.any { it.habitId == h.id && it.date == today }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = h.name,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "Target: ${h.target} ${h.unit}",
                                style = MaterialTheme.typography.bodySmall.copy(color = extended.muted, fontSize = 11.sp)
                            )
                        }

                        Button(
                            onClick = { onToggleHabitToday(h.id) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDoneToday) extended.good.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.primary,
                                contentColor = if (isDoneToday) extended.good
                                else MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(
                                text = if (isDoneToday) "Completed" else "Check in",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Tasks section
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "TASKS IN ${area.name.uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = extended.muted,
                    letterSpacing = 1.sp
                )
            )
        }

        if (areaTasks.isEmpty()) {
            item {
                Text(
                    text = "No tasks in this area yet.",
                    style = MaterialTheme.typography.bodySmall.copy(color = extended.muted)
                )
            }
        } else {
            items(areaTasks, key = { it.id }) { t ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            if (t.date.isNotBlank()) {
                                Text(
                                    text = DateUtils.formatDate(t.date),
                                    style = MaterialTheme.typography.bodySmall.copy(color = extended.muted, fontSize = 11.sp)
                                )
                            }
                        }

                        Button(
                            onClick = { onToggleTask(t.id) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (t.done) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.primary,
                                contentColor = if (t.done) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(
                                text = if (t.done) "Undo" else "Done",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}
}


@Composable
private fun AreaStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    val extended = LocalExtendedColors.current

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(color = extended.muted, fontSize = 11.sp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}
