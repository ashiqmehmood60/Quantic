package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LuminousPurple
import com.example.ui.theme.NeonViolet

enum class GameMode(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val instructions: String,
    val defaultTopic: BrainTopic,
    val questionCount: Int,
    val timePerQuestionSec: Int,
    val accentColor: Color
) {
    NUMBER_SEQUENCE(
        id = "NUMBER_SEQUENCE",
        title = "Number Sequence",
        shortTitle = "Sequences",
        subtitle = "Decode hidden numerical progressions",
        instructions = "Spot the mathematical pattern in each sequence and pick the missing value before the timer runs out.",
        defaultTopic = BrainTopic.NUMERICAL_ABILITY,
        questionCount = 8,
        timePerQuestionSec = 30,
        accentColor = ElectricBlue
    ),
    SPEED_MATH(
        id = "SPEED_MATH",
        title = "Speed Mathematics",
        shortTitle = "Speed Math",
        subtitle = "Mental arithmetic under pressure",
        instructions = "Solve arithmetic, fractions, percentages, and roots rapidly. Faster streaks multiply your score!",
        defaultTopic = BrainTopic.MENTAL_MATHEMATICS,
        questionCount = 10,
        timePerQuestionSec = 18,
        accentColor = AmberGold
    ),
    LOGICAL_REASONING(
        id = "LOGICAL_REASONING",
        title = "Logical Reasoning",
        shortTitle = "Logic",
        subtitle = "Puzzles, equations & aptitude",
        instructions = "Analyze numerical relationships, logical equations, and deductions to solve each brain puzzle.",
        defaultTopic = BrainTopic.LOGICAL_REASONING,
        questionCount = 8,
        timePerQuestionSec = 35,
        accentColor = NeonViolet
    ),
    PERCENTAGE_RATIO(
        id = "PERCENTAGE_RATIO",
        title = "Percentage & Ratio",
        shortTitle = "Percent & Ratio",
        subtitle = "Discounts, profit, interest & ratios",
        instructions = "Apply percentage, ratio, profit & loss, and interest formulas to practical business and daily scenarios.",
        defaultTopic = BrainTopic.PERCENTAGE,
        questionCount = 8,
        timePerQuestionSec = 35,
        accentColor = EmeraldSuccess
    ),
    DATA_INTERPRETATION(
        id = "DATA_INTERPRETATION",
        title = "Data Interpretation",
        shortTitle = "Data Charts",
        subtitle = "Analyze charts, graphs & tables",
        instructions = "Read the interactive chart, graph, or data table carefully and calculate the exact statistical answer.",
        defaultTopic = BrainTopic.DATA_INTERPRETATION,
        questionCount = 6,
        timePerQuestionSec = 45,
        accentColor = CyberBlue
    ),
    REAL_LIFE_MISSIONS(
        id = "REAL_LIFE_MISSIONS",
        title = "Real-Life Missions",
        shortTitle = "Missions",
        subtitle = "Speed, travel, expenses & work",
        instructions = "Complete scenario-based quantitative missions involving travel time, budgets, ages, and work rates.",
        defaultTopic = BrainTopic.PROBLEM_SOLVING,
        questionCount = 6,
        timePerQuestionSec = 45,
        accentColor = LuminousPurple
    );

    companion object {
        fun fromId(id: String?): GameMode = entries.firstOrNull { it.id == id } ?: NUMBER_SEQUENCE
    }
}

enum class DifficultyLevel(val label: String, val multiplier: Double) {
    BEGINNER("Beginner", 1.0),
    INTERMEDIATE("Intermediate", 1.25),
    ADVANCED("Advanced", 1.5),
    EXPERT("Expert", 2.0);

    fun stepUp(): DifficultyLevel = when (this) {
        BEGINNER -> INTERMEDIATE
        INTERMEDIATE -> ADVANCED
        ADVANCED -> EXPERT
        EXPERT -> EXPERT
    }

    fun stepDown(): DifficultyLevel = when (this) {
        BEGINNER -> BEGINNER
        INTERMEDIATE -> BEGINNER
        ADVANCED -> INTERMEDIATE
        EXPERT -> ADVANCED
    }

    companion object {
        fun fromName(raw: String?): DifficultyLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BEGINNER
    }
}

enum class BrainTopic(val id: String, val displayName: String) {
    NUMERICAL_ABILITY("NUMERICAL_ABILITY", "Numerical Ability"),
    LOGICAL_REASONING("LOGICAL_REASONING", "Logical Reasoning"),
    PERCENTAGE("PERCENTAGE", "Percentage"),
    RATIO_PROPORTION("RATIO_PROPORTION", "Ratio & Proportion"),
    DATA_INTERPRETATION("DATA_INTERPRETATION", "Data Interpretation"),
    PROBLEM_SOLVING("PROBLEM_SOLVING", "Problem Solving"),
    MENTAL_MATHEMATICS("MENTAL_MATHEMATICS", "Mental Mathematics");

