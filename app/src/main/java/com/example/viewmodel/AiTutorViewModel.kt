package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.QuestionRepository
import com.example.firebase.AiTutorRepository
import com.example.model.DifficultyLevel
import com.example.model.GameMode
import com.example.model.MistakeRecord
import com.example.model.Question
import com.example.model.TopicStat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TutorChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val practiceQuestion: Question? = null,
    val isError: Boolean = false
)

class AiTutorViewModel(
    private val aiTutorRepository: AiTutorRepository
) : ViewModel() {

    private val _messages = MutableStateFlow(
        listOf(
            TutorChatMessage(
                id = "welcome",
                isFromUser = false,
                text = "Hi! I'm your QuantIQ AI Tutor. Ask me to explain a missed question, give a gentle hint, break down a math formula, analyze your recurring mistakes, or generate a custom practice question!"
            )
        )
    )
    val messages: StateFlow<List<TutorChatMessage>> = _messages.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _practiceSelection = MutableStateFlow<Map<String, Int>>(emptyMap())
    val practiceSelection: StateFlow<Map<String, Int>> = _practiceSelection.asStateFlow()

    fun sendPrompt(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isBusy.value) return

        val historyPairs = _messages.value
            .filter { !it.isError && it.id != "welcome" }
            .map { (if (it.isFromUser) "user" else "model") to it.text }

        val userMsg = TutorChatMessage(
            id = "u_${System.nanoTime()}",
            isFromUser = true,
            text = trimmed
        )
        val botId = "m_${System.nanoTime()}"
        val placeholderBot = TutorChatMessage(
            id = botId,
            isFromUser = false,
            text = "Thinking...",
            isStreaming = true
        )

        _messages.update { it + userMsg + placeholderBot }
        _isBusy.value = true

        viewModelScope.launch {
            try {
                aiTutorRepository.streamTutorResponse(historyPairs, trimmed).collect { accumulated ->
                    _messages.update { list ->
                        list.map { msg ->
                            if (msg.id == botId) msg.copy(text = accumulated, isStreaming = true) else msg
                        }
                    }
                }
                _messages.update { list ->
                    list.map { msg ->
                        if (msg.id == botId) msg.copy(isStreaming = false) else msg
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor stream failed", e)
                val errText = e.localizedMessage ?: "Unable to reach AI Tutor right now. Check your connection or App Check setup."
                _messages.update { list ->
                    list.map { msg ->
                        if (msg.id == botId) {
                            msg.copy(
                                text = "Error: $errText",
                                isStreaming = false,
                                isError = true
                            )
                        } else msg
                    }
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun explainMistake(mistake: MistakeRecord) {
        val prompt = """
            Please explain my incorrect answer in simple language and show step-by-step reasoning:
            Question: ${mistake.questionText}
            My Answer: ${mistake.userAnswer}
            Correct Answer: ${mistake.correctAnswer}
            Also share one quick trick so I don't repeat this mistake.
        """.trimIndent()
        sendPrompt(prompt)
    }

    fun explainQuestionFromGame(question: Question, selectedAnswer: String?) {
        val prompt = buildString {
            append("Help me understand this ${question.topic.displayName} question step by step:\n")
            append("\"${question.prompt}\"\n")
            if (selectedAnswer != null) {
                append("I chose \"$selectedAnswer\", while the answer is \"${question.correctAnswer}\". ")
            }
            append("Explain why simply and give a similar mental shortcut.")
        }
        sendPrompt(prompt)
    }

    fun askHintWithoutSpoiling(questionText: String) {
        sendPrompt("Give me a helpful hint for this problem WITHOUT revealing the final answer yet:\n$questionText")
    }

    fun diagnoseRecurringMistakes(stats: List<TopicStat>, mistakes: List<MistakeRecord>) {
        val statsLine = if (stats.isEmpty()) "No topic stats yet." else stats.joinToString("; ") {
            "${it.topic.displayName}: ${it.accuracyPercent}% (${it.difficultyLevel.label})"
        }
        val mistakesLine = if (mistakes.isEmpty()) "No recorded mistakes yet." else mistakes.take(8).joinToString("\n") {
            "- [${it.topic}] Q: ${it.questionText.take(100)} | Chose: ${it.userAnswer} | Correct: ${it.correctAnswer}"
        }
        sendPrompt(
            "Act as my friendly math coach. Review my stats and recent mistakes to identify recurring error patterns and recommend specific topics to practice next:\n" +
                "Stats: $statsLine\nRecent Mistakes:\n$mistakesLine"
        )
    }

    fun generatePracticeQuestion(mode: GameMode, difficulty: DifficultyLevel, referencePrompt: String? = null) {
        if (_isBusy.value) return
        val userMsg = TutorChatMessage(
            id = "u_${System.nanoTime()}",
            isFromUser = true,
            text = "Generate a ${difficulty.label} ${mode.title} practice question!"
        )
        val botId = "m_${System.nanoTime()}"
        _messages.update {
            it + userMsg + TutorChatMessage(
                id = botId,
                isFromUser = false,
                text = "Crafting and verifying a custom ${difficulty.label} problem...",
                isStreaming = true
            )
        }
        _isBusy.value = true

        viewModelScope.launch {
            val res = aiTutorRepository.generateVerifiedQuestion(mode, difficulty, referencePrompt)
            res.onSuccess { generated ->
                _messages.update { list ->
                    list.map { msg ->
                        if (msg.id == botId) {
                            msg.copy(
                                text = "Here is a verified ${generated.difficulty.label} ${generated.topic.displayName} question. Try solving it below!",
                                isStreaming = false,
                                practiceQuestion = generated
                            )
                        } else msg
                    }
                }
            }.onFailure { e ->
                // Graceful fallback to built-in question bank while surfacing notice transparently
                val fallback = QuestionRepository.getSessionQuestions(mode, difficulty, count = 1).firstOrNull()
                _messages.update { list ->
                    list.map { msg ->
                        if (msg.id == botId) {
                            msg.copy(
                                text = "Gemini AI was unavailable (${e.localizedMessage ?: "network/App Check error"}), so I pulled a verified question from the QuantIQ bank instead:",
                                isStreaming = false,
                                practiceQuestion = fallback
                            )
                        } else msg
                    }
                }
            }
            _isBusy.value = false
        }
    }

    fun selectPracticeAnswer(questionId: String, optionIndex: Int) {
        _practiceSelection.update { current ->
            if (questionId in current) current else current + (questionId to optionIndex)
        }
    }

    private companion object {
        const val TAG = "AiTutorVM"
    }
}
