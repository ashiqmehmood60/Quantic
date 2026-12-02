package com.example.data

import com.example.model.BrainTopic
import com.example.model.DifficultyLevel
import com.example.model.GameMode
import com.example.model.Question
import kotlin.random.Random

/**
 * Provides non-repeating questions per mode & adaptive difficulty,
 * plus algorithmic fresh question generation for Speed Math & Number Sequences
 * so students never run out or see recent repeats.
 */
object QuestionRepository {

    private val recentQuestionIds = ArrayDeque<String>(60)

    fun allBuiltInQuestions(): List<Question> =
        SequenceAndSpeedBank.numberSequenceQuestions +
            SequenceAndSpeedBank.speedMathQuestions +
            LogicAndRatioBank.logicalReasoningQuestions +
            LogicAndRatioBank.percentageRatioQuestions +
            DataAndMissionsBank.dataInterpretationQuestions +
            DataAndMissionsBank.realLifeMissionQuestions

    fun getSessionQuestions(
        mode: GameMode,
        difficulty: DifficultyLevel,
        count: Int = mode.questionCount,
        aiBonusQuestions: List<Question> = emptyList()
    ): List<Question> {
        val bank = when (mode) {
            GameMode.NUMBER_SEQUENCE -> SequenceAndSpeedBank.numberSequenceQuestions
            GameMode.SPEED_MATH -> SequenceAndSpeedBank.speedMathQuestions
            GameMode.LOGICAL_REASONING -> LogicAndRatioBank.logicalReasoningQuestions
            GameMode.PERCENTAGE_RATIO -> LogicAndRatioBank.percentageRatioQuestions
            GameMode.DATA_INTERPRETATION -> DataAndMissionsBank.dataInterpretationQuestions
            GameMode.REAL_LIFE_MISSIONS -> DataAndMissionsBank.realLifeMissionQuestions
        }

        val matchingDifficulty = bank.filter { it.difficulty == difficulty && it.id !in recentQuestionIds }
        val adjacentDifficulty = bank.filter {
            (it.difficulty == difficulty.stepUp() || it.difficulty == difficulty.stepDown()) &&
                it.id !in recentQuestionIds
        }
        val remaining = bank.filter { it.id !in recentQuestionIds }

        val picked = mutableListOf<Question>()
        picked.addAll(aiBonusQuestions.take(2))
        picked.addAll(matchingDifficulty.shuffled())
        for (q in adjacentDifficulty.shuffled()) {
            if (picked.size >= count) break
            if (picked.none { it.id == q.id }) picked.add(q)
        }
        for (q in remaining.shuffled()) {
            if (picked.size >= count) break
            if (picked.none { it.id == q.id }) picked.add(q)
        }

        // If user exhausted recent bank, supplement with algorithmic fresh questions or older bank items
        while (picked.size < count) {
            val fresh = when (mode) {
                GameMode.SPEED_MATH -> generateFreshSpeedMath(difficulty, picked.size)
                GameMode.NUMBER_SEQUENCE -> generateFreshSequence(difficulty, picked.size)
                else -> bank.filter { q -> picked.none { it.id == q.id } }.randomOrNull()
            } ?: break
            picked.add(fresh)
        }

        val finalSet = picked.take(count).map { shuffleOptionsPreservingAnswer(it) }
        finalSet.forEach { q ->
            if (recentQuestionIds.size >= 50) recentQuestionIds.removeFirst()
            recentQuestionIds.addLast(q.id)
        }
        return finalSet
    }

    fun getDailyChallengeQuestions(difficulty: DifficultyLevel): List<Question> {
        val mixed = mutableListOf<Question>()
        GameMode.entries.forEach { mode ->
            val one = getSessionQuestions(mode, difficulty, count = 1).firstOrNull()
            if (one != null) mixed.add(one)
        }
        return mixed
    }

    private fun shuffleOptionsPreservingAnswer(question: Question): Question {
        if (question.options.size != 4 || question.correctIndex !in 0..3) return question
        val correctText = question.options[question.correctIndex]
        val shuffled = question.options.shuffled()
        val newIndex = shuffled.indexOf(correctText)
        return if (newIndex >= 0) {
            question.copy(options = shuffled, correctIndex = newIndex)
        } else {
            question
        }
    }

