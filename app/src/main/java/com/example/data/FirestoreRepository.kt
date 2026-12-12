package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AcademicLevel
import com.example.model.CommunityPost
import com.example.model.CommunityReply
import com.example.model.CustomCourseLesson
import com.example.model.ExamAttempt
import com.example.model.ModerationReport
import com.example.model.PlanTier
import com.example.model.SavedNote
import com.example.model.StudyPlanItem
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun todayString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun checkIsAdmin(uid: String): Boolean {
        val current = auth.currentUser ?: return false
        if (current.isEmailVerified && current.email == "eliphedge6@gmail.com") {
            return true
        }
        return try {
            val doc = db.collection("admins").document(uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val uid = requireUserId()
            check(uid == user.uid)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = (user.displayName ?: "Accounting Scholar").trim().take(80).ifBlank { "Accounting Scholar" }
                val safeEmail = (user.email ?: "").trim().take(150)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "institution" to "University / Professional Track",
                    "department" to "Accounting",
                    "academicLevel" to AcademicLevel.UNIVERSITY.name,
                    "planTier" to PlanTier.FREE.name,
                    "dailyGoalMinutes" to 45L,
                    "studyMinutesToday" to 10L,
                    "streakDays" to 1L,
                    "aiCallsToday" to 0L,
                    "lastActiveDate" to todayString(),
                    "completedLessonIds" to emptyList<String>(),
                    "bookmarkedLessonIds" to emptyList<String>(),
                    "difficultTopics" to emptyList<String>(),
                    "achievements" to listOf("First Ledger Opened"),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val lastDate = existing.getString("lastActiveDate") ?: ""
                val today = todayString()
                if (lastDate != today) {
                    val prevStreak = existing.getLong("streakDays") ?: 1L
                    docRef.update(
                        mapOf(
                            "lastActiveDate" to today,
                            "studyMinutesToday" to 0L,
                            "aiCallsToday" to 0L,
                            "streakDays" to (prevStreak + 1L).coerceAtMost(3650L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    suspend fun updateProfileFields(userId: String, updates: Map<String, Any>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(userId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementAiUsage(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).update(
                mapOf(
                    "aiCallsToday" to FieldValue.increment(1L),
                    "studyMinutesToday" to FieldValue.increment(5L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Saved Notes ---
    fun observeNotes(userId: String): Flow<List<SavedNote>> =
        db.collection("users").document(userId).collection("notes")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(SavedNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }

    suspend fun saveNote(
        userId: String,
        title: String,
        subject: String,
        topic: String,
        mode: String,
        content: String
    ): Result<Unit> {
        val path = "users/$userId/notes"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanTitle = title.trim().take(160).ifBlank { "$topic Notes" }
            val cleanContent = content.trim().take(30000)
            require(cleanContent.isNotEmpty()) { "Note content cannot be empty." }
            val docRef = db.collection("users").document(userId).collection("notes").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "subject" to subject.trim().take(100).ifBlank { "Accounting" },
                    "topic" to topic.trim().take(160).ifBlank { "General" },
                    "mode" to mode.trim().take(60).ifBlank { "Lecture Notes" },
                    "content" to cleanContent,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).collection("notes").document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Exam Attempts ---
    fun observeExamAttempts(userId: String): Flow<List<ExamAttempt>> =
        db.collection("users").document(userId).collection("examAttempts")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ExamAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun recordExamAttempt(attempt: ExamAttempt): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/examAttempts"
        return try {
            val docRef = db.collection("users").document(uid).collection("examAttempts").document()
            val total = attempt.totalQuestions.coerceIn(1L, 100L)
            val correct = attempt.correctCount.coerceIn(0L, total)
            val score = ((correct * 100L) / total).coerceIn(0L, 100L)
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "examBody" to attempt.examBody.take(80).ifBlank { "University" },
                    "level" to attempt.level.take(80).ifBlank { "Undergraduate" },
                    "course" to attempt.course.take(100).ifBlank { "Accounting" },
                    "topic" to attempt.topic.take(160).ifBlank { "General" },
                    "mode" to attempt.mode.take(60).ifBlank { "Multiple Choice" },
                    "totalQuestions" to total,
                    "correctCount" to correct,
                    "scorePercent" to score,
                    "durationSeconds" to attempt.durationSeconds.coerceIn(0L, 18000L),
                    "feedbackSummary" to attempt.feedbackSummary.take(4000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Study Planner ---
    fun observeStudyPlans(userId: String): Flow<List<StudyPlanItem>> =
        db.collection("users").document(userId).collection("studyPlans")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(StudyPlanItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun addStudyPlan(item: StudyPlanItem): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/studyPlans"
        return try {
            val title = item.title.trim().take(160)
            require(title.isNotEmpty()) { "Study task title cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("studyPlans").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title,
                    "subject" to item.subject.trim().take(100).ifBlank { "Financial Accounting" },
                    "dayOfWeek" to item.dayOfWeek.trim().take(30).ifBlank { "Monday" },
                    "timeSlot" to item.timeSlot.trim().take(30),
                    "targetDateLabel" to item.targetDateLabel.trim().take(40),
                    "durationMinutes" to item.durationMinutes.coerceIn(5L, 480L),
                    "completed" to false,
                    "examMilestone" to item.examMilestone,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStudyPlanCompleted(userId: String, planId: String, completed: Boolean): Result<Unit> {
        val path = "users/$userId/studyPlans/$planId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).collection("studyPlans").document(planId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyPlan(userId: String, planId: String): Result<Unit> {
        val path = "users/$userId/studyPlans/$planId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).collection("studyPlans").document(planId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Student Community ---
    fun observeCommunityPosts(): Flow<List<CommunityPost>> =
        db.collection("community_posts")
            .whereEqualTo("flagged", false)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun createCommunityPost(
        authorName: String,
        authorLevel: String,
        category: String,
        studyGroup: String,
        title: String,
        body: String
    ): Result<Unit> {
        val path = "community_posts"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(160)
            val cleanBody = body.trim().take(5000)
            require(cleanTitle.isNotEmpty() && cleanBody.isNotEmpty()) { "Title and question body are required." }
            val docRef = db.collection("community_posts").document()
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.trim().take(80).ifBlank { "Student" },
                    "authorLevel" to authorLevel.trim().take(80),
                    "category" to category.trim().take(60).ifBlank { "Academic Question" },
                    "studyGroup" to studyGroup.trim().take(80).ifBlank { "General Accounting" },
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "replyCount" to 0L,
                    "flagged" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeReplies(postId: String): Flow<List<CommunityReply>> =
        db.collection("community_posts").document(postId).collection("replies")
            .whereEqualTo("flagged", false)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CommunityReply::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.seconds ?: 0L }
            }

    suspend fun addReply(
        postId: String,
        authorName: String,
        authorLevel: String,
        body: String
    ): Result<Unit> {
        val path = "community_posts/$postId/replies"
        return try {
            val uid = requireUserId()
            val cleanBody = body.trim().take(3000)
            require(cleanBody.isNotEmpty()) { "Reply cannot be empty." }
            val postRef = db.collection("community_posts").document(postId)
            val replyRef = postRef.collection("replies").document()
            replyRef.set(
                mapOf(
                    "postId" to postId,
                    "authorId" to uid,
                    "authorName" to authorName.trim().take(80).ifBlank { "Student" },
                    "authorLevel" to authorLevel.trim().take(80),
                    "body" to cleanBody,
                    "flagged" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            postRef.update(
                mapOf(
                    "replyCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitReport(targetType: String, targetId: String, reason: String): Result<Unit> {
        val path = "reports"
        return try {
            val uid = requireUserId()
            val cleanReason = reason.trim().take(1000)
            require(cleanReason.length >= 3) { "Please provide at least 3 characters explaining the report." }
            db.collection("reports").document().set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to targetType,
                    "targetId" to targetId,
                    "reason" to cleanReason,
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Courses (Published + Admin) ---
    fun observePublishedCourses(): Flow<List<CustomCourseLesson>> =
        db.collection("courses")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CustomCourseLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    // --- Admin Flows & Operations ---
    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> =
        db.collection("users").snapshots().map { snapshot ->
            snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observeReportsForAdmin(): Flow<List<ModerationReport>> =
        db.collection("reports").snapshots().map { snapshot ->
            snapshot.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllCoursesForAdmin(): Flow<List<CustomCourseLesson>> =
        db.collection("courses").snapshots().map { snapshot ->
            snapshot.toObjects(CustomCourseLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllPostsForAdmin(): Flow<List<CommunityPost>> =
        db.collection("community_posts").snapshots().map { snapshot ->
            snapshot.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    suspend fun adminPublishCourse(
        subject: String,
        topic: String,
        title: String,
        summary: String,
        content: String,
        workedExample: String,
        level: String
    ): Result<Unit> {
        val path = "courses"
        return try {
            val uid = requireUserId()
            db.collection("courses").document().set(
                mapOf(
                    "subject" to subject.trim().take(100),
                    "topic" to topic.trim().take(160),
                    "title" to title.trim().take(160),
                    "summary" to summary.trim().take(500),
                    "content" to content.trim().take(20000),
                    "workedExample" to workedExample.trim().take(10000),
                    "level" to level.trim().take(80).ifBlank { "All Levels" },
                    "published" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetCoursePublished(courseId: String, published: Boolean): Result<Unit> {
        val path = "courses/$courseId"
        return try {
            requireUserId()
            db.collection("courses").document(courseId).update(
                mapOf("published" to published, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminFlagPost(postId: String, flagged: Boolean): Result<Unit> {
        val path = "community_posts/$postId"
        return try {
            requireUserId()
            db.collection("community_posts").document(postId).update(
                mapOf("flagged" to flagged, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveReport(reportId: String, status: String): Result<Unit> {
        val path = "reports/$reportId"
        return try {
            requireUserId()
            db.collection("reports").document(reportId).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateStudentTier(targetUid: String, tier: PlanTier): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireUserId()
            db.collection("users").document(targetUid).update(
                mapOf("planTier" to tier.name, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