    companion object {
        fun fromId(id: String?): BrainTopic =
            entries.firstOrNull { it.id == id } ?: NUMERICAL_ABILITY
    }
}

sealed class ChartSpec {
    abstract val title: String
    abstract val unit: String

    data class BarChartSpec(
        override val title: String,
        override val unit: String,
        val entries: List<Pair<String, Float>>
    ) : ChartSpec()

    data class PieChartSpec(
        override val title: String,
        override val unit: String,
        val slices: List<Pair<String, Float>>
    ) : ChartSpec()

    data class LineGraphSpec(
        override val title: String,
        override val unit: String,
        val points: List<Pair<String, Float>>
    ) : ChartSpec()

    data class TableSpec(
        override val title: String,
        override val unit: String,
        val headers: List<String>,
        val rows: List<List<String>>
    ) : ChartSpec()
}

data class Question(
    val id: String,
    val mode: GameMode,
    val topic: BrainTopic,
    val difficulty: DifficultyLevel,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val hint: String = "",
    val solutionSteps: List<String> = emptyList(),
    val missionTitle: String? = null,
    val missionRewardLabel: String? = null,
    val chartSpec: ChartSpec? = null,
    val isAiGenerated: Boolean = false
) {
    val correctAnswer: String
        get() = options.getOrElse(correctIndex) { "" }
}

data class QuestionAttempt(
    val question: Question,
    val selectedIndex: Int?,
    val isCorrect: Boolean,
    val responseTimeMs: Long,
    val pointsEarned: Int
)

data class GameSessionResult(
    val mode: GameMode,
    val difficulty: DifficultyLevel,
    val isDailyChallenge: Boolean,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val accuracyPercent: Int,
    val totalPoints: Int,
    val avgResponseMs: Long,
    val xpEarned: Int,
    val coinsEarned: Int,
    val newBestScore: Boolean,
    val newlyUnlockedAchievements: List<AchievementDef>,
    val attempts: List<QuestionAttempt>
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val coinReward: Int
)

val ALL_ACHIEVEMENTS = listOf(
    AchievementDef("first_win", "First Spark", "Complete your first QuantIQ challenge", 25),
    AchievementDef("perfect_round", "Flawless Mind", "Score 100% accuracy in a full session", 75),
    AchievementDef("speed_demon", "Lightning Reflex", "Average under 5 seconds per question in Speed Math", 60),
    AchievementDef("streak_3", "3-Day Momentum", "Maintain a 3-day training streak", 50),
    AchievementDef("streak_7", "Unstoppable Week", "Maintain a 7-day training streak", 150),
    AchievementDef("daily_hero", "Daily Conqueror", "Complete a Daily Brain Challenge", 40),
    AchievementDef("logic_master", "Logic Architect", "Reach 700+ points in Logical Reasoning", 80),
    AchievementDef("polymath_10", "Seasoned Strategist", "Play 10 total games across modes", 100),
    AchievementDef("xp_1000", "Quantum Club", "Reach 1,000 total XP", 120)
)

data class PlayerLevelInfo(
    val level: Int,
    val title: String,
    val currentLevelXp: Int,
    val nextLevelXp: Int,
    val progressFraction: Float
)

object LevelProgression {
    private val levelThresholds = listOf(
        0 to "Brain Starter",
        200 to "Number Explorer",
        500 to "Logic Apprentice",
        1000 to "Math Warrior",
        1800 to "Quantitative Master",
        3000 to "Brain Champion",
        4600 to "Quantum Prodigy",
        6800 to "Grandmaster Tactician"
    )

    fun compute(totalXp: Int): PlayerLevelInfo {
        var idx = 0
        for (i in levelThresholds.indices) {
            if (totalXp >= levelThresholds[i].first) {
                idx = i
            }
        }
        val levelNum = idx + 1
        val title = levelThresholds[idx].second
        val floorXp = levelThresholds[idx].first
        val ceilingXp = if (idx + 1 < levelThresholds.size) {
            levelThresholds[idx + 1].first
        } else {
            floorXp + 2500
        }
        val span = (ceilingXp - floorXp).coerceAtLeast(1)
        val fraction = ((totalXp - floorXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        return PlayerLevelInfo(
            level = levelNum,
            title = title,
            currentLevelXp = totalXp - floorXp,
            nextLevelXp = span,
            progressFraction = fraction
        )
    }
}

data class AvatarOption(
    val id: String,
    val label: String,
    val symbol: String,
    val color: Color
)

val AVATAR_OPTIONS = listOf(
    AvatarOption("cosmic_owl", "Cosmic Owl", "🦉", ElectricBlue),
    AvatarOption("cyber_fox", "Cyber Fox", "🦊", AmberGold),
    AvatarOption("quantum_bot", "Quantum Bot", "🤖", NeonViolet),
    AvatarOption("nebula_mage", "Nebula Sage", "🧙", LuminousPurple),
    AvatarOption("matrix_knight", "Matrix Knight", "🛡️", EmeraldSuccess),
    AvatarOption("star_scholar", "Star Scholar", "🚀", CyberBlue)
)
