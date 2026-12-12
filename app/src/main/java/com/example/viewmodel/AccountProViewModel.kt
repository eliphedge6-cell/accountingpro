package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.CourseCurriculumData
import com.example.data.FirestoreRepository
import com.example.model.AcademicLevel
import com.example.model.CalculatorResult
import com.example.model.CommunityPost
import com.example.model.CommunityReply
import com.example.model.CustomCourseLesson
import com.example.model.ExamAttempt
import com.example.model.ExamQuestion
import com.example.model.FlashcardItem
import com.example.model.ModerationReport
import com.example.model.PlanTier
import com.example.model.SavedNote
import com.example.model.StudyPlanItem
import com.example.model.TutorMessage
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val VM_TAG = "AccountProVM"
private const val STOP_TIMEOUT_MS = 5000L

class AccountProViewModel(
    private val firestoreRepo: FirestoreRepository,
    private val aiRepo: AiRepository,
    val currentUserId: String,
    private val firebaseUser: FirebaseUser
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    init {
        viewModelScope.launch {
            firestoreRepo.ensureUserProfile(firebaseUser)
                .onFailure { err ->
                    _bannerMessage.value = "Profile sync notice: ${err.localizedMessage ?: "Check connection"}"
                }
            _isAdmin.value = firestoreRepo.checkIsAdmin(currentUserId)
        }
    }

    fun dismissBanner() {
        _bannerMessage.value = null
    }

    private fun <T> Flow<T>.toUiState(errorLabel: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(VM_TAG, errorLabel, root)
                emit(UiState.Error(root.localizedMessage ?: errorLabel))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        firestoreRepo.observeUserProfile(currentUserId).toUiState("Failed to load student profile")

    val savedNotesState: StateFlow<UiState<List<SavedNote>>> =
        firestoreRepo.observeNotes(currentUserId).toUiState("Failed to load saved notes")

    val examAttemptsState: StateFlow<UiState<List<ExamAttempt>>> =
        firestoreRepo.observeExamAttempts(currentUserId).toUiState("Failed to load exam attempts")

    val studyPlansState: StateFlow<UiState<List<StudyPlanItem>>> =
        firestoreRepo.observeStudyPlans(currentUserId).toUiState("Failed to load study plans")

    val communityPostsState: StateFlow<UiState<List<CommunityPost>>> =
        firestoreRepo.observeCommunityPosts().toUiState("Failed to load community discussions")

    val publishedCoursesState: StateFlow<UiState<List<CustomCourseLesson>>> =
        firestoreRepo.observePublishedCourses().toUiState("Failed to load custom courses")

    // Admin streams gated behind _isAdmin
    @OptIn(ExperimentalCoroutinesApi::class)
    val adminUsersState: StateFlow<UiState<List<UserProfile>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) firestoreRepo.observeAllUsersForAdmin() else flowOf(emptyList())
        }.toUiState("Failed to load students")

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminReportsState: StateFlow<UiState<List<ModerationReport>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) firestoreRepo.observeReportsForAdmin() else flowOf(emptyList())
        }.toUiState("Failed to load moderation reports")

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminCoursesState: StateFlow<UiState<List<CustomCourseLesson>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) firestoreRepo.observeAllCoursesForAdmin() else flowOf(emptyList())
        }.toUiState("Failed to load courses")

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminPostsState: StateFlow<UiState<List<CommunityPost>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) firestoreRepo.observeAllPostsForAdmin() else flowOf(emptyList())
        }.toUiState("Failed to load community posts")

    private fun currentProfile(): UserProfile =
        (profileState.value as? UiState.Success)?.data ?: UserProfile(
            userId = currentUserId,
            displayName = firebaseUser.displayName ?: "Accounting Scholar",
            email = firebaseUser.email ?: ""
        )

    private fun currentLevel(): AcademicLevel =
        AcademicLevel.entries.firstOrNull { it.name == currentProfile().academicLevel }
            ?: AcademicLevel.UNIVERSITY

    private fun currentPlan(): PlanTier =
        PlanTier.entries.firstOrNull { it.name == currentProfile().planTier }
            ?: PlanTier.FREE

    private fun canUseAi(): Boolean {
        val profile = currentProfile()
        val plan = currentPlan()
        if (profile.aiCallsToday >= plan.dailyAiLimit) {
            _bannerMessage.value = "Daily AI quota reached (${plan.dailyAiLimit} calls on ${plan.label}). Switch to Premium Academic Preview in Plan."
            return false
        }
        return true
    }

    // --- Profile & Progress Actions ---
    fun updateStudentProfile(
        displayName: String,
        institution: String,
        department: String,
        level: AcademicLevel,
        dailyGoalMinutes: Long
    ) {
        viewModelScope.launch {
            firestoreRepo.updateProfileFields(
                currentUserId,
                mapOf(
                    "displayName" to displayName.trim().take(80).ifBlank { "Accounting Scholar" },
                    "institution" to institution.trim().take(120).ifBlank { "University" },
                    "department" to department.trim().take(100).ifBlank { "Accounting" },
                    "academicLevel" to level.name,
                    "dailyGoalMinutes" to dailyGoalMinutes.coerceIn(5L, 480L)
                )
            ).onSuccess {
                _bannerMessage.value = "Student profile updated."
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Failed to update profile."
            }
        }
    }

    fun toggleLessonCompleted(lessonId: String, estimatedMinutes: Int) {
        val profile = currentProfile()
        val current = profile.completedLessonIds.toMutableList()
        val adding = !current.contains(lessonId)
        if (adding) current.add(lessonId) else current.remove(lessonId)

        val achievements = profile.achievements.toMutableSet()
        if (current.size >= 1) achievements.add("First Lesson Mastered")
        if (current.size >= 5) achievements.add("Ledger Scholar (5+ Lessons)")
        if (current.size >= 15) achievements.add("Accounting Honour Roll")

        val newMinutes = if (adding) (profile.studyMinutesToday + estimatedMinutes).coerceAtMost(1440L)
        else profile.studyMinutesToday

        viewModelScope.launch {
            firestoreRepo.updateProfileFields(
                currentUserId,
                mapOf(
                    "completedLessonIds" to current.take(200),
                    "studyMinutesToday" to newMinutes,
                    "achievements" to achievements.take(50)
                )
            )
        }
    }

    fun toggleBookmarkLesson(lessonId: String) {
        val current = currentProfile().bookmarkedLessonIds.toMutableList()
        if (current.contains(lessonId)) current.remove(lessonId) else current.add(lessonId)
        viewModelScope.launch {
            firestoreRepo.updateProfileFields(
                currentUserId,
                mapOf("bookmarkedLessonIds" to current.take(200))
            )
        }
    }

    fun toggleDifficultTopic(topicTitle: String) {
        val current = currentProfile().difficultTopics.toMutableList()
        if (current.contains(topicTitle)) current.remove(topicTitle) else current.add(topicTitle)
        viewModelScope.launch {
            firestoreRepo.updateProfileFields(
                currentUserId,
                mapOf("difficultTopics" to current.take(50))
            )
        }
    }

    fun switchPlanTier(tier: PlanTier) {
        viewModelScope.launch {
            firestoreRepo.updateProfileFields(
                currentUserId,
                mapOf("planTier" to tier.name)
            ).onSuccess {
                _bannerMessage.value = "Plan updated to ${tier.label}."
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Unable to switch plan."
            }
        }
    }

    // --- AI Accounting Tutor ---
    private val _tutorMessages = MutableStateFlow(
        listOf(
            TutorMessage(
                id = "welcome",
                role = "model",
                text = "Welcome to your private accounting tutorial! Ask me any concept, IFRS/IAS standard, journal entry, Nigerian tax rule, or calculation—I will walk you through the reasoning step by step."
            )
        )
    )
    val tutorMessages: StateFlow<List<TutorMessage>> = _tutorMessages.asStateFlow()

    private val _tutorLoading = MutableStateFlow(false)
    val tutorLoading: StateFlow<Boolean> = _tutorLoading.asStateFlow()

    private val _tutorError = MutableStateFlow<String?>(null)
    val tutorError: StateFlow<String?> = _tutorError.asStateFlow()

    fun sendTutorMessage(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _tutorLoading.value) return
        if (!canUseAi()) return

        _tutorError.value = null
        val userMsg = TutorMessage(id = "u_${System.currentTimeMillis()}", role = "user", text = trimmed)
        val modelMsgId = "m_${System.currentTimeMillis() + 1}"
        val priorHistory = _tutorMessages.value

        _tutorMessages.value = priorHistory + userMsg + TutorMessage(
            id = modelMsgId,
            role = "model",
            text = "",
            isStreaming = true
        )
        _tutorLoading.value = true

        viewModelScope.launch {
            try {
                val finalReply = aiRepo.streamTutorReply(
                    history = priorHistory,
                    userMessage = trimmed,
                    studentLevel = currentLevel()
                ) { partial ->
                    _tutorMessages.value = _tutorMessages.value.map {
                        if (it.id == modelMsgId) it.copy(text = partial, isStreaming = true) else it
                    }
                }
                if (finalReply.isBlank()) {
                    _tutorMessages.value = _tutorMessages.value.filterNot { it.id == modelMsgId }
                    _tutorError.value = "AI Tutor returned an empty response. Please try again."
                } else {
                    _tutorMessages.value = _tutorMessages.value.map {
                        if (it.id == modelMsgId) it.copy(text = finalReply, isStreaming = false) else it
                    }
                    firestoreRepo.incrementAiUsage(currentUserId)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "Tutor stream timed out", e)
                _tutorMessages.value = _tutorMessages.value.filterNot { it.id == modelMsgId && it.text.isBlank() }
                _tutorError.value = "Tutor response timed out. Please try a shorter question or retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Tutor stream failed", e)
                _tutorMessages.value = _tutorMessages.value.filterNot { it.id == modelMsgId && it.text.isBlank() }
                _tutorError.value = e.localizedMessage ?: "AI Tutor request failed."
            } finally {
                _tutorLoading.value = false
            }
        }
    }

    fun clearTutorConversation() {
        _tutorError.value = null
        _tutorMessages.value = listOf(
            TutorMessage(
                id = "welcome_${System.currentTimeMillis()}",
                role = "model",
                text = "New tutorial session started. What accounting topic or problem shall we work through today?"
            )
        )
    }

    // --- Calculator AI Explanation & Journal Entry ---
    private val _calcAiState = MutableStateFlow<UiState<String>?>(null)
    val calcAiState: StateFlow<UiState<String>?> = _calcAiState.asStateFlow()

    fun clearCalcAi() {
        _calcAiState.value = null
    }

    fun explainCalculationWithAi(result: CalculatorResult, question: String) {
        if (!canUseAi()) return
        viewModelScope.launch {
            _calcAiState.value = UiState.Loading
            try {
                val final = aiRepo.explainCalculation(result, question) { partial ->
                    _calcAiState.value = UiState.Success(partial)
                }
                _calcAiState.value = UiState.Success(final.ifBlank { "No explanation returned." })
                firestoreRepo.incrementAiUsage(currentUserId)
            } catch (e: TimeoutCancellationException) {
                _calcAiState.value = UiState.Error("Explanation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Calculator AI explain failed", e)
                _calcAiState.value = UiState.Error(e.localizedMessage ?: "Failed to explain calculation.")
            }
        }
    }

    fun prepareAiJournalEntry(transaction: String, currency: String) {
        if (transaction.isBlank() || !canUseAi()) return
        viewModelScope.launch {
            _calcAiState.value = UiState.Loading
            try {
                val final = aiRepo.prepareJournalEntry(transaction, currency) { partial ->
                    _calcAiState.value = UiState.Success(partial)
                }
                _calcAiState.value = UiState.Success(final.ifBlank { "No journal entry generated." })
                firestoreRepo.incrementAiUsage(currentUserId)
            } catch (e: TimeoutCancellationException) {
                _calcAiState.value = UiState.Error("Journal entry generation timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Journal entry AI failed", e)
                _calcAiState.value = UiState.Error(e.localizedMessage ?: "Failed to generate journal entry.")
            }
        }
    }

    // --- Exam Practice Centre ---
    private val _examQuestions = MutableStateFlow<List<ExamQuestion>>(emptyList())
    val examQuestions: StateFlow<List<ExamQuestion>> = _examQuestions.asStateFlow()

    private val _examLoading = MutableStateFlow(false)
    val examLoading: StateFlow<Boolean> = _examLoading.asStateFlow()

    private val _examError = MutableStateFlow<String?>(null)
    val examError: StateFlow<String?> = _examError.asStateFlow()

    private val _openGradingFeedback = MutableStateFlow<Map<String, UiState<String>>>(emptyMap())
    val openGradingFeedback: StateFlow<Map<String, UiState<String>>> = _openGradingFeedback.asStateFlow()

    fun loadCuratedPractice(course: String) {
        _examError.value = null
        val lessonQuestions = CourseCurriculumData.allLessons
            .filter { course == "All Courses" || it.category.title == course }
            .take(5)
            .mapIndexed { idx, l ->
                ExamQuestion(
                    id = "lesson_q_${l.id}_$idx",
                    questionType = "MCQ",
                    prompt = l.practiceQuestion,
                    options = l.practiceOptions,
                    correctOptionIndex = l.correctOptionIndex,
                    modelAnswer = l.practiceOptions.getOrElse(l.correctOptionIndex) { "" },
                    explanation = l.practiceExplanation,
                    isAiGenerated = false
                )
            }
        _examQuestions.value = if (lessonQuestions.isNotEmpty()) lessonQuestions else CourseCurriculumData.baselineExamQuestions
    }

    fun generateAiExam(examBody: String, level: String, course: String, topic: String, mode: String, count: Int) {
        if (!canUseAi()) return
        viewModelScope.launch {
            _examLoading.value = true
            _examError.value = null
            _openGradingFeedback.value = emptyMap()
            try {
                val questions = aiRepo.generateExamQuestions(examBody, level, course, topic, mode, count)
                if (questions.isEmpty()) {
                    _examError.value = "No practice questions were generated. Please try again."
                } else {
                    _examQuestions.value = questions
                    firestoreRepo.incrementAiUsage(currentUserId)
                }
            } catch (e: TimeoutCancellationException) {
                _examError.value = "Question generation timed out. Try fewer questions or retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Exam generation failed", e)
                _examError.value = e.localizedMessage ?: "Failed to generate AI practice questions."
            } finally {
                _examLoading.value = false
            }
        }
    }

    fun gradeOpenExamAnswer(question: ExamQuestion, studentAnswer: String) {
        if (studentAnswer.isBlank() || !canUseAi()) return
        viewModelScope.launch {
            _openGradingFeedback.value = _openGradingFeedback.value + (question.id to UiState.Loading)
            try {
                val feedback = aiRepo.gradeOpenAnswer(question.prompt, question.modelAnswer, studentAnswer) { partial ->
                    _openGradingFeedback.value = _openGradingFeedback.value + (question.id to UiState.Success(partial))
                }
                _openGradingFeedback.value = _openGradingFeedback.value + (question.id to UiState.Success(feedback))
                firestoreRepo.incrementAiUsage(currentUserId)
            } catch (e: TimeoutCancellationException) {
                _openGradingFeedback.value = _openGradingFeedback.value + (question.id to UiState.Error("Grading timed out."))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Open grading failed", e)
                _openGradingFeedback.value = _openGradingFeedback.value + (question.id to UiState.Error(e.localizedMessage ?: "Grading failed."))
            }
        }
    }

    fun submitExamAttempt(
        examBody: String,
        level: String,
        course: String,
        topic: String,
        mode: String,
        total: Int,
        correct: Int,
        durationSeconds: Long,
        summary: String
    ) {
        viewModelScope.launch {
            val pct = if (total > 0) ((correct * 100) / total) else 0
            val result = firestoreRepo.recordExamAttempt(
                ExamAttempt(
                    userId = currentUserId,
                    examBody = examBody,
                    level = level,
                    course = course,
                    topic = topic,
                    mode = mode,
                    totalQuestions = total.toLong(),
                    correctCount = correct.toLong(),
                    scorePercent = pct.toLong(),
                    durationSeconds = durationSeconds,
                    feedbackSummary = summary
                )
            )
            if (result.isSuccess) {
                val profile = currentProfile()
                val achievements = profile.achievements.toMutableSet()
                achievements.add("Exam Practice Completed")
                if (pct >= 80) achievements.add("Distinction Scorer (80%+)")
                firestoreRepo.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "studyMinutesToday" to (profile.studyMinutesToday + (durationSeconds / 60).coerceAtLeast(5)).coerceAtMost(1440L),
                        "achievements" to achievements.take(50)
                    )
                )
                _bannerMessage.value = "Exam result saved ($pct%)."
            } else {
                _bannerMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Could not save exam attempt."
            }
        }
    }

    // --- AI Note Generator ---
    private val _noteGenState = MutableStateFlow<UiState<String>?>(null)
    val noteGenState: StateFlow<UiState<String>?> = _noteGenState.asStateFlow()

    private val _flashcardsState = MutableStateFlow<UiState<List<FlashcardItem>>?>(null)
    val flashcardsState: StateFlow<UiState<List<FlashcardItem>>?> = _flashcardsState.asStateFlow()

    fun generateAiNotes(subject: String, topic: String, mode: String) {
        if (topic.isBlank() || !canUseAi()) return
        viewModelScope.launch {
            if (mode == "Flashcards") {
                _flashcardsState.value = UiState.Loading
                _noteGenState.value = null
                try {
                    val cards = aiRepo.generateFlashcards(subject, topic, currentLevel())
                    _flashcardsState.value = UiState.Success(cards)
                    firestoreRepo.incrementAiUsage(currentUserId)
                } catch (e: TimeoutCancellationException) {
                    _flashcardsState.value = UiState.Error("Flashcard generation timed out. Please retry.")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(VM_TAG, "Flashcard generation failed", e)
                    _flashcardsState.value = UiState.Error(e.localizedMessage ?: "Failed to generate flashcards.")
                }
            } else {
                _flashcardsState.value = null
                _noteGenState.value = UiState.Loading
                try {
                    val text = aiRepo.streamNotes(subject, topic, mode, currentLevel()) { partial ->
                        _noteGenState.value = UiState.Success(partial)
                    }
                    _noteGenState.value = UiState.Success(text.ifBlank { "No notes generated." })
                    firestoreRepo.incrementAiUsage(currentUserId)
                } catch (e: TimeoutCancellationException) {
                    _noteGenState.value = UiState.Error("Note generation timed out. Please retry.")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(VM_TAG, "Note generation failed", e)
                    _noteGenState.value = UiState.Error(e.localizedMessage ?: "Failed to generate notes.")
                }
            }
        }
    }

    fun saveGeneratedNote(title: String, subject: String, topic: String, mode: String, content: String) {
        viewModelScope.launch {
            firestoreRepo.saveNote(currentUserId, title, subject, topic, mode, content)
                .onSuccess { _bannerMessage.value = "Note saved to your library." }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to save note." }
        }
    }

    fun deleteSavedNote(noteId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteNote(currentUserId, noteId)
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to delete note." }
        }
    }

    // --- Document & Image Question Solver ---
    private val _solverState = MutableStateFlow<UiState<String>?>(null)
    val solverState: StateFlow<UiState<String>?> = _solverState.asStateFlow()

    fun solveUploadedDocument(bitmaps: List<Bitmap>, instruction: String) {
        if (bitmaps.isEmpty() || !canUseAi()) return
        viewModelScope.launch {
            _solverState.value = UiState.Loading
            try {
                val solution = aiRepo.solveDocumentImages(bitmaps, instruction, currentLevel()) { partial ->
                    _solverState.value = UiState.Success(partial)
                }
                _solverState.value = UiState.Success(solution.ifBlank { "Could not read accounting problem." })
                firestoreRepo.incrementAiUsage(currentUserId)
            } catch (e: TimeoutCancellationException) {
                _solverState.value = UiState.Error("Document analysis timed out. Try a clearer or single-page crop.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Document solver failed", e)
                _solverState.value = UiState.Error(e.localizedMessage ?: "Document analysis failed.")
            }
        }
    }

    // --- Study Planner ---
    private val _studyAdviceState = MutableStateFlow<UiState<String>?>(null)
    val studyAdviceState: StateFlow<UiState<String>?> = _studyAdviceState.asStateFlow()

    fun addStudyPlan(
        title: String,
        subject: String,
        dayOfWeek: String,
        timeSlot: String,
        targetDateLabel: String,
        durationMinutes: Long,
        examMilestone: Boolean
    ) {
        viewModelScope.launch {
            firestoreRepo.addStudyPlan(
                StudyPlanItem(
                    userId = currentUserId,
                    title = title,
                    subject = subject,
                    dayOfWeek = dayOfWeek,
                    timeSlot = timeSlot,
                    targetDateLabel = targetDateLabel,
                    durationMinutes = durationMinutes,
                    examMilestone = examMilestone
                )
            ).onSuccess {
                _bannerMessage.value = if (examMilestone) "Exam date milestone added." else "Study block scheduled."
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Failed to add study plan item."
            }
        }
    }

    fun toggleStudyPlan(planId: String, completed: Boolean) {
        viewModelScope.launch {
            firestoreRepo.toggleStudyPlanCompleted(currentUserId, planId, completed)
        }
    }

    fun deleteStudyPlan(planId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteStudyPlan(currentUserId, planId)
        }
    }

    fun generateRevisionRecommendations() {
        if (!canUseAi()) return
        val profile = currentProfile()
        val attempts = (examAttemptsState.value as? UiState.Success)?.data.orEmpty()
        val plans = (studyPlansState.value as? UiState.Success)?.data.orEmpty()
        val recentScores = attempts.take(5).map { "${it.course} (${it.topic}): ${it.scorePercent}%" }
        val upcomingExams = plans.filter { it.examMilestone && !it.completed }.map { "${it.title} (${it.targetDateLabel})" }

        viewModelScope.launch {
            _studyAdviceState.value = UiState.Loading
            try {
                val advice = aiRepo.generateStudyRecommendations(
                    level = currentLevel(),
                    difficultTopics = profile.difficultTopics,
                    recentExamScores = recentScores,
                    upcomingExams = upcomingExams
                ) { partial ->
                    _studyAdviceState.value = UiState.Success(partial)
                }
                _studyAdviceState.value = UiState.Success(advice)
                firestoreRepo.incrementAiUsage(currentUserId)
            } catch (e: TimeoutCancellationException) {
                _studyAdviceState.value = UiState.Error("Recommendation timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Revision advice failed", e)
                _studyAdviceState.value = UiState.Error(e.localizedMessage ?: "Failed to generate recommendations.")
            }
        }
    }

    // --- Student Community ---
    private val _selectedPostId = MutableStateFlow<String?>(null)
    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedPostRepliesState: StateFlow<UiState<List<CommunityReply>>> =
        _selectedPostId.flatMapLatest { postId ->
            if (postId.isNullOrBlank()) flowOf(emptyList())
            else firestoreRepo.observeReplies(postId)
        }.toUiState("Failed to load discussion replies")

    fun selectCommunityPost(postId: String?) {
        _selectedPostId.value = postId
    }

    fun createCommunityPost(category: String, studyGroup: String, title: String, body: String) {
        val profile = currentProfile()
        val levelLabel = AcademicLevel.entries.firstOrNull { it.name == profile.academicLevel }?.label ?: "Student"
        viewModelScope.launch {
            firestoreRepo.createCommunityPost(
                authorName = profile.displayName,
                authorLevel = levelLabel,
                category = category,
                studyGroup = studyGroup,
                title = title,
                body = body
            ).onSuccess {
                _bannerMessage.value = "Discussion published to community."
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Failed to post discussion."
            }
        }
    }

    fun addCommunityReply(postId: String, body: String) {
        val profile = currentProfile()
        val levelLabel = AcademicLevel.entries.firstOrNull { it.name == profile.academicLevel }?.label ?: "Student"
        viewModelScope.launch {
            firestoreRepo.addReply(postId, profile.displayName, levelLabel, body)
                .onSuccess { _bannerMessage.value = "Reply added." }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to add reply." }
        }
    }

    fun reportCommunityContent(targetType: String, targetId: String, reason: String) {
        viewModelScope.launch {
            firestoreRepo.submitReport(targetType, targetId, reason)
                .onSuccess { _bannerMessage.value = "Report submitted for moderation review." }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to submit report." }
        }
    }

    // --- Administrator Actions ---
    fun publishAdminCourse(subject: String, topic: String, title: String, summary: String, content: String, workedExample: String, level: String) {
        viewModelScope.launch {
            firestoreRepo.adminPublishCourse(subject, topic, title, summary, content, workedExample, level)
                .onSuccess { _bannerMessage.value = "Course lesson published to library." }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Admin publish failed." }
        }
    }

    fun adminToggleCoursePublished(courseId: String, published: Boolean) {
        viewModelScope.launch {
            firestoreRepo.adminSetCoursePublished(courseId, published)
        }
    }

    fun adminTogglePostFlagged(postId: String, flagged: Boolean) {
        viewModelScope.launch {
            firestoreRepo.adminFlagPost(postId, flagged)
        }
    }

    fun adminResolveReport(reportId: String, status: String) {
        viewModelScope.launch {
            firestoreRepo.adminResolveReport(reportId, status)
        }
    }

    fun adminSetUserPlan(targetUid: String, tier: PlanTier) {
        viewModelScope.launch {
            firestoreRepo.adminUpdateStudentTier(targetUid, tier)
        }
    }
}
