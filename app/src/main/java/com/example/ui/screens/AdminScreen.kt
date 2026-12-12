package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.example.model.CommunityPost
import com.example.model.CustomCourseLesson
import com.example.model.ModerationReport
import com.example.model.PlanTier
import com.example.model.SubjectCategory
import com.example.model.UserProfile
import com.example.ui.components.GoldBadge
import com.example.ui.theme.MonoFontFamily

@Composable
fun AdminScreen(
    isAdmin: Boolean,
    students: List<UserProfile>,
    reports: List<ModerationReport>,
    courses: List<CustomCourseLesson>,
    posts: List<CommunityPost>,
    onPublishCourse: (String, String, String, String, String, String, String) -> Unit,
    onToggleCoursePublished: (String, Boolean) -> Unit,
    onTogglePostFlagged: (String, Boolean) -> Unit,
    onResolveReport: (String, String) -> Unit,
    onUpdateStudentPlan: (String, PlanTier) -> Unit
) {
    if (!isAdmin) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Administrator Access Required", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "This dashboard is restricted to verified administrators in the /admins registry.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    var adminTab by remember { mutableStateOf("Overview") }
    val tabs = remember { listOf("Overview", "Publish Lesson", "Reports", "Community", "Students") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Administrator Console", style = MaterialTheme.typography.headlineMedium)
                    Text("Manage content, students, AI usage & moderation", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                GoldBadge(text = "RBAC Verified")
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs) { tab ->
                    FilterChip(selected = adminTab == tab, onClick = { adminTab = tab }, label = { Text(tab) })
                }
            }
        }

        when (adminTab) {
            "Overview" -> {
                item {
                    val totalAiCalls = students.sumOf { it.aiCallsToday }
                    val proCount = students.count { it.planTier == PlanTier.PRO_PREVIEW.name }
                    val openReports = reports.count { it.status == "OPEN" }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            StatTile("Students", students.size.toString(), Modifier.weight(1f))
                            StatTile("AI Calls Today", totalAiCalls.toString(), Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            StatTile("Custom Lessons", courses.size.toString(), Modifier.weight(1f))
                            StatTile("Open Reports", openReports.toString(), Modifier.weight(1f))
                        }
                        StatTile("Premium Preview Accounts", "$proCount / ${students.size}", Modifier.fillMaxWidth())
                    }
                }
            }

            "Publish Lesson" -> {
                item {
                    var subject by remember { mutableStateOf(SubjectCategory.FINANCIAL_ACCOUNTING.title) }
                    var topic by remember { mutableStateOf("") }
                    var title by remember { mutableStateOf("") }
                    var summary by remember { mutableStateOf("") }
                    var content by remember { mutableStateOf("") }
                    var example by remember { mutableStateOf("") }
                    var level by remember { mutableStateOf("ICAN / 300L") }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Publish New Curriculum Lesson", style = MaterialTheme.typography.titleMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(SubjectCategory.entries.map { it.title }) { sub ->
                                    FilterChip(selected = subject == sub, onClick = { subject = sub }, label = { Text(sub) })
                                }
                            }
                            OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Lesson Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = level, onValueChange = { level = it }, label = { Text("Target Level") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Lesson Body") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = example, onValueChange = { example = it }, label = { Text("Worked Example") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                            Button(
                                onClick = {
                                    onPublishCourse(subject, topic, title, summary, content, example, level)
                                    topic = ""; title = ""; summary = ""; content = ""; example = ""
                                },
                                enabled = topic.isNotBlank() && title.isNotBlank() && summary.isNotBlank() && content.isNotBlank(),
                                modifier = Modifier.fillMaxWidth().testTag("admin_publish_course_button")
                            ) {
                                Text("Publish Lesson", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                items(courses, key = { it.id }) { c ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.title, style = MaterialTheme.typography.titleSmall)
                                Text("${c.subject} • ${c.level}", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(checked = c.published, onCheckedChange = { onToggleCoursePublished(c.id, it) })
                        }
                    }
                }
            }

            "Reports" -> {
                if (reports.isEmpty()) {
                    item { Text("No moderation reports submitted.", style = MaterialTheme.typography.bodySmall) }
                } else {
                    items(reports, key = { it.id }) { rep ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${rep.targetType.uppercase()} (${rep.targetId.take(8)})", style = MaterialTheme.typography.titleSmall)
                                    GoldBadge(text = rep.status)
                                }
                                Text(rep.reason, style = MaterialTheme.typography.bodySmall)
                                if (rep.status == "OPEN") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { onResolveReport(rep.id, "RESOLVED") }) { Text("Resolve") }
                                        OutlinedButton(onClick = { onResolveReport(rep.id, "DISMISSED") }) { Text("Dismiss") }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "Community" -> {
                items(posts, key = { it.id }) { post ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(post.title, style = MaterialTheme.typography.titleSmall)
                                Text("${post.authorName} • Flagged: ${post.flagged}", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(checked = post.flagged, onCheckedChange = { onTogglePostFlagged(post.id, it) })
                        }
                    }
                }
            }

            "Students" -> {
                items(students, key = { it.id }) { stu ->
                    val isPro = stu.planTier == PlanTier.PRO_PREVIEW.name
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stu.displayName, style = MaterialTheme.typography.titleSmall)
                                Text("${stu.institution} • AI today: ${stu.aiCallsToday}", style = MaterialTheme.typography.bodySmall)
                            }
                            FilterChip(
                                selected = isPro,
                                onClick = {
                                    onUpdateStudentPlan(stu.userId, if (isPro) PlanTier.FREE else PlanTier.PRO_PREVIEW)
                                },
                                label = { Text(if (isPro) "PRO" else "FREE") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontFamily = MonoFontFamily))
        }
    }
}
