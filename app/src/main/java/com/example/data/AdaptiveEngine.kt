package com.example.data

import com.example.model.ALL_ACHIEVEMENTS
import com.example.model.AchievementDef
import com.example.model.BrainTopic
import com.example.model.DifficultyLevel
import com.example.model.GameMode
import com.example.model.GameSessionResult
import com.example.model.LevelProgression
import com.example.model.QuestionAttempt
import com.example.model.TopicStat
import com.example.model.UserProfile
import kotlin.math.roundToInt

/**
 * Pure Kotlin Adaptive Learning & Gamification Engine.
 * Adjusts per-topic difficulty dynamically from accuracy, streaks, and response speed,
 * computes performance-weighted XP & coin rewards, and identifies strongest/weakest topics.
 */
object AdaptiveEngine {

    data class AdaptiveOutcome(
        val updatedStat: TopicStat,
        val difficultyChanged: Boolean,
        val previousDifficulty: DifficultyLevel,
        val newDifficulty: DifficultyLevel
    )

    fun evaluateTopicProgress(
        currentStat: TopicStat?,
        topic: BrainTopic,
        mode: GameMode,
        attempts: List<QuestionAttempt>,
        sessionScore: Int
    ): AdaptiveOutcome {
        val base = currentStat ?: TopicStat(topicId = topic.id, difficulty = DifficultyLevel.BEGINNER.name)
        var currentDiff = base.difficultyLevel
        val initialDiff = currentDiff
        var streakCorrect = base.consecutiveCorrect.toInt()
        var streakWrong = base.consecutiveWrong.toInt()

        for (attempt in attempts) {
            if (attempt.isCorrect) {
                streakCorrect++
                streakWrong = 0
                if (streakCorrect >= 3) {
                    currentDiff = currentDiff.stepUp()
                    streakCorrect = 0
                }
            } else {
                streakWrong++
                streakCorrect = 0
                if (streakWrong >= 2) {
                    currentDiff = currentDiff.stepDown()
                    streakWrong = 0
                }
            }
        }

        // Also check session-level performance boost/drop
        val sessionCorrect = attempts.count { it.isCorrect }
        val sessionTotal = attempts.size.coerceAtLeast(1)
        val sessionAcc = (sessionCorrect * 100) / sessionTotal
        val avgTimeMs = if (attempts.isNotEmpty()) attempts.map { it.responseTimeMs }.average() else 20000.0
        val fastCapMs = mode.timePerQuestionSec * 550.0

        if (sessionTotal >= 4 && sessionAcc >= 85 && avgTimeMs <= fastCapMs && currentDiff == initialDiff) {
            currentDiff = currentDiff.stepUp()
        } else if (sessionTotal >= 4 && sessionAcc < 45 && currentDiff == initialDiff) {
            currentDiff = currentDiff.stepDown()
        }

        val updated = base.copy(
            topicId = topic.id,
            difficulty = currentDiff.name,
            answered = base.answered + sessionTotal,
            correct = base.correct + sessionCorrect,
            totalTimeMs = base.totalTimeMs + attempts.sumOf { it.responseTimeMs },
            consecutiveCorrect = streakCorrect.toLong(),
            consecutiveWrong = streakWrong.toLong(),
            bestScore = maxOf(base.bestScore, sessionScore.toLong())
        )

        return AdaptiveOutcome(
            updatedStat = updated,
            difficultyChanged = currentDiff != initialDiff,
            previousDifficulty = initialDiff,
            newDifficulty = currentDiff
        )
    }

    fun calculateQuestionPoints(
        difficulty: DifficultyLevel,
        timeLimitSec: Int,
        responseTimeMs: Long,
        currentStreak: Int,
        isCorrect: Boolean
    ): Int {
        if (!isCorrect) return 0
        val base = (100 * difficulty.multiplier).roundToInt()
        val limitMs = (timeLimitSec * 1000L).coerceAtLeast(1000L)
        val speedRatio = ((limitMs - responseTimeMs).toDouble() / limitMs.toDouble()).coerceIn(0.0, 1.0)
        val speedBonus = (speedRatio * 50.0).roundToInt()
        val streakBonus = (currentStreak.coerceAtMost(5)) * 12
        return base + speedBonus + streakBonus
    }

