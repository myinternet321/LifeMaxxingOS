package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography

private data class CreateChoice(val label: String, val icon: ImageVector, val tag: String, val open: () -> Unit)

@Composable
fun CreateBottomSheet(
    contextualDate: String,
    onDismiss: () -> Unit,
    onCreateTask: () -> Unit,
    onCreateHabit: () -> Unit,
    onCreateGoal: () -> Unit,
    onCreateReminder: () -> Unit,
    onCreateEvent: () -> Unit,
    onCreateJournal: () -> Unit
) {
    val s = AppThemeTokens.semantic
    val typo = AppThemeTypography.typography
    val choices = listOf(
        CreateChoice("Task", Icons.Default.CheckCircle, "create_task_option", onCreateTask),
        CreateChoice("Habit", Icons.Default.FitnessCenter, "create_habit_option", onCreateHabit),
        CreateChoice("Goal", Icons.Default.TrackChanges, "create_goal_option", onCreateGoal),
        CreateChoice("Reminder", Icons.Default.Notifications, "create_reminder_option", onCreateReminder),
        CreateChoice("Time block", Icons.Default.Event, "create_event_option", onCreateEvent),
        CreateChoice("Journal note", Icons.Default.EditNote, "create_journal_option", onCreateJournal)
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = AppThemeTokens.Shape.Dialog,
            color = s.surface,
            border = BorderStroke(1.dp, s.border),
            shadowElevation = if (s.isDark) 0.dp else 8.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Create",
                            style = typo.sectionTitle,
                            color = s.ink,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = if (contextualDate.isBlank()) "Today" else com.example.data.local.DateUtils.formatDate(contextualDate),
                            style = typo.description,
                            color = s.muted
                        )
                    }
                    AppCircularIconButton(
                        icon = Icons.Default.Close,
                        contentDescription = "Close",
                        onClick = onDismiss,
                        style = CircularButtonStyle.Neutral,
                        modifier = Modifier.testTag("close_create_button")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    choices.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { choice ->
                                ToolTile(
                                    icon = choice.icon,
                                    title = choice.label,
                                    onClick = {
                                        onDismiss()
                                        choice.open()
                                    },
                                    modifier = Modifier.weight(1f).testTag(choice.tag)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

