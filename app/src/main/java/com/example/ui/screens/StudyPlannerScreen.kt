package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.model.StudyPlanItem
import com.example.model.SubjectCategory
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.AiResponseCard
import com.example.ui.components.GoldBadge
import com.example.ui.theme.AntiqueGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyPlannerScreen(
    profile: UserProfile,
    studyPlans: List<StudyPlanItem>,
    studyAdviceState: UiState<String>?,
    onAddPlan: (String, String, String, String, String, Long, Boolean) -> Unit,
    onToggleCompleted: (String, Boolean) -> Unit,
    onDeletePlan: (String) -> Unit,
    onToggleDifficultTopic: (String) -> Unit,
    onGenerateRecommendations: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf(SubjectCategory.FINANCIAL_ACCOUNTING.title) }
    var selectedDay by remember { mutableStateOf("Monday") }
    var timeSlot by remember { mutableStateOf("18:00 - 19:00") }
    var targetDate by remember { mutableStateOf("2026-12-28") }
    var duration by remember { mutableStateOf("45") }
    var isExamMilestone by remember { mutableStateOf(false) }

    val days = remember { listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday") }
    val coreDifficultCandidates = remember {
        listOf(
            "Bank Reconciliation",
            "Incomplete Records",
            "Variance Analysis",
            "Process Costing",
            "Nigerian Taxation",
            "Corporate Reporting",
            "Investment Appraisal",
            "Audit Risk"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Personal Study Planner", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Set exam dates, build your weekly timetable, flag tough topics, and receive AI revision guidance.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // AI Revision Recommendations
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Smart Revision Coach", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Uses your exam scores, tough topics & exam dates",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onGenerateRecommendations,
                            enabled = studyAdviceState !is UiState.Loading,
                            modifier = Modifier.testTag("generate_study_advice_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Recommend")
                        }
                    }
                    if (studyAdviceState != null) {
                        AiResponseCard(title = "7-Day Revision Plan", state = studyAdviceState)
                    }
                }
            }
        }

        // Difficult Topics Picker
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Topics Needing Extra Focus", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (coreDifficultCandidates + profile.difficultTopics).distinct().forEach { topic ->
                            val selected = profile.difficultTopics.contains(topic)
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleDifficultTopic(topic) },
                                label = { Text(topic) }
                            )
                        }
                    }
                }
            }
        }

        // Add Study Block / Exam Date
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add Timetable Slot or Exam Date", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Event, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark as Upcoming Exam Date")
                        }
                        Switch(checked = isExamMilestone, onCheckedChange = { isExamMilestone = it })
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (isExamMilestone) "Exam Name (e.g. ICAN Financial Reporting)" else "Study Session Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SubjectCategory.entries.map { it.title }) { sub ->
                            FilterChip(selected = selectedSubject == sub, onClick = { selectedSubject = sub }, label = { Text(sub) })
                        }
                    }

                    if (!isExamMilestone) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(days) { day ->
                                FilterChip(selected = selectedDay == day, onClick = { selectedDay = day }, label = { Text(day.take(3)) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = timeSlot,
                                onValueChange = { timeSlot = it },
                                label = { Text("Time Slot") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = duration,
                                onValueChange = { duration = it },
                                label = { Text("Minutes") },
                                singleLine = true,
                                modifier = Modifier.weight(0.7f)
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = targetDate,
                            onValueChange = { targetDate = it },
                            label = { Text("Exam Date (e.g. 2026-12-28)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = {
                            onAddPlan(
                                title,
                                selectedSubject,
                                selectedDay,
                                timeSlot,
                                if (isExamMilestone) targetDate else "",
                                duration.toLongOrNull() ?: 45L,
                                isExamMilestone
                            )
                            title = ""
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_study_plan_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isExamMilestone) "Save Exam Milestone" else "Add to Weekly Timetable", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Scheduled Timetable & Exams (${studyPlans.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (studyPlans.isEmpty()) {
            item {
                Text(
                    "Your study timetable is empty. Add your weekly sessions or exam countdown dates above.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(studyPlans, key = { it.id }) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (item.examMilestone) AntiqueGold.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.completed,
                            onCheckedChange = { checked -> onToggleCompleted(item.id, checked) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        textDecoration = if (item.completed) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                )
                                if (item.examMilestone) GoldBadge(text = "Exam")
                            }
                            Text(
                                text = if (item.examMilestone) "${item.subject} • Target: ${item.targetDateLabel}"
                                else "${item.dayOfWeek} (${item.timeSlot}) • ${item.durationMinutes} min • ${item.subject}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeletePlan(item.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete plan item")
                        }
                    }
                }
            }
        }
    }
}