    fun buildSessionResult(
        mode: GameMode,
        difficulty: DifficultyLevel,
        isDailyChallenge: Boolean,
        attempts: List<QuestionAttempt>,
        profile: UserProfile,
        todayIso: String
    ): GameSessionResult {
        val total = attempts.size
        val correct = attempts.count { it.isCorrect }
        val wrong = total - correct
        val accuracy = if (total > 0) ((correct * 100f) / total).roundToInt().coerceIn(0, 100) else 0
        val totalPoints = attempts.sumOf { it.pointsEarned }
        val avgMs = if (attempts.isNotEmpty()) attempts.map { it.responseTimeMs }.average().toLong() else 0L

        // Rewards based on performance (not just participation!)
        val performanceMultiplier = when {
            accuracy >= 90 -> 1.4
            accuracy >= 70 -> 1.15
            accuracy >= 50 -> 0.9
            else -> 0.5
        }
        val dailyBonusXp = if (isDailyChallenge && correct >= (total / 2.0)) 60 else 0
        val xpEarned = if (correct == 0) 10 else ((totalPoints / 8.0) * performanceMultiplier).roundToInt() + dailyBonusXp
        val baseCoins = if (correct == 0) 2 else ((correct * 5) * performanceMultiplier).roundToInt() + (if (accuracy == 100) 15 else 0)

        val projectedXp = profile.xp.toInt() + xpEarned
        val projectedGames = profile.gamesPlayed.toInt() + 1
        val projectedStreak = computeNextStreak(profile.lastPlayedDate, profile.streakDays.toInt(), todayIso)

        val alreadyUnlocked = profile.unlockedAchievements.toSet()
        val newlyUnlocked = mutableListOf<AchievementDef>()

        fun checkUnlock(id: String, condition: Boolean) {
            if (condition && id !in alreadyUnlocked) {
                ALL_ACHIEVEMENTS.firstOrNull { it.id == id }?.let { newlyUnlocked.add(it) }
            }
        }

        checkUnlock("first_win", projectedGames >= 1 && correct >= 1)
        checkUnlock("perfect_round", total >= 4 && accuracy == 100)
        checkUnlock("speed_demon", mode == GameMode.SPEED_MATH && accuracy >= 70 && avgMs in 1..5000)
        checkUnlock("streak_3", projectedStreak >= 3)
        checkUnlock("streak_7", projectedStreak >= 7)
        checkUnlock("daily_hero", isDailyChallenge && accuracy >= 60)
        checkUnlock("logic_master", mode == GameMode.LOGICAL_REASONING && totalPoints >= 700)
        checkUnlock("polymath_10", projectedGames >= 10)
        checkUnlock("xp_1000", projectedXp >= 1000)

        val achievementCoins = newlyUnlocked.sumOf { it.coinReward }
        val totalCoins = baseCoins + achievementCoins
        val isNewBest = !isDailyChallenge && totalPoints > profile.bestScoreFor(mode)

        return GameSessionResult(
            mode = mode,
            difficulty = difficulty,
            isDailyChallenge = isDailyChallenge,
            totalQuestions = total,
            correctAnswers = correct,
            incorrectAnswers = wrong,
            accuracyPercent = accuracy,
            totalPoints = totalPoints,
            avgResponseMs = avgMs,
            xpEarned = xpEarned,
            coinsEarned = totalCoins,
            newBestScore = isNewBest,
            newlyUnlockedAchievements = newlyUnlocked,
            attempts = attempts
        )
    }

    fun computeNextStreak(lastPlayedDate: String, currentStreak: Int, todayIso: String): Int {
        if (lastPlayedDate == todayIso) return currentStreak.coerceAtLeast(1)
        // Simple calendar yesterday check using java.time if API >= 26, else safe fallback
        return if (isYesterday(lastPlayedDate, todayIso)) {
            currentStreak + 1
        } else {
            1
        }
    }

    private fun isYesterday(lastDate: String, todayDate: String): Boolean {
        if (lastDate.isBlank()) return false
        return try {
            val partsLast = lastDate.split("-").map { it.toInt() }
            val partsToday = todayDate.split("-").map { it.toInt() }
            val calLast = java.util.Calendar.getInstance().apply {
                set(partsLast[0], partsLast[1] - 1, partsLast[2], 0, 0, 0)
                set(java.util.Calendar.MILLISECOND, 0)
            }
            val calToday = java.util.Calendar.getInstance().apply {
                set(partsToday[0], partsToday[1] - 1, partsToday[2], 0, 0, 0)
                set(java.util.Calendar.MILLISECOND, 0)
            }
            val diffDays = ((calToday.timeInMillis - calLast.timeInMillis) / (1000L * 60L * 60L * 24L))
            diffDays == 1L
        } catch (_: Exception) {
            false
        }
    }

    fun todayIsoString(): String {
        val cal = java.util.Calendar.getInstance()
        val y = cal.get(java.util.Calendar.YEAR)
        val m = cal.get(java.util.Calendar.MONTH) + 1
        val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }

    fun findStrongestAndWeakestTopics(stats: List<TopicStat>): Pair<TopicStat?, TopicStat?> {
        val active = stats.filter { it.answered > 0 }
        if (active.isEmpty()) return null to null
        val strongest = active.maxByOrNull { it.accuracyPercent }
        val weakest = active.minByOrNull { it.accuracyPercent }
        return strongest to weakest
    }

    fun recommendNextMode(stats: List<TopicStat>): GameMode {
        val (_, weakest) = findStrongestAndWeakestTopics(stats)
        return when (weakest?.topic) {
            BrainTopic.NUMERICAL_ABILITY -> GameMode.NUMBER_SEQUENCE
            BrainTopic.MENTAL_MATHEMATICS -> GameMode.SPEED_MATH
            BrainTopic.LOGICAL_REASONING -> GameMode.LOGICAL_REASONING
            BrainTopic.PERCENTAGE, BrainTopic.RATIO_PROPORTION -> GameMode.PERCENTAGE_RATIO
            BrainTopic.DATA_INTERPRETATION -> GameMode.DATA_INTERPRETATION
            BrainTopic.PROBLEM_SOLVING -> GameMode.REAL_LIFE_MISSIONS
            null -> GameMode.NUMBER_SEQUENCE
        }
    }

    fun buildLevelInfo(xp: Long) = LevelProgression.compute(xp.toInt())
}
