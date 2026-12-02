package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdaptiveEngine
import com.example.data.QuestionRepository
import com.example.data.SoundEffectsPlayer
import com.example.firebase.AiTutorRepository
import com.example.firebase.QuantIQRepository
import com.example.model.DifficultyLevel
import com.example.model.GameMode
import com.example.model.GameSessionRecord
import com.example.model.GameSessionResult
import com.example.model.LeaderboardEntry
import com.example.model.MistakeRecord
import com.example.model.Question
import com.example.model.QuestionAttempt
import com.example.model.TopicStat
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface GameplayPhase {
    data object Idle : GameplayPhase
    data class Instructions(
        val mode: GameMode,
        val difficulty: DifficultyLevel,
        val isDailyChallenge: Boolean,
        val includeAiQuestions: Boolean = false,
        val isPreparing: Boolean = false
    ) : GameplayPhase

    data class Playing(
        val mode: GameMode,
        val difficulty: DifficultyLevel,
        val isDailyChallenge: Boolean,
        val questions: List<Question>,
        val currentIndex: Int,
        val remainingSeconds: Int,
        val totalSeconds: Int,
        val selectedOptionIndex: Int?,
        val isSubmitted: Boolean,
        val showHint: Boolean,
        val currentStreak: Int,
        val totalScore: Int,
        val attempts: List<QuestionAttempt>,
        val questionStartTimeMs: Long
    ) : GameplayPhase {
        val currentQuestion: Question get() = questions[currentIndex]
    }

    data class Results(
        val result: GameSessionResult,
        val isSaving: Boolean,
        val saveError: String? = null
    ) : GameplayPhase
}

