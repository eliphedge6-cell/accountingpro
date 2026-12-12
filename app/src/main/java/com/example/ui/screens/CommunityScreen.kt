package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.OutlinedFlag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.CommunityPost
import com.example.model.CommunityReply
import com.example.ui.components.GoldBadge

@Composable
fun CommunityScreen(
    posts: List<CommunityPost>,
    selectedReplies: List<CommunityReply>,
    onSelectPost: (String?) -> Unit,
    onCreatePost: (String, String, String, String) -> Unit,
    onAddReply: (String, String) -> Unit,
    onReportContent: (String, String, String) -> Unit
) {
    var activePost by remember { mutableStateOf<CommunityPost?>(null) }
    var selectedGroup by remember { mutableStateOf("All Groups") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val groups = remember {
        listOf("All Groups", "General Accounting", "ICAN Prep", "ACCA Circle", "University & Poly", "Taxation Hub")
    }

    if (activePost != null) {
        BackHandler {
            activePost = null
            onSelectPost(null)
        }
        PostThreadView(
            post = activePost!!,
            replies = selectedReplies,
            onBack = {
                activePost = null
                onSelectPost(null)
            },
            onSendReply = { body -> onAddReply(activePost!!.id, body) },
            onReportPost = { reportTarget = "post" to activePost!!.id }
        )
    } else {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("new_community_post_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Ask community")
                }
            }
        ) { innerPadding ->
            val filtered = remember(posts, selectedGroup) {
                if (selectedGroup == "All Groups") posts else posts.filter { it.studyGroup == selectedGroup }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Student Learning Community", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Ask academic questions, join study groups, discuss exam prep, and share authorised study notes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(groups) { g ->
                            FilterChip(selected = selectedGroup == g, onClick = { selectedGroup = g }, label = { Text(g) })
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            GoldBadge(text = "Weekly Accounting Challenge")
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Explain why a credit balance on the Bank Statement represents an asset in the entity's Cash Book, and post your Bank Reconciliation tip!",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("No discussions in $selectedGroup yet", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Tap + to start an accounting question or study group discussion.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { post ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activePost = post
                                    onSelectPost(post.id)
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GoldBadge(text = post.studyGroup)
                                    IconButton(
                                        onClick = { reportTarget = "post" to post.id },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Rounded.OutlinedFlag, contentDescription = "Report post", modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text(post.title, style = MaterialTheme.typography.titleMedium)
                                Text(post.body, style = MaterialTheme.typography.bodySmall, maxLines = 3)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${post.authorName} • ${post.authorLevel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${post.replyCount} replies", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var postTitle by remember { mutableStateOf("") }
        var postBody by remember { mutableStateOf("") }
        var postCat by remember { mutableStateOf("Academic Question") }
        var postGroup by remember { mutableStateOf("General Accounting") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("New Community Post") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Academic Question", "Exam Prep", "Study Material", "Challenge")) { c ->
                            FilterChip(selected = postCat == c, onClick = { postCat = c }, label = { Text(c) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(groups.drop(1)) { g ->
                            FilterChip(selected = postGroup == g, onClick = { postGroup = g }, label = { Text(g) })
                        }
                    }
                    OutlinedTextField(
                        value = postTitle,
                        onValueChange = { postTitle = it },
                        label = { Text("Question / Discussion Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = postBody,
                        onValueChange = { postBody = it },
                        label = { Text("Details (only share authorised materials)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreatePost(postCat, postGroup, postTitle, postBody)
                        showCreateDialog = false
                    },
                    enabled = postTitle.isNotBlank() && postBody.isNotBlank()
                ) {
                    Text("Publish")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (reportTarget != null) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text("Report Content for Moderation") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason (e.g. spam, copyright, off-topic)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportContent(reportTarget!!.first, reportTarget!!.second, reason)
                        reportTarget = null
                    },
                    enabled = reason.trim().length >= 3
                ) {
                    Text("Submit Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { reportTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PostThreadView(
    post: CommunityPost,
    replies: List<CommunityReply>,
    onBack: () -> Unit,
    onSendReply: (String) -> Unit,
    onReportPost: () -> Unit
) {
    var replyText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to community")
            }
            Text("Discussion Thread", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            IconButton(onClick = onReportPost) {
                Icon(Icons.Rounded.OutlinedFlag, contentDescription = "Report post")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        GoldBadge(text = "${post.category} • ${post.studyGroup}")
                        Text(post.title, style = MaterialTheme.typography.titleLarge)
                        Text(post.body, style = MaterialTheme.typography.bodyMedium)
                        Text("${post.authorName} • ${post.authorLevel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                Text("Peer Answers (${replies.size})", style = MaterialTheme.typography.titleSmall)
            }
            items(replies, key = { it.id }) { rep ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${rep.authorName} • ${rep.authorLevel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(rep.body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = replyText,
                onValueChange = { replyText = it },
                placeholder = { Text("Contribute an explanation or answer...") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    onSendReply(replyText)
                    replyText = ""
                },
                enabled = replyText.isNotBlank()
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Post reply")
            }
        }
    }
}
