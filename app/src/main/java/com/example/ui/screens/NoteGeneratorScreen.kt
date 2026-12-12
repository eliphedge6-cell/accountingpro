package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.FlashcardItem
import com.example.model.SavedNote
import com.example.model.SubjectCategory
import com.example.model.UiState
import com.example.ui.components.AiResponseCard
import com.example.ui.components.GoldBadge
import com.example.ui.theme.AntiqueGold

@Composable
fun NoteGeneratorScreen(
    noteGenState: UiState<String>?,
    flashcardsState: UiState<List<FlashcardItem>>?,
    savedNotes: List<SavedNote>,
    onGenerate: (String, String, String) -> Unit,
    onSaveNote: (String, String, String, String, String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedSubject by remember { mutableStateOf(SubjectCategory.FINANCIAL_ACCOUNTING.title) }
    var topicInput by remember { mutableStateOf("Bank Reconciliation & Control Accounts") }
    var selectedMode by remember { mutableStateOf("Lecture Notes") }
    var pendingExportText by remember { mutableStateOf("") }
    val flippedCards = remember { mutableStateMapOf<Int, Boolean>() }

    val modes = remember {
        listOf(
            "Lecture Notes",
            "Topic Summary",
            "Simple Everyday Explanation",
            "Revision Notes",
            "Flashcards",
            "Likely Practice Questions",
            "Study Guide"
        )
    }

    val exportDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null && pendingExportText.isNotBlank()) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(pendingExportText.toByteArray())
            }
        }
    }

    fun shareText(title: String, body: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title\n\n$body")
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share Study Note"))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("AI Note & Flashcard Studio", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Generate comprehensive notes, simple explanations, flashcards, and downloadable revision guides.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Subject", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SubjectCategory.entries.map { it.title }) { sub ->
                            FilterChip(selected = selectedSubject == sub, onClick = { selectedSubject = sub }, label = { Text(sub) })
                        }
                    }

                    Text("Output Format", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(modes) { m ->
                            FilterChip(selected = selectedMode == m, onClick = { selectedMode = m }, label = { Text(m) })
                        }
                    }

                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        label = { Text("Topic or Concept") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            flippedCards.clear()
                            onGenerate(selectedSubject, topicInput, selectedMode)
                        },
                        enabled = topicInput.isNotBlank() && noteGenState !is UiState.Loading && flashcardsState !is UiState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_notes_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate $selectedMode", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (noteGenState != null) {
            item {
                AiResponseCard(title = "$selectedMode: $topicInput", state = noteGenState)
                if (noteGenState is UiState.Success && noteGenState.data.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                onSaveNote("$topicInput ($selectedMode)", selectedSubject, topicInput, selectedMode, noteGenState.data)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save")
                        }
                        OutlinedButton(
                            onClick = {
                                pendingExportText = "$topicInput ($selectedMode)\n\n${noteGenState.data}"
                                val safeName = topicInput.replace(Regex("[^a-zA-Z0-9]+"), "_").take(30)
                                exportDocumentLauncher.launch("AccountPro_${safeName}.txt")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Download")
                        }
                        OutlinedButton(
                            onClick = { shareText("$topicInput - AccountPro AI", noteGenState.data) }
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share")
                        }
                    }
                }
            }
        }

        if (flashcardsState != null) {
            item {
                when (flashcardsState) {
                    is UiState.Loading -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Generating interactive flashcards...")
                        }
                    }
                    is UiState.Error -> {
                        Text(flashcardsState.message, color = MaterialTheme.colorScheme.error)
                    }
                    is UiState.Success -> {
                        val cards = flashcardsState.data
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Interactive Flashcards (Tap to Flip)", style = MaterialTheme.typography.titleMedium)
                                OutlinedButton(onClick = {
                                    val formatted = cards.mapIndexed { i, c -> "Q${i + 1}: ${c.front}\nA: ${c.back}\nHint: ${c.hint}" }.joinToString("\n\n")
                                    onSaveNote("$topicInput Flashcards", selectedSubject, topicInput, "Flashcards", formatted)
                                }) {
                                    Text("Save Deck")
                                }
                            }
                            cards.forEachIndexed { idx, card ->
                                val isFlipped = flippedCards[idx] == true
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { flippedCards[idx] = !isFlipped },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isFlipped) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(1.dp, if (isFlipped) MaterialTheme.colorScheme.primary else AntiqueGold.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            GoldBadge(text = if (isFlipped) "Answer" else "Card ${idx + 1}")
                                            Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = if (isFlipped) card.back else card.front,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        if (card.hint.isNotBlank() && !isFlipped) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text("Hint: ${card.hint}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Saved Study Notes (${savedNotes.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (savedNotes.isEmpty()) {
            item {
                Text(
                    "No saved notes yet. Generate notes above and tap Save to build your offline-synced library.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(savedNotes, key = { it.id }) { note ->
                var expanded by remember(note.id) { mutableStateOf(false) }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${note.subject} • ${note.mode}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(note.title, style = MaterialTheme.typography.titleSmall)
                            }
                            Row {
                                IconButton(onClick = {
                                    pendingExportText = "${note.title}\n\n${note.content}"
                                    exportDocumentLauncher.launch("${note.title.replace(Regex("[^a-zA-Z0-9]+"), "_").take(25)}.txt")
                                }) {
                                    Icon(Icons.Rounded.Download, contentDescription = "Download note")
                                }
                                IconButton(onClick = { onDeleteNote(note.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note")
                                }
                            }
                        }
                        if (expanded) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(note.content, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