class QuantIQViewModel(
    private val repository: QuantIQRepository,
    private val aiTutorRepository: AiTutorRepository,
    private val soundPlayer: SoundEffectsPlayer,
    private val currentUserId: String,
    defaultDisplayName: String
) : ViewModel() {

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _gameplayPhase = MutableStateFlow<GameplayPhase>(GameplayPhase.Idle)
    val gameplayPhase: StateFlow<GameplayPhase> = _gameplayPhase.asStateFlow()

    private val _aiRecommendationState = MutableStateFlow<UiState<String>>(UiState.Loading)
    val aiRecommendationState: StateFlow<UiState<String>> = _aiRecommendationState.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            if (profile != null) UiState.Success(profile) else UiState.Loading
        }
        .catch { error ->
            emit(unwrapStreamError(error, "Failed to load player profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val topicStatsState: StateFlow<UiState<List<TopicStat>>> = repository.observeTopicStats(currentUserId)
        .map<List<TopicStat>, UiState<List<TopicStat>>> { UiState.Success(it) }
        .catch { error ->
            emit(unwrapStreamError(error, "Failed to load topic stats"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val sessionsState: StateFlow<UiState<List<GameSessionRecord>>> = repository.observeRecentSessions(currentUserId)
        .map<List<GameSessionRecord>, UiState<List<GameSessionRecord>>> { UiState.Success(it) }
        .catch { error ->
            emit(unwrapStreamError(error, "Failed to load session history"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val mistakesState: StateFlow<UiState<List<MistakeRecord>>> = repository.observeRecentMistakes(currentUserId)
        .map<List<MistakeRecord>, UiState<List<MistakeRecord>>> { UiState.Success(it) }
        .catch { error ->
            emit(unwrapStreamError(error, "Failed to load recent mistakes"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observeLeaderboard()
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            emit(unwrapStreamError(error, "Failed to load leaderboard"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            val res = repository.ensureProfileInitialized(currentUserId, defaultDisplayName)
            res.onFailure { e ->
                _actionMessage.value = e.localizedMessage ?: "Failed to initialize profile."
            }
        }
        refreshAiRecommendation()
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun getAdaptiveDifficultyFor(mode: GameMode): DifficultyLevel {
        val stats = (topicStatsState.value as? UiState.Success)?.data.orEmpty()
        return stats.firstOrNull { it.topic == mode.defaultTopic }?.difficultyLevel
            ?: DifficultyLevel.BEGINNER
    }

    fun openGameInstructions(mode: GameMode, difficulty: DifficultyLevel? = null, isDailyChallenge: Boolean = false) {
        timerJob?.cancel()
        val chosenDifficulty = difficulty ?: getAdaptiveDifficultyFor(mode)
        _gameplayPhase.value = GameplayPhase.Instructions(
            mode = mode,
            difficulty = chosenDifficulty,
            isDailyChallenge = isDailyChallenge
        )
    }

    fun updateInstructionDifficulty(difficulty: DifficultyLevel) {
        val current = _gameplayPhase.value as? GameplayPhase.Instructions ?: return
        _gameplayPhase.value = current.copy(difficulty = difficulty)
    }

    fun toggleIncludeAiQuestions(include: Boolean) {
        val current = _gameplayPhase.value as? GameplayPhase.Instructions ?: return
        _gameplayPhase.value = current.copy(includeAiQuestions = include)
    }

    fun startGameplay() {
        val inst = _gameplayPhase.value as? GameplayPhase.Instructions ?: return
        viewModelScope.launch {
            _gameplayPhase.value = inst.copy(isPreparing = true)
            val aiQuestions = mutableListOf<Question>()
            if (inst.includeAiQuestions) {
                val aiRes = aiTutorRepository.generateVerifiedQuestion(inst.mode, inst.difficulty)
                aiRes.onSuccess { aiQuestions.add(it) }
                aiRes.onFailure {
                    _actionMessage.value = "AI question unavailable right now; using curated QuantIQ bank."
                }
            }
            val questions = if (inst.isDailyChallenge) {
                QuestionRepository.getDailyChallengeQuestions(inst.difficulty)
            } else {
                QuestionRepository.getSessionQuestions(
                    mode = inst.mode,
                    difficulty = inst.difficulty,
                    count = inst.mode.questionCount,
                    aiBonusQuestions = aiQuestions
                )
            }
            if (questions.isEmpty()) {
                _actionMessage.value = "No questions available for this mode."
                _gameplayPhase.value = GameplayPhase.Idle
                return@launch
            }
            val sec = inst.mode.timePerQuestionSec
            _gameplayPhase.value = GameplayPhase.Playing(
                mode = inst.mode,
                difficulty = inst.difficulty,
                isDailyChallenge = inst.isDailyChallenge,
                questions = questions,
                currentIndex = 0,
                remainingSeconds = sec,
                totalSeconds = sec,
                selectedOptionIndex = null,
                isSubmitted = false,
                showHint = false,
                currentStreak = 0,
                totalScore = 0,
                attempts = emptyList(),
                questionStartTimeMs = System.currentTimeMillis()
            )
            startQuestionTimer()
        }
    }

    fun toggleHint() {
        val playing = _gameplayPhase.value as? GameplayPhase.Playing ?: return
        if (!playing.isSubmitted) {
            _gameplayPhase.value = playing.copy(showHint = !playing.showHint)
        }
    }

    fun selectAnswer(optionIndex: Int) {
        val playing = _gameplayPhase.value as? GameplayPhase.Playing ?: return
        if (playing.isSubmitted) return
        timerJob?.cancel()

        val elapsed = (System.currentTimeMillis() - playing.questionStartTimeMs)
            .coerceIn(300L, playing.totalSeconds * 1000L)
        val q = playing.currentQuestion
        val isCorrect = optionIndex == q.correctIndex
        val nextStreak = if (isCorrect) playing.currentStreak + 1 else 0
        val earned = AdaptiveEngine.calculateQuestionPoints(
            difficulty = q.difficulty,
            timeLimitSec = playing.totalSeconds,
            responseTimeMs = elapsed,
            currentStreak = nextStreak,
            isCorrect = isCorrect
        )
        if (isCorrect) soundPlayer.playCorrect() else soundPlayer.playWrong()

        val attempt = QuestionAttempt(
            question = q,
            selectedIndex = optionIndex,
            isCorrect = isCorrect,
            responseTimeMs = elapsed,
            pointsEarned = earned
        )

        _gameplayPhase.value = playing.copy(
            selectedOptionIndex = optionIndex,
            isSubmitted = true,
            currentStreak = nextStreak,
            totalScore = playing.totalScore + earned,
            attempts = playing.attempts + attempt
        )
    }

    fun nextQuestion() {
        val playing = _gameplayPhase.value as? GameplayPhase.Playing ?: return
        if (!playing.isSubmitted) return

        val nextIdx = playing.currentIndex + 1
        if (nextIdx >= playing.questions.size) {
            finishSession(playing)
        } else {
            val sec = playing.mode.timePerQuestionSec
            _gameplayPhase.value = playing.copy(
                currentIndex = nextIdx,
                remainingSeconds = sec,
                totalSeconds = sec,
                selectedOptionIndex = null,
                isSubmitted = false,
                showHint = false,
                questionStartTimeMs = System.currentTimeMillis()
            )
            startQuestionTimer()
        }
    }

    fun exitGameplay() {
        timerJob?.cancel()
        _gameplayPhase.value = GameplayPhase.Idle
    }

    private fun startQuestionTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val playing = _gameplayPhase.value as? GameplayPhase.Playing ?: break
                if (playing.isSubmitted) break
                val nextSec = playing.remainingSeconds - 1
                if (nextSec <= 0) {
                    handleTimeout(playing)
                    break
                } else {
                    _gameplayPhase.value = playing.copy(remainingSeconds = nextSec)
                }
            }
        }
    }

    private fun handleTimeout(playing: GameplayPhase.Playing) {
        soundPlayer.playWrong()
        val attempt = QuestionAttempt(
            question = playing.currentQuestion,
            selectedIndex = null,
            isCorrect = false,
            responseTimeMs = playing.totalSeconds * 1000L,
            pointsEarned = 0
        )
        _gameplayPhase.value = playing.copy(
            remainingSeconds = 0,
            selectedOptionIndex = null,
            isSubmitted = true,
            currentStreak = 0,
            attempts = playing.attempts + attempt
        )
    }

    private fun finishSession(playing: GameplayPhase.Playing) {
        timerJob?.cancel()
        soundPlayer.playComplete()
        val currentProfile = (profileState.value as? UiState.Success)?.data
            ?: UserProfile(userId = currentUserId)
        val existingStats = (topicStatsState.value as? UiState.Success)?.data.orEmpty()
        val todayIso = AdaptiveEngine.todayIsoString()

        val result = AdaptiveEngine.buildSessionResult(
            mode = playing.mode,
            difficulty = playing.difficulty,
            isDailyChallenge = playing.isDailyChallenge,
            attempts = playing.attempts,
            profile = currentProfile,
            todayIso = todayIso
        )

        _gameplayPhase.value = GameplayPhase.Results(result = result, isSaving = true)
        viewModelScope.launch {
            val saveRes = repository.recordGameCompletion(
                userId = currentUserId,
                currentProfile = currentProfile,
                existingTopicStats = existingStats,
                result = result
            )
            _gameplayPhase.update { phase ->
                if (phase is GameplayPhase.Results) {
                    phase.copy(
                        isSaving = false,
                        saveError = saveRes.exceptionOrNull()?.localizedMessage
                    )
                } else phase
            }
            refreshAiRecommendation()
        }
    }

    fun updateProfileIdentity(username: String, avatarId: String) {
        val currentProfile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.updateProfileIdentity(currentUserId, username, avatarId, currentProfile)
            res.onSuccess {
                _actionMessage.value = "Profile updated!"
            }.onFailure { e ->
                _actionMessage.value = e.localizedMessage ?: "Failed to update profile."
            }
        }
    }

    fun resetAllProgress() {
        val currentProfile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.resetProgress(currentUserId, currentProfile)
            res.onSuccess {
                _actionMessage.value = "All progress has been reset."
                refreshAiRecommendation()
            }.onFailure { e ->
                _actionMessage.value = e.localizedMessage ?: "Failed to reset progress."
            }
        }
    }

    fun refreshAiRecommendation() {
        viewModelScope.launch {
            _aiRecommendationState.value = UiState.Loading
            val stats = (topicStatsState.value as? UiState.Success)?.data.orEmpty()
            val mistakes = (mistakesState.value as? UiState.Success)?.data.orEmpty()
            val res = aiTutorRepository.generateAdaptiveRecommendation(stats, mistakes)
            res.onSuccess { text ->
                _aiRecommendationState.value = UiState.Success(text)
            }.onFailure { e ->
                _aiRecommendationState.value = UiState.Error(
                    e.localizedMessage ?: "AI Coach is offline; keep practicing your weakest topic."
                )
            }
        }
    }

    private fun <T> unwrapStreamError(error: Throwable, fallbackMsg: String): UiState<T> {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, "Stream error: $fallbackMsg", root)
        return UiState.Error(root.message ?: fallbackMsg)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "QuantIQVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
