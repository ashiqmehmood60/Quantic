package com.example

import com.example.data.AdaptiveEngine
import com.example.data.DataAndMissionsBank
import com.example.data.LogicAndRatioBank
import com.example.data.QuestionRepository
import com.example.data.SequenceAndSpeedBank
import com.example.firebase.AiTutorRepository
import com.example.model.BrainTopic
import com.example.model.DifficultyLevel
import com.example.model.GameMode
import com.example.model.LevelProgression
import com.example.model.QuestionAttempt
import com.example.model.TopicStat
import com.example.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuantIQEngineTest {

    @Test
    fun builtInQuestionBankMeetsMinimumCountsAndIntegrity() {
        assertTrue(SequenceAndSpeedBank.numberSequenceQuestions.size >= 30)
        assertTrue(SequenceAndSpeedBank.speedMathQuestions.size >= 30)
        assertTrue(LogicAndRatioBank.logicalReasoningQuestions.size >= 30)
        assertTrue(LogicAndRatioBank.percentageRatioQuestions.size >= 30)
        assertTrue(DataAndMissionsBank.dataInterpretationQuestions.size >= 20)
        assertTrue(DataAndMissionsBank.realLifeMissionQuestions.size >= 20)

        val all = QuestionRepository.allBuiltInQuestions()
        for (q in all) {
            assertEquals("Question ${q.id} must have 4 options", 4, q.options.size)
            assertEquals("Question ${q.id} must have distinct options", 4, q.options.distinct().size)
            assertTrue("Question ${q.id} correctIndex out of bounds", q.correctIndex in 0..3)
            assertTrue("Question ${q.id} explanation blank", q.explanation.isNotBlank())
        }
    }

    @Test
    fun adaptiveEngineScalesUpAndDownCorrectly() {
        val sampleQ = SequenceAndSpeedBank.numberSequenceQuestions.first()
        val correctAttempts = List(4) {
            QuestionAttempt(sampleQ, sampleQ.correctIndex, isCorrect = true, responseTimeMs = 3500L, pointsEarned = 140)
        }
        val upOutcome = AdaptiveEngine.evaluateTopicProgress(
            currentStat = TopicStat(topicId = BrainTopic.NUMERICAL_ABILITY.id, difficulty = DifficultyLevel.BEGINNER.name),
            topic = BrainTopic.NUMERICAL_ABILITY,
            mode = GameMode.NUMBER_SEQUENCE,
            attempts = correctAttempts,
            sessionScore = 560
        )
        assertEquals(DifficultyLevel.INTERMEDIATE, upOutcome.newDifficulty)

        val wrongAttempts = List(2) {
            QuestionAttempt(sampleQ, (sampleQ.correctIndex + 1) % 4, isCorrect = false, responseTimeMs = 15000L, pointsEarned = 0)
        }
        val downOutcome = AdaptiveEngine.evaluateTopicProgress(
            currentStat = upOutcome.updatedStat,
            topic = BrainTopic.NUMERICAL_ABILITY,
            mode = GameMode.NUMBER_SEQUENCE,
            attempts = wrongAttempts,
            sessionScore = 0
        )
        assertEquals(DifficultyLevel.BEGINNER, downOutcome.newDifficulty)
    }

    @Test
    fun levelProgressionAndRewardsWorkProperly() {
        assertEquals(1, LevelProgression.compute(0).level)
        assertEquals("Brain Starter", LevelProgression.compute(0).title)
        assertEquals(2, LevelProgression.compute(200).level)
        assertEquals("Number Explorer", LevelProgression.compute(200).title)
        assertEquals(6, LevelProgression.compute(3000).level)
        assertEquals("Brain Champion", LevelProgression.compute(3000).title)

        val sampleQ = SequenceAndSpeedBank.speedMathQuestions.first()
        val attempts = List(5) {
            QuestionAttempt(sampleQ, sampleQ.correctIndex, isCorrect = true, responseTimeMs = 3000L, pointsEarned = 150)
        }
        val result = AdaptiveEngine.buildSessionResult(
            mode = GameMode.SPEED_MATH,
            difficulty = DifficultyLevel.BEGINNER,
            isDailyChallenge = false,
            attempts = attempts,
            profile = UserProfile(userId = "u1"),
            todayIso = "2026-12-02"
        )
        assertEquals(100, result.accuracyPercent)
        assertTrue(result.xpEarned > 50)
        assertTrue(result.coinsEarned > 20)
        assertTrue(result.newlyUnlockedAchievements.any { it.id == "perfect_round" })
    }

    @Test
    fun questionRepositoryAvoidsRepeatingRecentQuestions() {
        val firstBatch = QuestionRepository.getSessionQuestions(
            mode = GameMode.SPEED_MATH,
            difficulty = DifficultyLevel.INTERMEDIATE,
            count = 10
        )
        val secondBatch = QuestionRepository.getSessionQuestions(
            mode = GameMode.SPEED_MATH,
            difficulty = DifficultyLevel.INTERMEDIATE,
            count = 10
        )
        assertEquals(10, firstBatch.size)
        assertEquals(10, secondBatch.size)
        val overlap = firstBatch.map { it.id }.intersect(secondBatch.map { it.id }.toSet())
        assertTrue("Expected non-repeating questions across consecutive rounds", overlap.isEmpty())
    }

    @Test
    fun numberSequenceContainsOnlyPureSequencePatterns() {
        val repo = AiTutorRepository()
        for (q in SequenceAndSpeedBank.numberSequenceQuestions) {
            assertTrue(
                "Number Sequence question ${q.id} should be a numeric sequence pattern",
                repo.isPureNumberSequencePrompt(q.prompt)
            )
        }
        val session = QuestionRepository.getSessionQuestions(
            mode = GameMode.NUMBER_SEQUENCE,
            difficulty = DifficultyLevel.EXPERT,
            count = 12
        )
        for (q in session) {
            assertTrue(repo.isPureNumberSequencePrompt(q.prompt))
        }
        assertFalse(
            repo.isPureNumberSequencePrompt("A train leaves station A at 60 km/h and arrives 3 hours later. How far did it travel?")
        )
    }
}
