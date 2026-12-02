package com.example.firebase

import android.util.Log
import com.example.model.BrainTopic
import com.example.model.DifficultyLevel
import com.example.model.GameMode
import com.example.model.MistakeRecord
import com.example.model.Question
import com.example.model.TopicStat
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiTutorRepository"
private const val AI_MODEL_NAME = "gemini-3.8-flash"
private const val AI_TIMEOUT_MS = 60_000L

class AiTutorRepository {

    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = AI_MODEL_NAME,
            systemInstruction = content {
                text(
                    "You are QuantIQ AI Tutor, a friendly, encouraging, and crystal-clear mathematics teacher " +
                        "for students preparing for quantitative reasoning and competitive exams. " +
                        "Explain concepts simply, show step-by-step reasoning, give gentle hints without spoiling " +
                        "the answer when asked for a hint, and highlight useful formulas. Keep responses concise and well-structured."
                )
            }
        )
    }

    private val questionSchema = Schema.obj(
        properties = mapOf(
            "question" to Schema.string(description = "Clear quantitative reasoning problem statement with exact numbers."),
            "topic" to Schema.string(description = "One of: Numerical Ability, Logical Reasoning, Percentage, Ratio & Proportion, Data Interpretation, Problem Solving, Mental Mathematics."),
            "difficulty" to Schema.enumeration(
                values = listOf("Beginner", "Intermediate", "Advanced", "Expert"),
                description = "Difficulty level"
            ),
            "options" to Schema.array(
                items = Schema.string(),
                description = "Exactly 4 distinct short answer options."
            ),
            "correct_answer" to Schema.string(description = "Must match one of the 4 strings in options verbatim."),
            "explanation" to Schema.string(description = "Concise explanation verifying why correct_answer is mathematically right."),
            "hint" to Schema.string(description = "Helpful hint that guides thinking without revealing the answer."),
            "solution_steps" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 clear step-by-step mathematical solution steps."
            )
        )
    )

    private val structuredQuestionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = AI_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = questionSchema
            },
            systemInstruction = content {
                text(
                    "You are a precision mathematics problem author. Generate unambiguous quantitative reasoning questions " +
                        "with exactly ONE mathematically verified correct option among 4 distinct options. " +
                        "Double-check every arithmetic step before returning JSON."
                )
            }
        )
    }

    fun streamTutorResponse(
        history: List<Pair<String, String>>,
        userMessage: String
    ): Flow<String> = flow {
        val chatHistory = history.takeLast(10).map { (role, msg) ->
            content(role) { text(msg) }
        }
        val chat = chatModel.startChat(history = chatHistory)
        val accumulated = StringBuilder()
        withTimeout(AI_TIMEOUT_MS) {
            chat.sendMessageStream(userMessage).collect { chunk ->
                val part = chunk.text.orEmpty()
                if (part.isNotEmpty()) {
                    accumulated.append(part)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("AI Tutor returned an empty response.")
        }
    }

    suspend fun generateAdaptiveRecommendation(
        topicStats: List<TopicStat>,
        recentMistakes: List<MistakeRecord>
    ): Result<String> {
        return try {
            val statsSummary = if (topicStats.isEmpty()) {
                "No sessions played yet."
            } else {
                topicStats.joinToString("; ") {
                    "${it.topic.displayName}: ${it.accuracyPercent}% accuracy (${it.difficultyLevel.label}, ${it.answered} answered)"
                }
            }
            val mistakeSummary = if (recentMistakes.isEmpty()) {
                "None recorded yet."
            } else {
                recentMistakes.take(5).joinToString(" | ") {
                    "${it.topic}: answered '${it.userAnswer}' instead of '${it.correctAnswer}'"
                }
            }
            val prompt = """
                Analyze this student's QuantIQ performance and give a friendly 3-sentence personalized study recommendation:
                Topic Stats: $statsSummary
                Recent Mistakes: $mistakeSummary
                Include: (1) recurring pattern or weak area noticed, (2) one specific formula or tip, and (3) which mode to practice next.
            """.trimIndent()

            val response = withTimeout(AI_TIMEOUT_MS) {
                chatModel.generateContent(prompt)
            }
            val text = response.text?.trim()
            if (text.isNullOrBlank()) {
                Result.failure(IllegalStateException("AI returned an empty recommendation."))
            } else {
                Result.success(text)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Recommendation timed out", e)
            Result.failure(Exception("AI recommendation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate adaptive recommendation", e)
            Result.failure(e)
        }
    }

    suspend fun generateVerifiedQuestion(
        mode: GameMode,
        difficulty: DifficultyLevel,
        referenceQuestionPrompt: String? = null
    ): Result<Question> {
        return try {
            val prompt = buildString {
                append("Create 1 new ${difficulty.label}-level quantitative reasoning question for mode '${mode.title}' (topic: '${mode.defaultTopic.displayName}'). ")
                if (mode == GameMode.NUMBER_SEQUENCE) {
                    append(
                        "STRICT REQUIREMENT: Generate ONLY a pure numerical sequence pattern question showing at least 4 comma-separated numbers and '?' " +
                            "(for example: 'Find the next number in the sequence:\\n3, 7, 15, 31, 63, ?'). " +
                            "Do NOT write word problems, stories, or sentence-based analytical questions. "
                    )
                }
                if (!referenceQuestionPrompt.isNullOrBlank()) {
                    append("Make it a similar practice problem with different numbers to: \"$referenceQuestionPrompt\". ")
                }
                append("Ensure exactly 4 distinct options, and verify the arithmetic so 'correct_answer' matches one option verbatim.")
            }

            val response = withTimeout(AI_TIMEOUT_MS) {
                structuredQuestionModel.generateContent(prompt)
            }
            val rawJson = response.text
                ?: return Result.failure(IllegalStateException("Model returned empty JSON response."))

            val parsed = parseAndVerifyQuestion(rawJson, mode, difficulty)
                ?: return Result.failure(IllegalStateException("Generated question failed mathematical/structural verification."))

            Result.success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Structured question generation timed out", e)
            Result.failure(Exception("Question generation timed out after 60s."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate verified question", e)
            Result.failure(e)
        }
    }

    internal fun parseAndVerifyQuestion(
        jsonString: String,
        mode: GameMode,
        fallbackDifficulty: DifficultyLevel
    ): Question? {
        return try {
            val json = JSONObject(jsonString)
            val questionText = json.optString("question", "").trim()
            val topicRaw = json.optString("topic", mode.defaultTopic.displayName).trim()
            val diffRaw = json.optString("difficulty", fallbackDifficulty.label).trim()
            val optionsArray = json.optJSONArray("options") ?: return null
            val correctAnswer = json.optString("correct_answer", "").trim()
            val explanation = json.optString("explanation", "").trim()
            val hint = json.optString("hint", "").trim()
            val stepsArray = json.optJSONArray("solution_steps")

            val options = (0 until optionsArray.length())
                .map { optionsArray.optString(it, "").trim() }
                .filter { it.isNotEmpty() }

            // Strict verification: 4 distinct non-empty options, exact match for correct_answer, non-empty explanation
            if (questionText.length < 8) return null
            if (mode == GameMode.NUMBER_SEQUENCE && !isPureNumberSequencePrompt(questionText)) return null
            if (options.size != 4 || options.distinct().size != 4) return null
            val correctIdx = options.indexOfFirst { it.equals(correctAnswer, ignoreCase = true) }
            if (correctIdx !in 0..3) return null
            if (explanation.isBlank()) return null

            val steps = if (stepsArray != null) {
                (0 until stepsArray.length()).map { stepsArray.optString(it, "").trim() }.filter { it.isNotEmpty() }
            } else {
                listOf(explanation)
            }

            val resolvedTopic = BrainTopic.entries.firstOrNull {
                it.displayName.equals(topicRaw, ignoreCase = true) || it.id.equals(topicRaw, ignoreCase = true)
            } ?: mode.defaultTopic

            val resolvedDifficulty = DifficultyLevel.fromName(diffRaw)

            Question(
                id = "ai_${System.nanoTime()}",
                mode = mode,
                topic = resolvedTopic,
                difficulty = resolvedDifficulty,
                prompt = questionText,
                options = options,
                correctIndex = correctIdx,
                explanation = explanation,
                hint = hint.ifBlank { "Break the problem down step by step." },
                solutionSteps = steps.ifEmpty { listOf(explanation) },
                isAiGenerated = true
            )
        } catch (e: Exception) {
            Log.e(TAG, "Malformed JSON from Gemini", e)
            null
        }
    }

    internal fun isPureNumberSequencePrompt(questionText: String): Boolean {
        val trimmed = questionText.trim()
        if (trimmed.length > 140 || !trimmed.contains('?')) return false
        val sequencePattern = Regex("""-?\d+(?:\.\d+)?(?:\s*,\s*(?:-?\d+(?:\.\d+)?|\?)){3,}""")
        return sequencePattern.containsMatchIn(trimmed)
    }
}
