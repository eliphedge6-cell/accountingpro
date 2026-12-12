package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AcademicLevel
import com.example.model.CalculatorResult
import com.example.model.ExamQuestion
import com.example.model.FlashcardItem
import com.example.model.TutorMessage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "AiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiRepository {

    private val lecturerSystemInstruction = content {
        text(
            "You are AccountPro AI, a warm, authoritative accounting lecturer and professional tutor " +
                "experienced in Secondary/WAEC, University, Polytechnic, College of Education, ICAN, and ACCA syllabi. " +
                "Never simply state a final figure or answer without explaining the accounting reasoning, " +
                "double-entry logic, relevant IFRS/IAS or Nigerian tax principle, and step-by-step working. " +
                "Use everyday analogies when simplifying difficult topics. Never invent missing figures—if a user omits a required input, state clearly what is missing."
        )
    }

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = lecturerSystemInstruction
        )

    private val primaryTextModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackTextModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val flashcardSchema = Schema.obj(
        properties = mapOf(
            "cards" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "front" to Schema.string(description = "Question or accounting term on card front"),
                        "back" to Schema.string(description = "Clear answer, rule, or journal entry"),
                        "hint" to Schema.string(description = "Short memory cue or standard reference")
                    ),
                    optionalProperties = listOf("hint")
                ),
                description = "List of 6 to 8 accounting flashcards"
            )
        )
    )

    private fun flashcardConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = flashcardSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryFlashcardModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = flashcardConfig(ThinkingLevel.LOW),
            systemInstruction = lecturerSystemInstruction
        )
    }

    private val fallbackFlashcardModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = flashcardConfig(ThinkingLevel.MINIMAL),
            systemInstruction = lecturerSystemInstruction
        )
    }

    private val examSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionType" to Schema.enumeration(
                            values = listOf("MCQ", "THEORY", "CALCULATION"),
                            description = "Type of exam question"
                        ),
                        "prompt" to Schema.string(description = "Full question stem with exact given data"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Four answer options for MCQ, or empty array for THEORY/CALCULATION"
                        ),
                        "correctOptionIndex" to Schema.integer(description = "0-based index of the correct MCQ option (0 for non-MCQ)"),
                        "modelAnswer" to Schema.string(description = "Concise authoritative answer or marking scheme"),
                        "explanation" to Schema.string(description = "Step-by-step lecturer explanation and standard reference")
                    )
                ),
                description = "Exam practice questions"
            )
        )
    )

    private fun examConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = examSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryExamModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = examConfig(ThinkingLevel.LOW),
            systemInstruction = lecturerSystemInstruction
        )
    }

    private val fallbackExamModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = examConfig(ThinkingLevel.MINIMAL),
            systemInstruction = lecturerSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryTextModel,
        fallback: GenerativeModel = fallbackTextModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(AI_TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTutorReply(
        history: List<TutorMessage>,
        userMessage: String,
        studentLevel: AcademicLevel,
        onDelta: (String) -> Unit
    ): String {
        val chatHistory: List<Content> = history
            .filter { it.text.isNotBlank() && !it.isStreaming }
            .takeLast(12)
            .map { msg ->
                content(role = if (msg.role == "user") "user" else "model") {
                    text(msg.text)
                }
            }
        val contextualPrompt = "[Student Level: ${studentLevel.label}]\n$userMessage"
        return runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(contextualPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onDelta(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun streamNotes(
        subject: String,
        topic: String,
        mode: String,
        studentLevel: AcademicLevel,
        onDelta: (String) -> Unit
    ): String {
        val prompt = buildString {
            appendLine("Generate $mode for an accounting student at level: ${studentLevel.label}.")
            appendLine("Subject: $subject")
            appendLine("Topic: $topic")
            appendLine("Structure clearly with:")
            appendLine("1. Core Definition & Purpose")
            appendLine("2. Key Principles / Relevant IFRS or Tax Rules")
            appendLine("3. Everyday Real-Life Analogy")
            appendLine("4. Worked Accounting Example (showing Debit/Credit or step-by-step numbers)")
            appendLine("5. Common Exam Traps & Quick Revision Checklist")
        }
        return streamTextPrompt(prompt, onDelta)
    }

    suspend fun generateFlashcards(
        subject: String,
        topic: String,
        studentLevel: AcademicLevel
    ): List<FlashcardItem> {
        val prompt = "Create 6 high-yield accounting study flashcards for ${studentLevel.label} students on '$topic' under '$subject'. Focus on definitions, journal entries, formulas, and exam rules."
        val jsonText = runWithFallback(primaryFlashcardModel, fallbackFlashcardModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("cards")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            FlashcardItem(
                front = obj.getString("front"),
                back = obj.getString("back"),
                hint = obj.optString("hint", "")
            )
        }
    }

    suspend fun generateExamQuestions(
        examBody: String,
        level: String,
        course: String,
        topic: String,
        mode: String,
        count: Int
    ): List<ExamQuestion> {
        val modeInstruction = when (mode) {
            "Multiple Choice" -> "All $count questions MUST be questionType='MCQ' with 4 distinct options."
            "Theory" -> "All $count questions MUST be questionType='THEORY' with empty options array and a detailed marking scheme in modelAnswer."
            "Calculation" -> "All $count questions MUST be questionType='CALCULATION' with realistic exact figures, empty options array, and step-by-step working in modelAnswer and explanation."
            else -> "Include a balanced mix of MCQ, THEORY, and CALCULATION questions totaling $count questions."
        }
        val prompt = """
            Generate $count original AI practice questions (NEVER claim they are official past exam papers) modeled after:
            Exam Body / Institution: $examBody
            Academic Level: $level
            Course: $course
            Topic Focus: $topic
            $modeInstruction
            Ensure every calculation is mathematically verified and every MCQ has exactly 4 options and a valid correctOptionIndex (0..3).
        """.trimIndent()

        val jsonText = runWithFallback(primaryExamModel, fallbackExamModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("questions")
        return (0 until arr.length()).mapIndexed { idx, _ ->
            val obj = arr.getJSONObject(idx)
            val optsArr = obj.optJSONArray("options")
            val opts = if (optsArr != null) {
                (0 until optsArr.length()).map { optsArr.getString(it) }
            } else emptyList()
            ExamQuestion(
                id = "ai_q_${idx + 1}",
                questionType = obj.optString("questionType", "MCQ"),
                prompt = obj.getString("prompt"),
                options = opts,
                correctOptionIndex = obj.optInt("correctOptionIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
                modelAnswer = obj.optString("modelAnswer", ""),
                explanation = obj.optString("explanation", ""),
                isAiGenerated = true
            )
        }
    }

    suspend fun gradeOpenAnswer(
        questionPrompt: String,
        modelAnswer: String,
        studentAnswer: String,
        onDelta: (String) -> Unit
    ): String {
        val prompt = """
            Act as an accounting examiner grading a student's written answer.
            Question: $questionPrompt
            Reference Marking Guide: $modelAnswer
            Student Answer: $studentAnswer
            Provide:
            1. Estimated Score out of 10 with justification
            2. What the student got right
            3. Missing points or accounting misconceptions corrected clearly
            4. How to phrase the answer for full exam marks.
        """.trimIndent()
        return streamTextPrompt(prompt, onDelta)
    }

    suspend fun explainCalculation(
        calcResult: CalculatorResult,
        studentFollowUp: String,
        onDelta: (String) -> Unit
    ): String {
        val prompt = """
            Explain this verified accounting calculation clearly to a student. Do NOT change or invent any numbers—use ONLY the verified given values and result below:
            Calculation: ${calcResult.title}
            Given: ${calcResult.givenInformation.joinToString("; ")}
            Formula: ${calcResult.formula}
            Step-by-step: ${calcResult.stepByStep.joinToString(" | ")}
            Final Answer: ${calcResult.finalAnswer}
            Student Question: $studentFollowUp
        """.trimIndent()
        return streamTextPrompt(prompt, onDelta)
    }

    suspend fun prepareJournalEntry(
        transactionDescription: String,
        currencySymbol: String,
        onDelta: (String) -> Unit
    ): String {
        val prompt = """
            Prepare the exact accounting journal entry for this transaction using currency $currencySymbol.
            Transaction: $transactionDescription
            Strictly follow this structure:
            1. Given Information (extracted strictly from the transaction—do not invent amounts if missing; if an amount is missing, state what is needed)
            2. Double-Entry Rule / Formula (Which account increases/decreases and why: Asset/Liability/Equity/Income/Expense)
            3. Journal Entry Table (Account Name | Dr | Cr)
            4. Narration
            5. Step-by-Step Lecturer Explanation.
        """.trimIndent()
        return streamTextPrompt(prompt, onDelta)
    }

    suspend fun solveDocumentImages(
        images: List<Bitmap>,
        userInstruction: String,
        studentLevel: AcademicLevel,
        onDelta: (String) -> Unit
    ): String {
        val promptContent = content {
            images.forEach { bmp -> image(bmp) }
            text(
                """
                Student Level: ${studentLevel.label}
                Task: Read the uploaded accounting document/problem image(s) carefully.
                Additional student note: ${userInstruction.ifBlank { "Identify every accounting problem shown and solve step-by-step." }}
                Provide:
                1. Problem Identified (transcribe key figures faithfully without inventing numbers)
                2. Relevant Accounting Concept / Standard / Tax Rule
                3. Step-by-Step Working (with T-accounts, journal entries, or schedules as needed)
                4. Final Answer & Clear Lecturer Explanation.
                """.trimIndent()
            )
        }
        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onDelta(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateStudyRecommendations(
        level: AcademicLevel,
        difficultTopics: List<String>,
        recentExamScores: List<String>,
        upcomingExams: List<String>,
        onDelta: (String) -> Unit
    ): String {
        val prompt = """
            Create a focused, actionable 7-day revision recommendation for an accounting student.
            Academic Level: ${level.label}
            Difficult Topics Marked: ${difficultTopics.ifEmpty { listOf("None marked yet") }.joinToString(", ")}
            Recent Exam Performance: ${recentExamScores.ifEmpty { listOf("No exams logged yet") }.joinToString("; ")}
            Upcoming Exams: ${upcomingExams.ifEmpty { listOf("General term revision") }.joinToString("; ")}
            Give 3 concrete priority topics, exact daily study block suggestions, and one targeted exam technique tip.
        """.trimIndent()
        return streamTextPrompt(prompt, onDelta)
    }

    private suspend fun streamTextPrompt(prompt: String, onDelta: (String) -> Unit): String {
        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onDelta(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
