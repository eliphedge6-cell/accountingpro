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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.example.data.CourseCurriculumData
import com.example.model.AcademicLevel
import com.example.model.ExamAttempt
import com.example.model.PlanTier
import com.example.model.SavedNote
import com.example.model.UserProfile
import com.example.ui.components.GoldBadge
import com.example.ui.theme.AntiqueGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    examAttempts: List<ExamAttempt>,
    savedNotes: List<SavedNote>,
    onUpdateProfile: (String, String, String, AcademicLevel, Long) -> Unit,
    onSignOut: () -> Unit
) {
    var name by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var institution by remember(profile.institution) { mutableStateOf(profile.institution) }
    var department by remember(profile.department) { mutableStateOf(profile.department) }
    var level by remember(profile.academicLevel) {
        mutableStateOf(AcademicLevel.entries.firstOrNull { it.name == profile.academicLevel } ?: AcademicLevel.UNIVERSITY)
    }
    var goalMinutes by remember(profile.dailyGoalMinutes) { mutableStateOf(profile.dailyGoalMinutes.toString()) }

    val bookmarkedTitles = remember(profile.bookmarkedLessonIds) {
        CourseCurriculumData.allLessons.filter { profile.bookmarkedLessonIds.contains(it.id) }.map { it.title }
    }
    val completedTitles = remember(profile.completedLessonIds) {
        CourseCurriculumData.allLessons.filter { profile.completedLessonIds.contains(it.id) }.map { it.title }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Student Profile", style = MaterialTheme.typography.headlineMedium)
                    Text(profile.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sign Out")
                }
            }
        }

        // Academic Details Editor
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Academic Identity", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = institution, onValueChange = { institution = it }, label = { Text("Institution / Exam Body") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = department, onValueChange = { department = it }, label = { Text("Department / Track") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = goalMinutes, onValueChange = { goalMinutes = it }, label = { Text("Daily Study Goal (Minutes)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Text("Academic Level", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AcademicLevel.entries) { lvl ->
                            FilterChip(selected = level == lvl, onClick = { level = lvl }, label = { Text(lvl.label) })
                        }
                    }

                    Button(
                        onClick = {
                            onUpdateProfile(name, institution, department, level, goalMinutes.toLongOrNull() ?: 45L)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_profile_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Achievements
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AntiqueGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Achievements (${profile.achievements.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        profile.achievements.forEach { badge ->
                            GoldBadge(text = badge)
                        }
                    }
                }
            }
        }

        // Learning History Summary
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Learning Portfolio", style = MaterialTheme.typography.titleMedium)
                    Text("• Completed Lessons: ${completedTitles.size} (${completedTitles.take(4).joinToString(", ")})", style = MaterialTheme.typography.bodySmall)
                    Text("• Bookmarked Lessons: ${bookmarkedTitles.size} (${bookmarkedTitles.take(4).joinToString(", ")})", style = MaterialTheme.typography.bodySmall)
                    Text("• Saved Study Notes: ${savedNotes.size}", style = MaterialTheme.typography.bodySmall)
                    Text("• Recorded Exam Attempts: ${examAttempts.size}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun SubscriptionScreen(
    profile: UserProfile,
    onSwitchPlan: (PlanTier) -> Unit
) {
    var nigerianPricing by remember { mutableStateOf(true) }
    val activeTier = PlanTier.entries.firstOrNull { it.name == profile.planTier } ?: PlanTier.FREE

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Membership & Plans", style = MaterialTheme.typography.headlineMedium)
                    Text("Flexible access for Nigerian & international students", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = nigerianPricing, onClick = { nigerianPricing = true }, label = { Text("NGN ₦") })
                    FilterChip(selected = !nigerianPricing, onClick = { nigerianPricing = false }, label = { Text("USD $") })
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Academic Preview Mode: Switch between Free and Premium Academic tiers to evaluate expanded daily AI quotas. Production payment processing connects via Google Play Billing & Paystack for Nigerian cards/transfers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        item {
            PlanCard(
                title = "Free Plan",
                price = if (nigerianPricing) "₦0 / month" else "$0 / month",
                badge = if (activeTier == PlanTier.FREE) "CURRENT PLAN" else "STARTER",
                isActive = activeTier == PlanTier.FREE,
                features = listOf(
                    "All 54 accounting curriculum lessons",
                    "12 daily AI Tutor & Generator requests",
                    "Full deterministic 12-mode accounting calculator",
                    "Daily practice questions & basic study planner"
                ),
                buttonLabel = if (activeTier == PlanTier.FREE) "Active Plan" else "Switch to Free Plan",
                onClick = { onSwitchPlan(PlanTier.FREE) }
            )
        }

        item {
            PlanCard(
                title = "AccountPro Premium Academic",
                price = if (nigerianPricing) "₦2,500 / month" else "$4.99 / month",
                badge = if (activeTier == PlanTier.PRO_PREVIEW) "ACTIVE PREVIEW" else "RECOMMENDED",
                isActive = activeTier == PlanTier.PRO_PREVIEW,
                features = listOf(
                    "200 daily AI Tutor, Note & Flashcard generations",
                    "Full timed ICAN / ACCA / University exam simulations",
                    "Multi-page Document & Image Problem Solver",
                    "AI rubric grading for Theory & Calculation papers",
                    "Personalized 7-day AI study & revision coach"
                ),
                buttonLabel = if (activeTier == PlanTier.PRO_PREVIEW) "Active Preview Tier" else "Activate Academic Preview",
                onClick = { onSwitchPlan(PlanTier.PRO_PREVIEW) }
            )
        }
    }
}

@Composable
private fun PlanCard(
    title: String,
    price: String,
    badge: String,
    isActive: Boolean,
    features: List<String>,
    buttonLabel: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                GoldBadge(text = badge)
            }
            Text(price, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            features.forEach { feat ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(feat, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onClick,
                enabled = !isActive,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(buttonLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}