    private fun generateFreshSpeedMath(difficulty: DifficultyLevel, seedOffset: Int): Question {
        val r = Random(System.currentTimeMillis() + seedOffset * 97L)
        val (prompt, answer, explanation, hint) = when (difficulty) {
            DifficultyLevel.BEGINNER -> {
                val a = r.nextInt(14, 65)
                val b = r.nextInt(12, 48)
                val isAdd = r.nextBoolean()
                if (isAdd) {
                    Quad("$a + $b = ?", a + b, "$a + $b = ${a + b}.", "Add tens first, then units.")
                } else {
                    val big = maxOf(a, b) + 15
                    val small = minOf(a, b)
                    Quad("$big - $small = ?", big - small, "$big - $small = ${big - small}.", "Subtract tens, then ones.")
                }
            }
            DifficultyLevel.INTERMEDIATE -> {
                val a = r.nextInt(12, 26)
                val b = r.nextInt(4, 15)
                Quad("$a × $b = ?", a * b, "$a × $b = ${a * b}.", "Split $a into ${a / 10 * 10} + ${a % 10}.")
            }
            DifficultyLevel.ADVANCED -> {
                val pct = listOf(10, 15, 20, 25, 30, 40).random(r)
                val base = r.nextInt(4, 25) * 20
                val ans = (pct * base) / 100
                Quad("$pct% of $base = ?", ans, "$pct% of $base = ($pct × $base) ÷ 100 = $ans.", "Compute 10% first (${base / 10}).")
            }
            DifficultyLevel.EXPERT -> {
                val root = r.nextInt(12, 31)
                val sq = root * root
                val extra = r.nextInt(15, 55)
                val ans = root + extra
                Quad("√$sq + $extra = ?", ans, "√$sq = $root, and $root + $extra = $ans.", "Find the square root of $sq first.")
            }
        }

        val distractors = buildUniqueIntDistractors(answer, r)
        val options = (listOf(answer) + distractors).map { it.toString() }.shuffled()
        return Question(
            id = "gen_spd_${System.nanoTime()}_$seedOffset",
            mode = GameMode.SPEED_MATH,
            topic = BrainTopic.MENTAL_MATHEMATICS,
            difficulty = difficulty,
            prompt = prompt,
            options = options,
            correctIndex = options.indexOf(answer.toString()),
            explanation = explanation,
            hint = hint,
            solutionSteps = listOf(explanation)
        )
    }

    private fun generateFreshSequence(difficulty: DifficultyLevel, seedOffset: Int): Question {
        val r = Random(System.currentTimeMillis() + seedOffset * 131L)
        val start = r.nextInt(2, 12)
        val step = r.nextInt(3, 9)
        val (seq, answer, explanation) = when (difficulty) {
            DifficultyLevel.BEGINNER -> {
                val s = List(5) { i -> start + i * step }
                Triple(s, start + 5 * step, "Constant difference of +$step at each step.")
            }
            DifficultyLevel.INTERMEDIATE -> {
                val s = mutableListOf(start)
                var d = step
                repeat(4) {
                    s.add(s.last() + d)
                    d += 2
                }
                Triple(s, s.last() + d, "Differences grow by +2 each step (+$step, +${step + 2}, ...).")
            }
            DifficultyLevel.ADVANCED -> {
                val s = List(5) { i -> (i + start) * (i + start) + 1 }
                val n = 5 + start
                Triple(s, n * n + 1, "Pattern is n² + 1 for consecutive integers starting at $start.")
            }
            DifficultyLevel.EXPERT -> {
                val k = r.nextInt(1, 4)
                val s = mutableListOf(start)
                repeat(4) { s.add(s.last() * 2 + k) }
                Triple(s, s.last() * 2 + k, "Each term equals (previous × 2) + $k.")
            }
        }
        val prompt = "Find the next number in the sequence:\n${seq.joinToString(", ")}, ?"
        val distractors = buildUniqueIntDistractors(answer, r)
        val options = (listOf(answer) + distractors).map { it.toString() }.shuffled()
        return Question(
            id = "gen_seq_${System.nanoTime()}_$seedOffset",
            mode = GameMode.NUMBER_SEQUENCE,
            topic = BrainTopic.NUMERICAL_ABILITY,
            difficulty = difficulty,
            prompt = prompt,
            options = options,
            correctIndex = options.indexOf(answer.toString()),
            explanation = explanation,
            hint = "Examine the differences or ratio between consecutive numbers.",
            solutionSteps = listOf(explanation)
        )
    }

    private fun buildUniqueIntDistractors(answer: Int, r: Random): List<Int> {
        val set = linkedSetOf<Int>()
        val offsets = listOf(-10, -4, -2, -1, 1, 2, 4, 6, 10, 12, -6, 8)
        while (set.size < 3) {
            val candidate = answer + offsets.random(r)
            if (candidate != answer && candidate >= 0) {
                set.add(candidate)
            }
        }
        return set.toList()
    }

    private data class Quad(val prompt: String, val answer: Int, val explanation: String, val hint: String)
}
