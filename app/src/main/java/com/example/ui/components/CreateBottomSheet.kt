package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppThemeTokens
import com.example.ui.theme.AppThemeTypography

private data class CreateChoice(
    val label: String,
    val icon: ImageVector,
    val tag: String,
    val iconBg: Color,
    val iconFg: Color,
    val open: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val choices = listOf(
        CreateChoice("Task", Icons.Default.CheckCircle, "create_task_option", s.planSoft, s.planInk, onCreateTask),
        CreateChoice("Habit", Icons.Default.FitnessCenter, "create_habit_option", s.learnSoft, s.learnInk, onCreateHabit),
        CreateChoice("Goal", Icons.Default.TrackChanges, "create_goal_option", s.aspireSoft, s.aspireInk, onCreateGoal),
        CreateChoice("Reminder", Icons.Default.Notifications, "create_reminder_option", s.reflectSoft, s.reflectInk, onCreateReminder),
        CreateChoice("Time block", Icons.Default.Event, "create_event_option", s.planSoft, s.planInk, onCreateEvent),
        CreateChoice("Journal note", Icons.Default.EditNote, "create_journal_option", s.learnSoft, s.learnInk, onCreateJournal)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = s.surface,
        shape = AppThemeTokens.Shape.BottomSheet,
        dragHandle = { AppControlSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Create",
                        style = typo.headlineMedium,
                        color = s.ink,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = if (contextualDate.isBlank()) "Today" else com.example.data.local.DateUtils.formatDate(contextualDate),
                        style = typo.supportingText,
                        color = s.muted
                    )
                }
                AppCircularIconButton(
                    icon = Icons.Default.Close,
                    contentDescription = "Close",
                    onClick = onDismiss,
                    style = CircularButtonStyle.Neutral,
                    shape = IconButtonShape.RoundedSquare,
                    size = 40.dp,
                    modifier = Modifier.testTag("close_create_button")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                choices.chunked(3).forEach { rowChoices ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowChoices.forEach { choice ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(AppThemeTokens.Shape.HeaderAction)
                                    .clickable(role = Role.Button) {
                                        onDismiss()
                                        choice.open()
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag(choice.tag),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(AppThemeTokens.Shape.HeaderAction)
                                        .background(choice.iconBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = choice.icon,
                                        contentDescription = null,
                                        tint = choice.iconFg,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Text(
                                    text = choice.label,
                                    style = typo.supportingText.copy(fontWeight = FontWeight.Medium),
                                    color = s.ink,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        repeat(3 - rowChoices.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

