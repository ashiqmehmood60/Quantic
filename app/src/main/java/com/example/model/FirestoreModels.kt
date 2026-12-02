package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "QuantPlayer",
    val avatarId: String = "cosmic_owl",
    val xp: Long = 0L,
    val coins: Long = 0L,
    val level: Long = 1L,
    val streakDays: Long = 0L,
    val lastPlayedDate: String = "",
    val gamesPlayed: Long = 0L,
    val totalCorrect: Long = 0L,
    val totalAnswered: Long = 0L,
    val dailyChallengeDate: String = "",
    val dailyChallengeDone: Boolean = false,
    val weeklyChallengeCount: Long = 0L,
    val weeklyXp: Long = 0L,
    val weeklyTrend: List<Long> = listOf(0L, 0L, 0L, 0L, 0L, 0L, 0L),
    val unlockedAchievements: List<String> = emptyList(),
    val bestSequence: Long = 0L,
    val bestSpeed: Long = 0L,
    val bestLogic: Long = 0L,
    val bestPercent: Long = 0L,
    val bestData: Long = 0L,
    val bestMissions: Long = 0L,
    val lastModePlayed: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val accuracyPercent: Int
        get() = if (totalAnswered > 0L) ((totalCorrect * 100L) / totalAnswered).toInt().coerceIn(0, 100) else 0

    fun bestScoreFor(mode: GameMode): Int = when (mode) {
        GameMode.NUMBER_SEQUENCE -> bestSequence.toInt()
        GameMode.SPEED_MATH -> bestSpeed.toInt()
        GameMode.LOGICAL_REASONING -> bestLogic.toInt()
        GameMode.PERCENTAGE_RATIO -> bestPercent.toInt()
        GameMode.DATA_INTERPRETATION -> bestData.toInt()
        GameMode.REAL_LIFE_MISSIONS -> bestMissions.toInt()
    }

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "username" to username.take(30).ifBlank { "QuantPlayer" },
        "avatarId" to avatarId.take(40).ifBlank { "cosmic_owl" },
        "xp" to xp,
        "coins" to coins,
        "level" to level.coerceAtLeast(1L),
        "streakDays" to streakDays,
        "lastPlayedDate" to lastPlayedDate,
        "gamesPlayed" to gamesPlayed,
        "totalCorrect" to totalCorrect,
        "totalAnswered" to totalAnswered,
        "dailyChallengeDate" to dailyChallengeDate,
        "dailyChallengeDone" to dailyChallengeDone,
        "weeklyChallengeCount" to weeklyChallengeCount,
        "weeklyXp" to weeklyXp,
        "weeklyTrend" to weeklyTrend.take(7),
        "unlockedAchievements" to unlockedAchievements.take(30),
        "bestSequence" to bestSequence,
        "bestSpeed" to bestSpeed,
        "bestLogic" to bestLogic,
        "bestPercent" to bestPercent,
        "bestData" to bestData,
        "bestMissions" to bestMissions,
        "lastModePlayed" to lastModePlayed,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "QuantPlayer",
    val avatarId: String = "cosmic_owl",
    val xp: Long = 0L,
    val level: Long = 1L,
    val streakDays: Long = 0L,
    val accuracyPercent: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopicStat(
    @DocumentId val id: String = "",
    val topicId: String = BrainTopic.NUMERICAL_ABILITY.id,
    val difficulty: String = DifficultyLevel.BEGINNER.name,
    val answered: Long = 0L,
    val correct: Long = 0L,
    val totalTimeMs: Long = 0L,
    val consecutiveCorrect: Long = 0L,
    val consecutiveWrong: Long = 0L,
    val bestScore: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val topic: BrainTopic
        get() = BrainTopic.fromId(topicId)

    val difficultyLevel: DifficultyLevel
        get() = DifficultyLevel.fromName(difficulty)

    val accuracyPercent: Int
        get() = if (answered > 0L) ((correct * 100L) / answered).toInt().coerceIn(0, 100) else 0

    val avgResponseSec: Float
        get() = if (answered > 0L) (totalTimeMs.toFloat() / answered.toFloat()) / 1000f else 0f
}

@Keep
@IgnoreExtraProperties
data class GameSessionRecord(
    @DocumentId val id: String = "",
    val modeId: String = GameMode.NUMBER_SEQUENCE.id,
    val difficulty: String = DifficultyLevel.BEGINNER.name,
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val score: Long = 0L,
    val xpEarned: Long = 0L,
    val coinsEarned: Long = 0L,
    val avgResponseMs: Long = 0L,
    val accuracyPercent: Long = 0L,
    @ServerTimestamp val playedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MistakeRecord(
    @DocumentId val id: String = "",
    val topic: String = "",
    val modeId: String = "",
    val questionText: String = "",
    val userAnswer: String = "",
    val correctAnswer: String = "",
    val explanation: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
