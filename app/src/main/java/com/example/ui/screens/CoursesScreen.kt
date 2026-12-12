package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CourseCurriculumData
import com.example.model.CustomCourseLesson
import com.example.model.LessonTopic
import com.example.model.SubjectCategory
import com.example.model.UserProfile
import com.example.ui.components.GoldBadge
import com.example.ui.theme.AntiqueGold

@Composable
fun CoursesScreen(
    profile: UserProfile,
    customLessons: List<CustomCourseLesson>,
    initialSelectedLesson: LessonTopic?,
    onClearInitialLesson: () -> Unit,
    onToggleComplete: (String, Int) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleDifficult: (String) -> Unit,
    onAskTutor: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<SubjectCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var activeLesson by remember(initialSelectedLesson) { mutableStateOf(initialSelectedLesson) }
    var activeCustomLesson by remember { mutableStateOf<CustomCourseLesson?>(null) }

    if (activeLesson != null) {
        BackHandler {
            activeLesson = null
            onClearInitialLesson()
        }
        LessonDetailView(
            lesson = activeLesson!!,
            isCompleted = profile.completedLessonIds.contains(activeLesson!!.id),
            isBookmarked = profile.bookmarkedLessonIds.contains(activeLesson!!.id),
            isDifficult = profile.difficultTopics.contains(activeLesson!!.title),
            onBack = {
                activeLesson = null
                onClearInitialLesson()
            },
            onToggleComplete = { onToggleComplete(activeLesson!!.id, activeLesson!!.estimatedMinutes) },
            onToggleBookmark = { onToggleBookmark(activeLesson!!.id) },
            onToggleDifficult = { onToggleDifficult(activeLesson!!.title) },
            onAskTutor = {
                onAskTutor("Teach me '${activeLesson!!.title}' (${activeLesson!!.category.title}) with a practical example and common exam mistake to avoid.")
            }
        )
        return
    }

    if (activeCustomLesson != null) {
        BackHandler { activeCustomLesson = null }
        CustomLessonDetailView(
            lesson = activeCustomLesson!!,
            onBack = { activeCustomLesson = null },
            onAskTutor = {
                onAskTutor("Explain '${activeCustomLesson!!.title}' (${activeCustomLesson!!.subject}) in simpler terms.")
            }
        )
        return
    }

    val filteredLessons = remember(selectedCategory, searchQuery) {
        CourseCurriculumData.allLessons.filter { lesson ->
            val catMatch = selectedCategory == null || lesson.category == selectedCategory
            val q = searchQuery.trim()
            val textMatch = q.isEmpty() ||
                lesson.title.contains(q, ignoreCase = true) ||
                lesson.summary.contains(q, ignoreCase = true) ||
                lesson.category.title.contains(q, ignoreCase = true)
            catMatch && textMatch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Accounting Library", style = MaterialTheme.typography.headlineMedium)
            Text(
                "${CourseCurriculumData.allLessons.size} structured modules across 6 core disciplines",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search IFRS 15, Depreciation, Nigerian Tax...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("course_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All (${CourseCurriculumData.allLessons.size})") }
                    )
                }
                items(SubjectCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.title) }
                    )
                }
            }
        }

        if (customLessons.isNotEmpty() && searchQuery.isBlank() && selectedCategory == null) {
            item {
                Text("Lecturer Published Modules", style = MaterialTheme.typography.titleMedium)
            }
            items(customLessons, key = { "custom_${it.id}" }) { custom ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeCustomLesson = custom },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            GoldBadge(text = custom.subject)
                            Text(custom.level, style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(custom.title, style = MaterialTheme.typography.titleMedium)
                        Text(custom.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items(filteredLessons, key = { it.id }) { lesson ->
            val completed = profile.completedLessonIds.contains(lesson.id)
            val bookmarked = profile.bookmarkedLessonIds.contains(lesson.id)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { activeLesson = lesson }
                    .testTag("lesson_card_${lesson.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.MenuBook,
                        contentDescription = if (completed) "Completed" else "Lesson",
                        tint = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lesson.category.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = lesson.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onToggleBookmark(lesson.id) }) {
                        Icon(
                            imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark lesson",
                            tint = if (bookmarked) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonDetailView(
    lesson: LessonTopic,
    isCompleted: Boolean,
    isBookmarked: Boolean,
    isDifficult: Boolean,
    onBack: () -> Unit,
    onToggleComplete: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleDifficult: () -> Unit,
    onAskTutor: () -> Unit
) {
    var selectedOpt by remember(lesson.id) { mutableIntStateOf(-1) }
    var checked by remember(lesson.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to courses")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(lesson.category.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(lesson.title, style = MaterialTheme.typography.headlineSmall)
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldBadge(text = lesson.levelHint)
                GoldBadge(text = "${lesson.estimatedMinutes} min read")
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Core Concepts & Rules", style = MaterialTheme.typography.titleMedium)
                    Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    lesson.coreConcepts.forEach { concept ->
                        Text("• $concept", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Worked Example: ${lesson.workedExampleTitle}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(lesson.workedExampleBody, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quick Mastery Assessment", style = MaterialTheme.typography.titleMedium)
                    Text(lesson.practiceQuestion, style = MaterialTheme.typography.bodyMedium)
                    lesson.practiceOptions.forEachIndexed { idx, opt ->
                        val bg = when {
                            !checked && selectedOpt == idx -> MaterialTheme.colorScheme.primaryContainer
                            checked && idx == lesson.correctOptionIndex -> MaterialTheme.colorScheme.primaryContainer
                            checked && selectedOpt == idx && idx != lesson.correctOptionIndex -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        }
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { if (!checked) selectedOpt = idx }
                        ) {
                            Text(
                                "${('A' + idx)}. $opt",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    Button(
                        onClick = { checked = true },
                        enabled = selectedOpt >= 0 && !checked
                    ) {
                        Text("Check Answer")
                    }
                    if (checked) {
                        Text(
                            text = if (selectedOpt == lesson.correctOptionIndex) "Correct! ${lesson.practiceExplanation}"
                            else "Review: ${lesson.practiceExplanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleComplete,
                        modifier = Modifier.weight(1f).testTag("mark_lesson_complete_button")
                    ) {
                        Icon(
                            if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isCompleted) "Completed" else "Mark Complete", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onToggleDifficult,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isDifficult) "Marked Difficult" else "Needs Revision")
                    }
                }
                OutlinedButton(
                    onClick = onAskTutor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ask AI Lecturer to Explain Further")
                }
            }
        }
    }
}

@Composable
private fun CustomLessonDetailView(
    lesson: CustomCourseLesson,
    onBack: () -> Unit,
    onAskTutor: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("${lesson.subject} • ${lesson.topic}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(lesson.title, style = MaterialTheme.typography.headlineSmall)
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(lesson.summary, style = MaterialTheme.typography.titleSmall)
                    Text(lesson.content, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (lesson.workedExample.isNotBlank()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Worked Example", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(lesson.workedExample, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item {
            Button(onClick = onAskTutor, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Discuss with AI Tutor")
            }
        }
    }
}
