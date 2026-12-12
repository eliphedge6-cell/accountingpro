package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AcademicLevel(val label: String) {
    SECONDARY("Secondary School / WAEC"),
    UNIVERSITY("University Undergraduate"),
    POLYTECHNIC("Polytechnic (ND / HND)"),
    COLLEGE_OF_ED("College of Education"),
    PROFESSIONAL("Professional (ICAN / ACCA)")
}

enum class PlanTier(val label: String, val dailyAiLimit: Int) {
    FREE("Free Plan", 12),
    PRO_PREVIEW("Premium Academic", 200)
}

enum class SubjectCategory(val title: String, val subtitle: String, val iconKey: String) {
    FINANCIAL_ACCOUNTING("Financial Accounting", "Double entry, IFRS statements & adjustments", "ledger"),
    COST_MANAGEMENT("Cost & Management Accounting", "Costing, budgeting, variances & decisions", "analytics"),
    AUDITING("Auditing & Assurance", "Controls, risk, evidence & audit reports", "verified"),
    TAXATION("Taxation", "Personal, corporate, VAT & Nigerian tax law", "receipt"),
    FINANCIAL_MANAGEMENT("Financial Management", "TVM, NPV, WACC, capital & ratios", "trending"),
    OTHER_SUBJECTS("Other Subjects", "Public sector, AIS, business law & IFRS", "library")
}

data class LessonTopic(
    val id: String,
    val category: SubjectCategory,
    val title: String,
    val levelHint: String,
    val estimatedMinutes: Int,
    val summary: String,
    val coreConcepts: List<String>,
    val workedExampleTitle: String,
    val workedExampleBody: String,
    val practiceQuestion: String,
    val practiceOptions: List<String>,
    val correctOptionIndex: Int,
    val practiceExplanation: String
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Accounting Scholar",
    val email: String = "",
    val institution: String = "University of Lagos",
    val department: String = "Accounting",
    val academicLevel: String = AcademicLevel.UNIVERSITY.name,
    val planTier: String = PlanTier.FREE.name,
    val dailyGoalMinutes: Long = 45L,
    val studyMinutesToday: Long = 15L,
    val streakDays: Long = 1L,
    val aiCallsToday: Long = 0L,
    val lastActiveDate: String = "",
    val completedLessonIds: List<String> = emptyList(),
    val bookmarkedLessonIds: List<String> = emptyList(),
    val difficultTopics: List<String> = emptyList(),
    val achievements: List<String> = listOf("First Ledger Opened"),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val topic: String = "",
    val mode: String = "Lecture Notes",
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val examBody: String = "University",
    val level: String = "200 Level",
    val course: String = "Financial Accounting",
    val topic: String = "General",
    val mode: String = "Multiple Choice",
    val totalQuestions: Long = 5L,
    val correctCount: Long = 0L,
    val scorePercent: Long = 0L,
    val durationSeconds: Long = 0L,
    val feedbackSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyPlanItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val dayOfWeek: String = "Monday",
    val timeSlot: String = "18:00",
    val targetDateLabel: String = "",
    val durationMinutes: Long = 45L,
    val completed: Boolean = false,
    val examMilestone: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorLevel: String = "",
    val category: String = "Academic Question",
    val studyGroup: String = "General Accounting",
    val title: String = "",
    val body: String = "",
    val replyCount: Long = 0L,
    val flagged: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityReply(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorLevel: String = "",
    val body: String = "",
    val flagged: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "post",
    val targetId: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomCourseLesson(
    @DocumentId val id: String = "",
    val subject: String = "",
    val topic: String = "",
    val title: String = "",
    val summary: String = "",
    val content: String = "",
    val workedExample: String = "",
    val level: String = "All Levels",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class TutorMessage(
    val id: String,
    val role: String, // "user" or "model"
    val text: String,
    val isStreaming: Boolean = false
)

data class CalculatorResult(
    val title: String,
    val givenInformation: List<String>,
    val formula: String,
    val substitution: String,
    val stepByStep: List<String>,
    val finalAnswer: String,
    val explanation: String,
    val journalRows: List<JournalRow> = emptyList()
)

data class JournalRow(
    val account: String,
    val debit: String,
    val credit: String
)

data class ExamQuestion(
    val id: String,
    val questionType: String, // "MCQ", "THEORY", "CALCULATION"
    val prompt: String,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val modelAnswer: String,
    val explanation: String,
    val isAiGenerated: Boolean = true
)

data class FlashcardItem(
    val front: String,
    val back: String,
    val hint: String = ""
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
