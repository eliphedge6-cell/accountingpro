package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ExamAttempt
import com.example.model.ExamQuestion
import com.example.model.SubjectCategory
import com.example.model.UiState
import com.example.ui.components.AiResponseCard
import com.example.ui.components.GoldBadge
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay

@Composable
fun ExamCentreScreen(
    questions: List<ExamQuestion>,
    isLoading: Boolean,
    errorMessage: String?,
    openGradingFeedback: Map<String, UiState<String>>,
    pastAttempts: List<ExamAttempt>,
    onGenerateAiExam: (String, String, String, String, String, Int) -> Unit,
    onLoadCurated: (String) -> Unit,
    onGradeOpenAnswer: (ExamQuestion, String) -> Unit,
    onSubmitAttempt: (String, String, String, String, String, Int, Int, Long, String) -> Unit
) {
    var examBody by remember { mutableStateOf("ICAN") }
    var level by remember { mutableStateOf("Skills / 300 Level") }
    var course by remember { mutableStateOf(SubjectCategory.FINANCIAL_ACCOUNTING.title) }
    var topic by remember { mutableStateOf("Depreciation & IAS 16") }
    var mode by remember { mutableStateOf("Multiple Choice") }
    var timedMode by remember { mutableStateOf(true) }

    val selectedOptions = remember(questions) { mutableStateMapOf<String, Int>() }
    val writtenAnswers = remember(questions) { mutableStateMapOf<String, String>() }
    var examSubmitted by remember(questions) { mutableStateOf(false) }
    var elapsedSeconds by remember(questions) { mutableIntStateOf(0) }
    val totalAllowedSeconds = (questions.size.coerceAtLeast(1)) * 90

    LaunchedEffect(questions, timedMode, examSubmitted) {
        if (questions.isNotEmpty() && timedMode && !examSubmitted) {
            while (!examSubmitted) {
                delay(1000L)
                elapsedSeconds++
                if (elapsedSeconds >= totalAllowedSeconds) {
                    examSubmitted = true
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_exam_banner),
                        contentDescription = "Examination Practice Centre",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Exam Practice Centre", style = MaterialTheme.typography.headlineSmall)
                            GoldBadge(text = "Timed Simulation")
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Select your examination body, level, course, and question format. AI-generated questions are clearly labeled as AI Practice Questions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Exam Configuration", style = MaterialTheme.typography.titleMedium)

                    Text("Institution / Exam Body", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("ICAN", "ACCA", "University", "Polytechnic", "WAEC / Secondary", "College of Ed")) { body ->
                            FilterChip(selected = examBody == body, onClick = { examBody = body }, label = { Text(body) })
                        }
                    }

                    Text("Course", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SubjectCategory.entries.map { it.title }) { c ->
                            FilterChip(selected = course == c, onClick = { course = c }, label = { Text(c) })
                        }
                    }

                    Text("Question Format", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("Multiple Choice", "Theory", "Calculation", "Mixed")) { m ->
                            FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m) })
                        }
                    }

                    OutlinedTextField(
                        value = level,
                        onValueChange = { level = it },
                        label = { Text("Academic Level (e.g. 200L, Skills, SS3)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("Topic Focus (e.g. Bank Reconciliation, Variance Analysis)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enable Countdown Exam Timer", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(checked = timedMode, onCheckedChange = { timedMode = it })
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onGenerateAiExam(examBody, level, course, topic, mode, 5) },
                            enabled = !isLoading,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("generate_exam_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generating...")
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generate AI Exam")
                            }
                        }
                        OutlinedButton(
                            onClick = { onLoadCurated(course) },
                            enabled = !isLoading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Curated Drill")
                        }
                    }
                }
            }
        }

        if (errorMessage != null) {
            item {
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(errorMessage, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                }
            }
        }

        if (questions.isNotEmpty()) {
            item {
                val remaining = (totalAllowedSeconds - elapsedSeconds).coerceAtLeast(0)
                val mins = remaining / 60
                val secs = remaining % 60
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active Paper (${questions.size} Questions)", style = MaterialTheme.typography.titleMedium)
                    if (timedMode) {
                        GoldBadge(text = String.format("%02d:%02d left", mins, secs))
                    }
                }
            }

            items(questions.withIndex().toList(), key = { it.value.id }) { (idx, q) ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Question ${idx + 1} • ${q.questionType}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            GoldBadge(text = if (q.isAiGenerated) "AI Practice Question" else "Curated Drill")
                        }

                        Text(q.prompt, style = MaterialTheme.typography.bodyMedium)

                        if (q.questionType == "MCQ" && q.options.isNotEmpty()) {
                            val picked = selectedOptions[q.id] ?: -1
                            q.options.forEachIndexed { optIdx, optText ->
                                val bg = when {
                                    !examSubmitted && picked == optIdx -> MaterialTheme.colorScheme.primaryContainer
                                    examSubmitted && optIdx == q.correctOptionIndex -> MaterialTheme.colorScheme.primaryContainer
                                    examSubmitted && picked == optIdx && optIdx != q.correctOptionIndex -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }
                                Surface(
                                    color = bg,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { if (!examSubmitted) selectedOptions[q.id] = optIdx }
                                ) {
                                    Text(
                                        "${('A' + optIdx)}. $optText",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(11.dp)
                                    )
                                }
                            }
                        } else {
                            val ans = writtenAnswers[q.id] ?: ""
                            OutlinedTextField(
                                value = ans,
                                onValueChange = { writtenAnswers[q.id] = it },
                                label = { Text("Write your working / answer") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedButton(
                                onClick = { onGradeOpenAnswer(q, ans) },
                                enabled = ans.isNotBlank()
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Grade My Answer with AI")
                            }
                            val feedback = openGradingFeedback[q.id]
                            if (feedback != null) {
                                AiResponseCard(title = "Examiner Marking & Feedback", state = feedback)
                            }
                        }

                        if (examSubmitted) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Model Answer: ${q.modelAnswer}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            item {
                val mcqQuestions = questions.filter { it.questionType == "MCQ" && it.options.isNotEmpty() }
                val correctMcqs = mcqQuestions.count { selectedOptions[it.id] == it.correctOptionIndex }
                if (!examSubmitted) {
                    Button(
                        onClick = {
                            examSubmitted = true
                            val total = mcqQuestions.size.coerceAtLeast(questions.size)
                            val correct = if (mcqQuestions.isNotEmpty()) correctMcqs else questions.count { (writtenAnswers[it.id] ?: "").isNotBlank() }
                            onSubmitAttempt(
                                examBody,
                                level,
                                course,
                                topic,
                                mode,
                                total,
                                correct,
                                elapsedSeconds.toLong(),
                                "Completed $mode paper on $topic ($correct/$total)."
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_exam_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Submit & Mark Exam", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Exam Marked & Recorded", style = MaterialTheme.typography.titleMedium)
                            if (mcqQuestions.isNotEmpty()) {
                                Text(
                                    "MCQ Score: $correctMcqs / ${mcqQuestions.size} (${(correctMcqs * 100) / mcqQuestions.size}%)",
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily)
                                )
                            }
                            Text(
                                "Review the step-by-step explanations under each question above.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        if (pastAttempts.isNotEmpty()) {
            item {
                Text("Recent Exam History", style = MaterialTheme.typography.titleMedium)
            }
            items(pastAttempts.take(5), key = { it.id }) { att ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${att.examBody} • ${att.course}", style = MaterialTheme.typography.titleSmall)
                            Text("${att.topic} (${att.mode})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        GoldBadge(text = "${att.scorePercent}%")
                    }
                }
            }
        }
    }
}
