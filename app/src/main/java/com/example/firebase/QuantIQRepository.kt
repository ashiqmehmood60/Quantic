package com.example.firebase

import android.content.Context
import com.example.R
import com.example.data.AdaptiveEngine
import com.example.model.BrainTopic
import com.example.model.GameMode
import com.example.model.GameSessionRecord
import com.example.model.GameSessionResult
import com.example.model.LeaderboardEntry
import com.example.model.LevelProgression
import com.example.model.MistakeRecord
import com.example.model.TopicStat
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class QuantIQRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeTopicStats(userId: String): Flow<List<TopicStat>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch." }
        val path = "users/$uid/topic_stats"
        emitAll(
            db.collection("users").document(uid).collection("topic_stats")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TopicStat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeRecentSessions(userId: String): Flow<List<GameSessionRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch." }
        val path = "users/$uid/sessions"
        emitAll(
            db.collection("users").document(uid).collection("sessions")
                .orderBy("playedAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(GameSessionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeRecentMistakes(userId: String): Flow<List<MistakeRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch." }
        val path = "users/$uid/mistakes"
        emitAll(
            db.collection("users").document(uid).collection("mistakes")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(15)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MistakeRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereGreaterThanOrEqualTo("xp", 0L)
                .orderBy("xp", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(userId: String, defaultUsername: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user profile init denied." }
            val userDoc = db.collection("users").document(uid)
            val snap = userDoc.get().await()
            if (!snap.exists()) {
                val safeName = defaultUsername.trim().take(30).ifBlank { "QuantPlayer" }
                val initial = UserProfile(userId = uid, username = safeName)
                userDoc.set(initial.toCreateMap(uid)).await()
                syncLeaderboard(uid, initial)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileIdentity(userId: String, username: String, avatarId: String, currentProfile: UserProfile): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user update denied." }
            val cleanName = username.trim().take(30)
            require(cleanName.isNotEmpty()) { "Username cannot be empty." }
            val cleanAvatar = avatarId.trim().take(40).ifBlank { "cosmic_owl" }

            db.collection("users").document(uid).update(
                mapOf(
                    "username" to cleanName,
                    "avatarId" to cleanAvatar,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncLeaderboard(uid, currentProfile.copy(username = cleanName, avatarId = cleanAvatar))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordGameCompletion(
        userId: String,
        currentProfile: UserProfile,
        existingTopicStats: List<TopicStat>,
        result: GameSessionResult
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user write denied." }
            val todayIso = AdaptiveEngine.todayIsoString()

            val newXp = currentProfile.xp + result.xpEarned
            val newCoins = currentProfile.coins + result.coinsEarned
            val newLevel = LevelProgression.compute(newXp.toInt()).level.toLong()
            val newStreak = AdaptiveEngine.computeNextStreak(
                currentProfile.lastPlayedDate,
                currentProfile.streakDays.toInt(),
                todayIso
            ).toLong()
            val newGamesPlayed = currentProfile.gamesPlayed + 1L
            val newTotalCorrect = currentProfile.totalCorrect + result.correctAnswers
            val newTotalAnswered = currentProfile.totalAnswered + result.totalQuestions

            val dailyDone = if (result.isDailyChallenge) true else {
                currentProfile.dailyChallengeDate == todayIso && currentProfile.dailyChallengeDone
            }
            val dailyDate = if (result.isDailyChallenge) todayIso else currentProfile.dailyChallengeDate

            val dayIndex = (java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7
            val updatedTrend = currentProfile.weeklyTrend.toMutableList().apply {
                while (size < 7) add(0L)
                this[dayIndex] = this[dayIndex] + result.xpEarned
            }.take(7)

            val mergedAchievements = (currentProfile.unlockedAchievements + result.newlyUnlockedAchievements.map { it.id })
                .distinct()
                .take(30)

            val updateMap = mutableMapOf<String, Any>(
                "xp" to newXp,
                "coins" to newCoins,
                "level" to newLevel,
                "streakDays" to newStreak,
                "lastPlayedDate" to todayIso,
                "gamesPlayed" to newGamesPlayed,
                "totalCorrect" to newTotalCorrect,
                "totalAnswered" to newTotalAnswered,
                "dailyChallengeDate" to dailyDate,
                "dailyChallengeDone" to dailyDone,
                "weeklyChallengeCount" to (currentProfile.weeklyChallengeCount + 1L),
                "weeklyXp" to (currentProfile.weeklyXp + result.xpEarned),
                "weeklyTrend" to updatedTrend,
                "unlockedAchievements" to mergedAchievements,
                "lastModePlayed" to result.mode.id,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (!result.isDailyChallenge && result.totalPoints > currentProfile.bestScoreFor(result.mode)) {
                val bestKey = when (result.mode) {
                    GameMode.NUMBER_SEQUENCE -> "bestSequence"
                    GameMode.SPEED_MATH -> "bestSpeed"
                    GameMode.LOGICAL_REASONING -> "bestLogic"
                    GameMode.PERCENTAGE_RATIO -> "bestPercent"
                    GameMode.DATA_INTERPRETATION -> "bestData"
                    GameMode.REAL_LIFE_MISSIONS -> "bestMissions"
                }
                updateMap[bestKey] = result.totalPoints.toLong()
            }

            db.collection("users").document(uid).update(updateMap).await()

            // Update adaptive topic stats grouped by topic
            val attemptsByTopic = result.attempts.groupBy { it.question.topic }
            for ((topic, topicAttempts) in attemptsByTopic) {
                val existingStat = existingTopicStats.firstOrNull { it.topic == topic }
                val outcome = AdaptiveEngine.evaluateTopicProgress(
                    currentStat = existingStat,
                    topic = topic,
                    mode = result.mode,
                    attempts = topicAttempts,
                    sessionScore = result.totalPoints
                )
                val statDoc = db.collection("users").document(uid).collection("topic_stats").document(topic.id)
                val statPayload = mapOf(
                    "topicId" to topic.id,
                    "difficulty" to outcome.updatedStat.difficulty,
                    "answered" to outcome.updatedStat.answered,
                    "correct" to outcome.updatedStat.correct,
                    "totalTimeMs" to outcome.updatedStat.totalTimeMs,
                    "consecutiveCorrect" to outcome.updatedStat.consecutiveCorrect,
                    "consecutiveWrong" to outcome.updatedStat.consecutiveWrong,
                    "bestScore" to outcome.updatedStat.bestScore,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                statDoc.set(statPayload).await()
            }

            // Record game session
            val sessionPayload = mapOf(
                "modeId" to result.mode.id,
                "difficulty" to result.difficulty.name,
                "totalQuestions" to result.totalQuestions.toLong(),
                "correctCount" to result.correctAnswers.toLong(),
                "wrongCount" to result.incorrectAnswers.toLong(),
                "score" to result.totalPoints.toLong(),
                "xpEarned" to result.xpEarned.toLong(),
                "coinsEarned" to result.coinsEarned.toLong(),
                "avgResponseMs" to result.avgResponseMs,
                "accuracyPercent" to result.accuracyPercent.toLong(),
                "playedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("sessions").document().set(sessionPayload).await()

            // Record mistakes for AI Tutor diagnostics (up to 4 per session)
            val wrongAttempts = result.attempts.filter { !it.isCorrect }.take(4)
            for (wrong in wrongAttempts) {
                val mistakePayload = mapOf(
                    "topic" to wrong.question.topic.id,
                    "modeId" to result.mode.id,
                    "questionText" to wrong.question.prompt.take(580),
                    "userAnswer" to (wrong.selectedIndex?.let { wrong.question.options.getOrNull(it) } ?: "Timed Out").take(190),
                    "correctAnswer" to wrong.question.correctAnswer.take(190),
                    "explanation" to wrong.question.explanation.take(780),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("users").document(uid).collection("mistakes").document().set(mistakePayload).await()
            }

            val updatedAccuracy = if (newTotalAnswered > 0L) ((newTotalCorrect * 100L) / newTotalAnswered).coerceIn(0L, 100L) else 0L
            val lbPayload = mapOf(
                "userId" to uid,
                "username" to currentProfile.username.take(30).ifBlank { "QuantPlayer" },
                "avatarId" to currentProfile.avatarId.take(40).ifBlank { "cosmic_owl" },
                "xp" to newXp,
                "level" to newLevel,
                "streakDays" to newStreak,
                "accuracyPercent" to updatedAccuracy,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("leaderboard").document(uid).set(lbPayload).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun resetProgress(userId: String, currentProfile: UserProfile): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user reset denied." }

            // Delete subcollections
            for (sub in listOf("topic_stats", "sessions", "mistakes")) {
                val docs = db.collection("users").document(uid).collection(sub).get().await()
                for (doc in docs.documents) {
                    doc.reference.delete().await()
                }
            }

            // Reset user profile fields while preserving createdAt, username, avatarId
            val resetMap = mapOf(
                "xp" to 0L,
                "coins" to 0L,
                "level" to 1L,
                "streakDays" to 0L,
                "lastPlayedDate" to "",
                "gamesPlayed" to 0L,
                "totalCorrect" to 0L,
                "totalAnswered" to 0L,
                "dailyChallengeDate" to "",
                "dailyChallengeDone" to false,
                "weeklyChallengeCount" to 0L,
                "weeklyXp" to 0L,
                "weeklyTrend" to listOf(0L, 0L, 0L, 0L, 0L, 0L, 0L),
                "unlockedAchievements" to emptyList<String>(),
                "bestSequence" to 0L,
                "bestSpeed" to 0L,
                "bestLogic" to 0L,
                "bestPercent" to 0L,
                "bestData" to 0L,
                "bestMissions" to 0L,
                "lastModePlayed" to "",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(resetMap).await()

            val freshProfile = UserProfile(
                userId = uid,
                username = currentProfile.username,
                avatarId = currentProfile.avatarId
            )
            syncLeaderboard(uid, freshProfile)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncLeaderboard(uid: String, profile: UserProfile) {
        val payload = mapOf(
            "userId" to uid,
            "username" to profile.username.take(30).ifBlank { "QuantPlayer" },
            "avatarId" to profile.avatarId.take(40).ifBlank { "cosmic_owl" },
            "xp" to profile.xp,
            "level" to profile.level.coerceAtLeast(1L),
            "streakDays" to profile.streakDays,
            "accuracyPercent" to profile.accuracyPercent.toLong(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("leaderboard").document(uid).set(payload).await()
    }

    private fun unwrapAndLog(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
